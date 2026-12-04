package com.hlysine.create_power_loader.mixin;

import com.hlysine.create_power_loader.content.ChunkLoadManager;
import com.hlysine.create_power_loader.content.trains.CPLTrain;
import com.hlysine.create_power_loader.content.trains.TrainChunkLoader;
import com.zurrtum.create.Create;
import com.zurrtum.create.content.trains.GlobalRailwayManager;
import com.zurrtum.create.content.trains.entity.Train;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(GlobalRailwayManager.class)
public class GlobalRailwayManagerMixin {
    @Inject(at = @At("HEAD"), method = "removeTrain(Ljava/util/UUID;)V")
    private void cpl$removeTrain(UUID id, CallbackInfo ci) {
        Train train = Create.RAILWAYS.trains.get(id);
        if (train == null) return;
        TrainChunkLoader loader = ((CPLTrain) train).getLoader();
        if (loader != null)
            loader.onRemove();
    }

    // PORT-NOTE(26.1 Fabric): tick takes a ServerLevel in Create Fly
    @Inject(at = @At("HEAD"), method = "tick(Lnet/minecraft/server/level/ServerLevel;)V")
    private void cpl$tick$head(ServerLevel level, CallbackInfo ci) {
        ChunkLoadManager.tickLevel = level;
    }

    @Inject(at = @At("RETURN"), method = "tick(Lnet/minecraft/server/level/ServerLevel;)V")
    private void cpl$tick$return(ServerLevel level, CallbackInfo ci) {
        ChunkLoadManager.tickLevel = null;
    }
}
