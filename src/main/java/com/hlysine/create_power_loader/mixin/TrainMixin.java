package com.hlysine.create_power_loader.mixin;

import com.hlysine.create_power_loader.content.trains.CPLTrain;
import com.hlysine.create_power_loader.content.trains.TrainChunkLoader;
import com.hlysine.create_power_loader.util.CPLDataCodec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.zurrtum.create.content.trains.entity.Train;
import com.zurrtum.create.content.trains.graph.DimensionPalette;
import com.zurrtum.create.content.trains.graph.TrackGraph;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;
import java.util.UUID;

/**
 * PORT-NOTE(26.1 Fabric): world saves go through the static {@code encode/decode(DynamicOps)} in Create Fly; the
 * {@code ValueOutput/ValueInput} pair is covered too.
 */
@Mixin(Train.class)
public class TrainMixin implements CPLTrain {
    @Unique
    public TrainChunkLoader cpl$chunkLoader;

    @Override
    @Unique
    public TrainChunkLoader getLoader() {
        if (cpl$chunkLoader == null)
            cpl$chunkLoader = new TrainChunkLoader((Train) (Object) this);
        return cpl$chunkLoader;
    }

    @Override
    @Unique
    public void setLoader(TrainChunkLoader loader) {
        cpl$chunkLoader = loader;
    }

    @Inject(at = @At("RETURN"), method = "encode", cancellable = true)
    private static <T> void cpl$encode(Train input, DynamicOps<T> ops, T empty, DimensionPalette dimensions, CallbackInfoReturnable<DataResult<T>> cir) {
        cir.setReturnValue(CPLDataCodec.append(cir.getReturnValue(), ops, ((CPLTrain) input).getLoader().write()));
    }

    @Inject(at = @At("RETURN"), method = "decode")
    private static <T> void cpl$decode(DynamicOps<T> ops, T input, Map<UUID, TrackGraph> trackNetworks, DimensionPalette dimensions, CallbackInfoReturnable<Train> cir) {
        Train train = cir.getReturnValue();
        ((CPLTrain) train).setLoader(TrainChunkLoader.read(train, CPLDataCodec.read(ops, input)));
    }

    @Inject(at = @At("RETURN"), method = "write(Lnet/minecraft/world/level/storage/ValueOutput;Lcom/zurrtum/create/content/trains/graph/DimensionPalette;)V")
    private void cpl$write(ValueOutput view, DimensionPalette dimensions, CallbackInfo ci) {
        view.store(CPLDataCodec.KEY, CompoundTag.CODEC, getLoader().write());
    }

    @Inject(at = @At("RETURN"), method = "read(Lnet/minecraft/world/level/storage/ValueInput;Ljava/util/Map;Lcom/zurrtum/create/content/trains/graph/DimensionPalette;)Lcom/zurrtum/create/content/trains/entity/Train;")
    private static void cpl$read(ValueInput view, Map<UUID, TrackGraph> trackNetworks, DimensionPalette dimensions, CallbackInfoReturnable<Train> cir) {
        Train train = cir.getReturnValue();
        CompoundTag data = view.read(CPLDataCodec.KEY, CompoundTag.CODEC).orElseGet(CompoundTag::new);
        ((CPLTrain) train).setLoader(TrainChunkLoader.read(train, data));
    }

    @Inject(at = @At("RETURN"), method = "tick(Lnet/minecraft/world/level/Level;)V")
    private void cpl$tick(Level level, CallbackInfo ci) {
        getLoader().tick(level);
    }
}
