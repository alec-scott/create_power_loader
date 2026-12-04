package com.hlysine.create_power_loader.mixin;

import com.hlysine.create_power_loader.content.trains.CPLGlobalStation;
import com.hlysine.create_power_loader.content.trains.StationChunkLoader;
import com.hlysine.create_power_loader.util.CPLDataCodec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.zurrtum.create.content.trains.graph.DimensionPalette;
import com.zurrtum.create.content.trains.station.GlobalStation;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * PORT-NOTE(26.1 Fabric): Create Fly saves stations with {@code encode/decode(DynamicOps)} (world save) and
 * {@code write/read(ValueOutput/ValueInput)}; both carry the {@code CPLData} compound. The network buffer path is
 * unchanged (the compound is written right before the station name).
 */
@Mixin(GlobalStation.class)
public class GlobalStationMixin implements CPLGlobalStation {
    @Unique
    public StationChunkLoader cpl$chunkLoader;

    @Override
    @Unique
    public @NotNull StationChunkLoader getLoader() {
        if (cpl$chunkLoader == null)
            cpl$chunkLoader = new StationChunkLoader((GlobalStation) (Object) this);
        return cpl$chunkLoader;
    }

    @Override
    @Unique
    public void setLoader(StationChunkLoader loader) {
        cpl$chunkLoader = loader;
    }

    @Inject(at = @At("RETURN"), method = "decode")
    private <T> void cpl$decode(DynamicOps<T> ops, T input, boolean migration, DimensionPalette dimensions, CallbackInfo ci) {
        cpl$chunkLoader = StationChunkLoader.read((GlobalStation) (Object) this, CPLDataCodec.read(ops, input));
    }

    @Inject(at = @At("RETURN"), method = "encode", cancellable = true)
    private <T> void cpl$encode(DynamicOps<T> ops, T empty, DimensionPalette dimensions, CallbackInfoReturnable<DataResult<T>> cir) {
        cir.setReturnValue(CPLDataCodec.append(cir.getReturnValue(), ops, getLoader().write()));
    }

    @Inject(at = @At("RETURN"), method = "read(Lnet/minecraft/world/level/storage/ValueInput;ZLcom/zurrtum/create/content/trains/graph/DimensionPalette;)V")
    private void cpl$read(ValueInput view, boolean migration, DimensionPalette dimensions, CallbackInfo ci) {
        CompoundTag data = view.read(CPLDataCodec.KEY, CompoundTag.CODEC).orElseGet(CompoundTag::new);
        cpl$chunkLoader = StationChunkLoader.read((GlobalStation) (Object) this, data);
    }

    @Inject(at = @At("RETURN"), method = "write(Lnet/minecraft/world/level/storage/ValueOutput;Lcom/zurrtum/create/content/trains/graph/DimensionPalette;)V")
    private void cpl$write(ValueOutput view, DimensionPalette dimensions, CallbackInfo ci) {
        view.store(CPLDataCodec.KEY, CompoundTag.CODEC, getLoader().write());
    }

    @Inject(
            at = @At(value = "INVOKE", target = "Lnet/minecraft/network/FriendlyByteBuf;readUtf()Ljava/lang/String;"),
            method = "read(Lnet/minecraft/network/FriendlyByteBuf;Lcom/zurrtum/create/content/trains/graph/DimensionPalette;)V"
    )
    private void cpl$read(FriendlyByteBuf buffer, DimensionPalette dimensions, CallbackInfo ci) {
        CompoundTag nbt = buffer.readNbt();
        if (nbt != null)
            cpl$chunkLoader = StationChunkLoader.read((GlobalStation) (Object) this, nbt);
    }

    @Inject(
            at = @At(value = "INVOKE", target = "Lnet/minecraft/network/FriendlyByteBuf;writeUtf(Ljava/lang/String;)Lnet/minecraft/network/FriendlyByteBuf;"),
            method = "write(Lnet/minecraft/network/FriendlyByteBuf;Lcom/zurrtum/create/content/trains/graph/DimensionPalette;)V"
    )
    private void cpl$write(FriendlyByteBuf buffer, DimensionPalette dimensions, CallbackInfo ci) {
        buffer.writeNbt(getLoader().write());
    }
}
