package com.hlysine.create_power_loader.content;

import com.hlysine.create_power_loader.CPLBlockEntityTypes;
import com.hlysine.create_power_loader.CreatePowerLoader;
import com.hlysine.create_power_loader.compat.SableCompat;
import com.mojang.logging.LogUtils;
import com.zurrtum.create.catnip.data.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import it.unimi.dsi.fastutil.longs.LongSet;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

import java.util.*;

public class ChunkLoadManager {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int SAVED_CHUNKS_DISCARD_TICKS = 100;

    private static final List<Pair<UUID, Set<LoadedChunkPos>>> unforceQueue = new LinkedList<>();
    private static final Map<UUID, Set<LoadedChunkPos>> savedForcedChunks = new HashMap<>();
    private static int savedChunksDiscardCountdown = SAVED_CHUNKS_DISCARD_TICKS;
    /**
     * Only accessible during GlobalRailwayManager#tick
     */
    public static Level tickLevel;

    public static final Map<LoaderMode, WeakCollection<ChunkLoader>> allLoaders = new HashMap<>();

    public static void addLoader(LoaderMode mode, ChunkLoader loader) {
        allLoaders.computeIfAbsent(mode, $ -> new WeakCollection<>()).add(loader);
    }

    public static void removeLoader(LoaderMode mode, ChunkLoader loader) {
        allLoaders.computeIfAbsent(mode, $ -> new WeakCollection<>()).remove(loader);
    }

    /**
     * PORT-NOTE(26.1 Fabric): was a NeoForge {@code LevelTickEvent.Pre} listener; now
     * {@code ServerTickEvents.START_LEVEL_TICK}.
     */
    public static void onServerWorldTick(ServerLevel level) {
        ChunkTickets.onLevelTick(level);

        MinecraftServer server = level.getServer();
        if (savedChunksDiscardCountdown == 0) {
            for (Map.Entry<UUID, Set<LoadedChunkPos>> entry : savedForcedChunks.entrySet()) {
                unforceAllChunks(server, entry.getKey(), entry.getValue());
            }
            savedForcedChunks.clear();
        } else if (savedChunksDiscardCountdown > 0)
            savedChunksDiscardCountdown--;

        if (!unforceQueue.isEmpty()) {
            for (Pair<UUID, Set<LoadedChunkPos>> pair : unforceQueue) {
                unforceAllChunks(server, pair.getFirst(), pair.getSecond());
            }
            unforceQueue.clear();
        }
    }

    public static <T extends Comparable<? super T>> void updateForcedChunks(ServerLevel level, DimensionalBlockPos center, T owner, int loadingRange, Set<LoadedChunkPos> forcedChunks) {
        Set<LoadedChunkPos> targetChunks = getChunksAroundCenter(level, center, loadingRange);
        updateForcedChunks(level.getServer(), targetChunks, owner, forcedChunks);
    }

    public static <T extends Comparable<? super T>> void updateForcedChunks(ServerLevel level, Collection<DimensionalBlockPos> centers, T owner, int loadingRange, Set<LoadedChunkPos> forcedChunks) {
        Set<LoadedChunkPos> targetChunks = new HashSet<>();
        for (DimensionalBlockPos center : centers) {
            targetChunks.addAll(getChunksAroundCenter(level, center, loadingRange));
        }
        updateForcedChunks(level.getServer(), targetChunks, owner, forcedChunks);
    }

    private static <T extends Comparable<? super T>> void updateForcedChunks(MinecraftServer server, Collection<LoadedChunkPos> newChunks, T owner, Set<LoadedChunkPos> forcedChunks) {
        Set<LoadedChunkPos> unforcedChunks = new HashSet<>();
        for (LoadedChunkPos chunk : forcedChunks) {
            if (newChunks.contains(chunk)) {
                newChunks.remove(chunk);
            } else {
                forceChunk(server, owner, chunk.dimension(), chunk.x(), chunk.z(), false);
                unforcedChunks.add(chunk);
            }
        }
        forcedChunks.removeAll(unforcedChunks);
        for (LoadedChunkPos chunk : newChunks) {
            forceChunk(server, owner, chunk.dimension(), chunk.x(), chunk.z(), true);
            forcedChunks.add(chunk);
        }
        if (unforcedChunks.size() > 0 || newChunks.size() > 0)
            LOGGER.debug("CPL: update chunks, unloaded {}, loaded {}.", unforcedChunks.size(), newChunks.size());
    }

