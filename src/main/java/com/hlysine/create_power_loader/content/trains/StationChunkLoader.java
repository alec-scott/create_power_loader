package com.hlysine.create_power_loader.content.trains;

import com.hlysine.create_power_loader.config.CPLConfigs;
import com.hlysine.create_power_loader.content.ChunkLoadManager;
import com.hlysine.create_power_loader.content.ChunkLoadManager.LoadedChunkPos;
import com.hlysine.create_power_loader.content.ChunkLoader;
import com.hlysine.create_power_loader.content.LoaderMode;
import com.hlysine.create_power_loader.content.LoaderType;
import com.zurrtum.create.content.trains.graph.TrackGraph;
import com.zurrtum.create.content.trains.station.GlobalStation;
import com.zurrtum.create.catnip.nbt.NBTHelper;
import com.zurrtum.create.catnip.data.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class StationChunkLoader implements ChunkLoader {
    private final GlobalStation station;
    public final Set<AttachedLoader> attachments = new HashSet<>();

    private final Map<ResourceKey<Level>, Set<LoadedChunkPos>> reclaimedChunks = new HashMap<>();
    public final Set<LoadedChunkPos> forcedChunks = new HashSet<>();
    private boolean registered = false;


    public StationChunkLoader(GlobalStation station) {
        this.station = station;
    }

    @Override
    public @NotNull Set<LoadedChunkPos> getForcedChunks() {
        return forcedChunks;
    }

    @Override
    public LoaderMode getLoaderMode() {
        return LoaderMode.STATION;
    }

    @Override
    public LoaderType getLoaderType() {
        for (AttachedLoader attachment : attachments) {
            if (attachment.type() == LoaderType.BRASS) return LoaderType.BRASS;
        }
        return LoaderType.ANDESITE;
    }

    @Override
    public @Nullable Pair<Identifier, BlockPos> getLocation() {
        return Pair.of(
                station.edgeLocation.getFirst().dimension.identifier(),
                BlockPos.containing(station.edgeLocation.getFirst().getLocation().add(station.edgeLocation.getSecond().getLocation()).scale(0.5))
        );
    }

    @Override
    public void addToManager() {
        if (!registered) {
            ChunkLoader.super.addToManager();
            registered = true;
        }
    }

    public void tick(TrackGraph graph, boolean preTrains) {
        if (preTrains) return;
        Level level = ChunkLoadManager.tickLevel;
        if (level == null || level.isClientSide()) return;
        addToManager();

        ChunkLoadManager.reclaimChunks(level, station.id, reclaimedChunks);

        if (attachments.isEmpty() || station.getPresentTrain() == null) {
            if (!forcedChunks.isEmpty())
                ChunkLoadManager.unforceAllChunks(level.getServer(), station.id, forcedChunks);
            return;
        }

        // sanitize in case of read/write errors
        attachments.removeIf(a -> a.pos.distManhattan(station.blockEntityPos) > 1);

        Set<ChunkLoadManager.DimensionalBlockPos> loadTargets = new HashSet<>();
        for (AttachedLoader attachment : attachments) {
            if (isEnabledForStation(attachment.type()))
                loadTargets.add(new ChunkLoadManager.DimensionalBlockPos(station.blockEntityDimension.identifier(), attachment.pos()));
        }
        ChunkLoadManager.updateForcedChunks(
                (ServerLevel) level,
                loadTargets,
                station.id,
                CPLConfigs.server().getFor(getLoaderType()).rangeOnStation.get(),
                forcedChunks
        );
    }

    public static boolean isEnabledForStation(LoaderType type) {
        return CPLConfigs.server().getFor(type).enableStation.get();
    }

    public void removeAttachment(BlockPos pos) {
        attachments.removeIf(t -> t.pos.equals(pos));
    }

    public void addAttachment(LoaderType type, BlockPos pos) {
        removeAttachment(pos);
        attachments.add(new AttachedLoader(type, pos));
    }

    public void onRemove() {
        ChunkLoadManager.enqueueUnforceAll(station.id, forcedChunks);
        removeFromManager();
    }

    public CompoundTag write() {
        CompoundTag nbt = new CompoundTag();
        nbt.put("Attachments", NBTHelper.writeCompoundList(attachments, AttachedLoader::write));
        return nbt;
    }

    public static StationChunkLoader read(GlobalStation station, CompoundTag nbt) {
        StationChunkLoader loader = new StationChunkLoader(station);
        loader.attachments.clear();
        loader.attachments.addAll(NBTHelper.readCompoundList(nbt.getListOrEmpty("Attachments"), AttachedLoader::read));
        return loader;
    }

    public record AttachedLoader(LoaderType type, BlockPos pos) {
        public CompoundTag write() {
            CompoundTag nbt = new CompoundTag();
            NBTHelper.writeEnum(nbt, "Type", type);
            nbt.store("Pos", BlockPos.CODEC, pos);
            return nbt;
        }

        public static AttachedLoader read(CompoundTag nbt) {
            return new AttachedLoader(
                    NBTHelper.readEnum(nbt, "Type", LoaderType.class),
                    nbt.read("Pos", BlockPos.CODEC).orElseThrow()
            );
        }

        @Override
        public boolean equals(Object obj) {
            if (obj == this) return true;
            if (!(obj instanceof AttachedLoader loader)) return false;
            if (this.type != loader.type) return false;
            if (!Objects.equals(this.pos, loader.pos)) return false;
            return true;
        }
    }
}
