package com.hlysine.create_power_loader.content;

import com.hlysine.create_power_loader.CreatePowerLoader;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * PORT-NOTE(26.1 Fabric): replaces NeoForge's {@code TicketController} (and Porting Lib's
 * {@code PortingLibChunkManager} on the old 1.20.1 Fabric branch).
 * <p>
 * Vanilla tickets have no owner, and two equal tickets on one chunk collapse into one, so ownership is tracked here:
 * every owner (a chunk loader's {@link BlockPos}, or the {@link UUID} of a contraption entity, train or station) has a
 * set of forced chunks, and a chunk holds one {@link #TICKET_TYPE} ticket while at least one owner forces it.
 * <p>
 * Owners are saved per level ({@link ForcedChunksData}); the ticket type does not persist on its own. When a level
 * loads, the tickets are added again, and on the level's first tick the owners are handed to
 * {@link ChunkLoadManager#validateTickets}, as NeoForge's ticket validation callback did.
 */
public class ChunkTickets {
    private static final Logger LOGGER = LogUtils.getLogger();

    /**
     * Same flags and radius as vanilla's {@code /forceload} ({@link TicketType#FORCED}) except persistence, which is
     * handled by {@link ForcedChunksData}.
     */
    public static final TicketType TICKET_TYPE = Registry.register(
            BuiltInRegistries.TICKET_TYPE,
            CreatePowerLoader.asResource("chunk_loader"),
            new TicketType(TicketType.NO_TIMEOUT,
                    TicketType.FLAG_LOADING | TicketType.FLAG_SIMULATION | TicketType.FLAG_KEEP_DIMENSION_ACTIVE)
    );
    private static final int TICKET_RADIUS = 2;

    public static void register() {
    }

    /**
     * Adds or removes {@code owner}'s claim on a chunk. The ticket is added with the first claim and removed with the
     * last one.
     */
    public static void forceChunk(ServerLevel level, Object owner, int chunkX, int chunkZ, boolean add) {
        ForcedChunksData data = ForcedChunksData.get(level);
        long chunk = ChunkPos.pack(chunkX, chunkZ);
        LongSet chunks = add ? data.chunksOf(owner, true) : data.chunksOf(owner, false);
        if (chunks == null) return;
        if (add) {
            if (!chunks.add(chunk)) return;
            if (data.refCounts.addTo(chunk, 1) == 0)
                level.getChunkSource().addTicketWithRadius(TICKET_TYPE, new ChunkPos(chunkX, chunkZ), TICKET_RADIUS);
        } else {
            if (!chunks.remove(chunk)) return;
            if (chunks.isEmpty()) data.removeOwner(owner);
            int previous = data.refCounts.addTo(chunk, -1);
            if (previous <= 1) {
                data.refCounts.remove(chunk);
                level.getChunkSource().removeTicketWithRadius(TICKET_TYPE, new ChunkPos(chunkX, chunkZ), TICKET_RADIUS);
            }
        }
        data.setDirty();
    }

    /**
     * Removes every chunk {@code owner} holds in this level.
     */
    public static void removeAllTickets(ServerLevel level, Object owner) {
        ForcedChunksData data = ForcedChunksData.get(level);
        LongSet chunks = data.chunksOf(owner, false);
        if (chunks == null) return;
        for (long chunk : chunks.toLongArray()) {
            forceChunk(level, owner, ChunkPos.getX(chunk), ChunkPos.getZ(chunk), false);
        }
    }

    /**
     * Called when a level is loaded: adds the tickets of every saved owner again.
     */
    public static void onLevelLoad(ServerLevel level) {
        ForcedChunksData data = ForcedChunksData.get(level);
        data.refCounts.clear();
        data.allChunks().forEach(chunks -> {
            for (long chunk : chunks) {
                data.refCounts.addTo(chunk, 1);
            }
        });
        for (long chunk : data.refCounts.keySet()) {
            level.getChunkSource().addTicketWithRadius(TICKET_TYPE, ChunkPos.unpack(chunk), TICKET_RADIUS);
        }
        data.pendingValidation = true;
        if (!data.refCounts.isEmpty())
            LOGGER.debug("CPL: level {} reinstated {} forced chunks for {} owners.",
                    level.dimension().identifier(), data.refCounts.size(), data.blockOwners.size() + data.entityOwners.size());
    }

    /**
     * Called every level tick: runs the validation that NeoForge ran after reinstating persisted tickets.
     */
    public static void onLevelTick(ServerLevel level) {
        ForcedChunksData data = ForcedChunksData.get(level);
        if (!data.pendingValidation) return;
        data.pendingValidation = false;
        // Copies: validation adds and removes tickets.
        Map<BlockPos, LongSet> blockOwners = new HashMap<>();
        data.blockOwners.forEach((pos, chunks) -> blockOwners.put(pos, new LongOpenHashSet(chunks)));
        Map<UUID, LongSet> entityOwners = new HashMap<>();
        data.entityOwners.forEach((id, chunks) -> entityOwners.put(id, new LongOpenHashSet(chunks)));
        ChunkLoadManager.validateTickets(level, blockOwners, entityOwners);
    }

    public static class ForcedChunksData extends SavedData {
        private record BlockEntry(BlockPos pos, List<Long> chunks) {
            static final Codec<BlockEntry> CODEC = RecordCodecBuilder.create(i -> i.group(
                    BlockPos.CODEC.fieldOf("pos").forGetter(BlockEntry::pos),
                    Codec.LONG.listOf().fieldOf("chunks").forGetter(BlockEntry::chunks)
            ).apply(i, BlockEntry::new));
        }

        private record EntityEntry(UUID id, List<Long> chunks) {
            static final Codec<EntityEntry> CODEC = RecordCodecBuilder.create(i -> i.group(
                    UUIDUtil.CODEC.fieldOf("id").forGetter(EntityEntry::id),
                    Codec.LONG.listOf().fieldOf("chunks").forGetter(EntityEntry::chunks)
            ).apply(i, EntityEntry::new));
        }

        public static final Codec<ForcedChunksData> CODEC = RecordCodecBuilder.create(i -> i.group(
                BlockEntry.CODEC.listOf().optionalFieldOf("blocks", List.of()).forGetter(ForcedChunksData::blockEntries),
                EntityEntry.CODEC.listOf().optionalFieldOf("entities", List.of()).forGetter(ForcedChunksData::entityEntries)
        ).apply(i, ForcedChunksData::new));

        public static final SavedDataType<ForcedChunksData> TYPE = new SavedDataType<>(
                CreatePowerLoader.asResource("forced_chunks"),
                ForcedChunksData::new,
                CODEC,
                null
        );

        final Map<BlockPos, LongSet> blockOwners = new HashMap<>();
        final Map<UUID, LongSet> entityOwners = new HashMap<>();
        /**
         * Number of owners per chunk; not saved, rebuilt in {@link #onLevelLoad}.
         */
        final Long2IntOpenHashMap refCounts = new Long2IntOpenHashMap();
        boolean pendingValidation = false;

        public ForcedChunksData() {
        }

        private ForcedChunksData(List<BlockEntry> blocks, List<EntityEntry> entities) {
            for (BlockEntry entry : blocks) {
                if (!entry.chunks().isEmpty())
                    blockOwners.put(entry.pos(), new LongOpenHashSet(entry.chunks()));
            }
            for (EntityEntry entry : entities) {
                if (!entry.chunks().isEmpty())
                    entityOwners.put(entry.id(), new LongOpenHashSet(entry.chunks()));
            }
        }

        public static ForcedChunksData get(ServerLevel level) {
            return level.getDataStorage().computeIfAbsent(TYPE);
        }

        private List<BlockEntry> blockEntries() {
            List<BlockEntry> list = new ArrayList<>();
            blockOwners.forEach((pos, chunks) -> list.add(new BlockEntry(pos, new ArrayList<>(chunks))));
            return list;
        }

        private List<EntityEntry> entityEntries() {
            List<EntityEntry> list = new ArrayList<>();
            entityOwners.forEach((id, chunks) -> list.add(new EntityEntry(id, new ArrayList<>(chunks))));
            return list;
        }

        Iterable<LongSet> allChunks() {
            List<LongSet> all = new ArrayList<>(blockOwners.values());
            all.addAll(entityOwners.values());
            return all;
        }

        LongSet chunksOf(Object owner, boolean create) {
            if (owner instanceof BlockPos pos) {
                return create ? blockOwners.computeIfAbsent(pos.immutable(), $ -> new LongOpenHashSet()) : blockOwners.get(pos);
            } else if (owner instanceof UUID id) {
                return create ? entityOwners.computeIfAbsent(id, $ -> new LongOpenHashSet()) : entityOwners.get(id);
            }
            throw new IllegalArgumentException("Unsupported chunk loader owner: " + owner);
        }

        void removeOwner(Object owner) {
            if (owner instanceof BlockPos pos) blockOwners.remove(pos);
            else if (owner instanceof UUID id) entityOwners.remove(id);
        }
    }
}