    public static void enqueueUnforceAll(UUID owner, Set<LoadedChunkPos> forcedChunks) {
        unforceQueue.add(Pair.of(owner, forcedChunks));
    }

    public static <T extends Comparable<? super T>> void unforceAllChunks(MinecraftServer server, T owner, Set<LoadedChunkPos> forcedChunks) {
        for (LoadedChunkPos chunk : forcedChunks) {
            forceChunk(server, owner, chunk.dimension(), chunk.x(), chunk.z(), false);
        }
        if (forcedChunks.size() > 0)
            LOGGER.debug("CPL: unload all, unloaded {} chunks.", forcedChunks.size());
        forcedChunks.clear();
    }

    private static Set<LoadedChunkPos> getChunksAroundCenter(Level level, DimensionalBlockPos center, int radius) {
        Set<LoadedChunkPos> ret = new HashSet<>();
        // TODO: Unable to save world if chunks at sub-level plots are loaded. Possible Sable bug?
//        ChunkPos centerChunk = new ChunkPos(center.pos);
//        for (int i = centerChunk.x - radius + 1; i <= centerChunk.x + radius - 1; i++) {
//            for (int j = centerChunk.z - radius + 1; j <= centerChunk.z + radius - 1; j++) {
//                ret.add(new LoadedChunkPos(center.dimension(), i, j));
//            }
//        }
        BlockPos projected = SableCompat.projectOutOfSubLevel(level, center.pos);
//        if (projected.equals(center.pos)) return ret;
        ChunkPos projectedChunk = ChunkPos.containing(projected);
        for (int i = projectedChunk.x() - radius + 1; i <= projectedChunk.x() + radius - 1; i++) {
            for (int j = projectedChunk.z() - radius + 1; j <= projectedChunk.z() + radius - 1; j++) {
                ret.add(new LoadedChunkPos(center.dimension(), i, j));
            }
        }
        return ret;
    }

    private static <T extends Comparable<? super T>> void forceChunk(MinecraftServer server, T owner, Identifier dimension, int chunkX, int chunkZ, boolean add) {
        ServerLevel targetLevel = server.getLevel(ResourceKey.create(Registries.DIMENSION, dimension));
        if (targetLevel == null) {
            LOGGER.warn("CPL: cannot {} chunk [{}, {}] in missing dimension {}", add ? "force" : "unforce", chunkX, chunkZ, dimension);
            return;
        }
        ChunkTickets.forceChunk(targetLevel, owner, chunkX, chunkZ, add);
    }

    public static Set<LoadedChunkPos> getSavedForcedChunks(UUID entityUUID) {
        return savedForcedChunks.remove(entityUUID);
    }

    /**
     * PORT-NOTE(26.1 Fabric): was NeoForge's ticket validation callback ({@code TicketHelper}); called by
     * {@link ChunkTickets} on a level's first tick with the owners saved for that level. Only "ticking" tickets exist
     * now, so the non-ticking cleanup is gone.
     */
    public static void validateTickets(ServerLevel level, Map<BlockPos, LongSet> blockTickets, Map<UUID, LongSet> entityTickets) {
        blockTickets.forEach((blockPos, tickets) -> {
            LOGGER.debug("CPL: Inspecting level {} position {} which has {} tickets.",
                    level.dimension().identifier(),
                    blockPos.toShortString(),
                    tickets.size());
            // TODO: Cannot find block entities in sub-level plots
            AbstractChunkLoaderBlockEntity blockEntity = level.getBlockEntity(blockPos, CPLBlockEntityTypes.BRASS_CHUNK_LOADER).orElse(null);
            if (blockEntity == null)
                blockEntity = level.getBlockEntity(blockPos, CPLBlockEntityTypes.ANDESITE_CHUNK_LOADER).orElse(null);
            if (blockEntity == null) {
                ChunkTickets.removeAllTickets(level, blockPos);
                LOGGER.debug("CPL: level {} position {} unforced: Cannot find block entity.", level.dimension().identifier(), blockPos.toShortString());
                return;
            }

            Set<LoadedChunkPos> forcedChunks = new HashSet<>();
            for (long chunk : tickets) {
                forcedChunks.add(new LoadedChunkPos(level, chunk));
            }
            blockEntity.reclaimChunks(forcedChunks);
            LOGGER.debug("CPL: level {} position {} reclaimed {} chunks.", level.dimension().identifier(), blockPos.toShortString(), forcedChunks.size());
        });

        entityTickets.forEach((entityUUID, tickets) -> {
            // We can't get entities at this point
            // Saving the chunk list for the movement behaviours to use

            Set<LoadedChunkPos> savedChunks = savedForcedChunks.computeIfAbsent(entityUUID, $ -> new HashSet<>());
            for (long chunk : tickets) {
                savedChunks.add(new LoadedChunkPos(level, chunk));
            }
            LOGGER.debug("CPL: Inspecting entity {} which has {} tickets.", entityUUID, tickets.size());
        });
        savedChunksDiscardCountdown = SAVED_CHUNKS_DISCARD_TICKS;
    }

