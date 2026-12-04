package com.hlysine.create_power_loader.mixin;

import com.hlysine.create_power_loader.content.trains.CPLGlobalStation;
import com.zurrtum.create.content.trains.graph.TrackGraph;
import com.zurrtum.create.content.trains.signal.TrackEdgePoint;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// PORT-NOTE(26.1 Fabric): both targets take the MinecraftServer first in Create Fly
@Mixin(TrackEdgePoint.class)
public class TrackEdgePointMixin {
    @Inject(at = @At("HEAD"), method = "tick(Lnet/minecraft/server/MinecraftServer;Lcom/zurrtum/create/content/trains/graph/TrackGraph;Z)V")
    public void cpl$tick(MinecraftServer server, TrackGraph graph, boolean preTrains, CallbackInfo ci) {
        if (this instanceof CPLGlobalStation station) {
            station.getLoader().tick(graph, preTrains);
        }
    }

    @Inject(at = @At("HEAD"), method = "removeFromAllGraphs(Lnet/minecraft/server/MinecraftServer;)V")
    public void cpl$remove(MinecraftServer server, CallbackInfo ci) {
        if (this instanceof CPLGlobalStation station) {
            station.getLoader().onRemove();
        }
    }
}