    public static void reclaimChunks(Level level, UUID owner, Map<ResourceKey<Level>, Set<LoadedChunkPos>> reclaimedChunks) {
        // Unload saved chunks when new ones are ready
        // Perhaps this is overcomplicating things because levels with forced chunks should always be loaded?
        Set<LoadedChunkPos> oldChunks = getSavedForcedChunks(owner);
        if (oldChunks != null) {
            for (LoadedChunkPos chunk : oldChunks) {
                ResourceKey<Level> key = ResourceKey.create(Registries.DIMENSION, chunk.dimension());
                Set<LoadedChunkPos> reclaim = reclaimedChunks.get(key);
                if (reclaim != null) {
                    reclaim.add(chunk);
                } else {
                    reclaim = new HashSet<>();
                    reclaim.add(chunk);
                    reclaimedChunks.put(key, reclaim);
                }
            }
        }

        if (!reclaimedChunks.isEmpty()) {
            MinecraftServer server = level.getServer();
            assert server != null;
            for (Iterator<Map.Entry<ResourceKey<Level>, Set<LoadedChunkPos>>> iterator = reclaimedChunks.entrySet().iterator(); iterator.hasNext(); ) {
                Map.Entry<ResourceKey<Level>, Set<LoadedChunkPos>> entry = iterator.next();
                ServerLevel reclaimLevel = server.getLevel(entry.getKey());
                if (reclaimLevel != null) {
                    unforceAllChunks(server, owner, entry.getValue());
                    iterator.remove();
                }
            }
        }
    }

    public static void register() {
        ChunkTickets.register();
    }

    public record DimensionalBlockPos(@NotNull Identifier dimension, @NotNull BlockPos pos) {
        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (!(obj instanceof DimensionalBlockPos(Identifier dimension1, BlockPos pos1))) return false;
            if (!Objects.equals(dimension1, this.dimension)) return false;
            if (!Objects.equals(pos1, this.pos)) return false;
            return true;
        }

        public boolean chunkEquals(Object obj) {
            if (this == obj) return true;
            if (!(obj instanceof DimensionalBlockPos(Identifier dimension1, BlockPos pos1))) return false;
            if (!Objects.equals(dimension1, this.dimension)) return false;
            if (!Objects.equals(ChunkPos.containing(pos1), ChunkPos.containing(this.pos))) return false;
            return true;
        }

        @Override
        public @NotNull String toString() {
            return dimension + ":" + pos;
        }
    }

    public record LoadedChunkPos(@NotNull Identifier dimension, @NotNull ChunkPos chunkPos) {

        public LoadedChunkPos(@NotNull Level level, long chunkPos) {
            this(level.dimension().identifier(), ChunkPos.unpack(chunkPos));
        }

        public LoadedChunkPos(@NotNull Identifier level, int pX, int pZ) {
            this(level, new ChunkPos(pX, pZ));
        }

        public LoadedChunkPos(@NotNull Level level, BlockPos blockPos) {
            this(level.dimension().identifier(), ChunkPos.containing(blockPos));
        }

        public int x() {
            return this.chunkPos.x();
        }

        public int z() {
            return this.chunkPos.z();
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (!(obj instanceof LoadedChunkPos loadedChunk)) return false;
            if (!Objects.equals(loadedChunk.dimension, this.dimension)) return false;
            if (!Objects.equals(loadedChunk.chunkPos, this.chunkPos)) return false;
            return true;
        }

        @Override
        public @NotNull String toString() {
            return dimension + ":" + chunkPos;
        }
    }
}
