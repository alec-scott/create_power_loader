package com.hlysine.create_power_loader.client;

import com.hlysine.create_power_loader.content.emptychunkloader.EmptyChunkLoaderBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.AllPartialModels;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.catnip.render.SuperByteBufferRenderState;
import com.zurrtum.create.client.content.kinetics.base.KineticBlockEntityRenderer;
import com.zurrtum.create.client.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.UnknownNullability;
import org.jspecify.annotations.Nullable;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING;

/**
 * PORT-NOTE(26.1 Fabric): extract/submit version of the upstream renderer (a turning half shaft).
 */
public class EmptyChunkLoaderRenderer implements BlockEntityRenderer<EmptyChunkLoaderBlockEntity, EmptyChunkLoaderRenderer.State> {

    public EmptyChunkLoaderRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(EmptyChunkLoaderBlockEntity be, State state, float tickProgress, Vec3 cameraPos,
                                   @Nullable CrumblingOverlay crumblingOverlay) {
        Level level = SmartBlockEntityRenderer.extractBase(be, state, crumblingOverlay);
        Direction direction = be.getBlockState().getValue(FACING);
        float angle = KineticBlockEntityRenderer.getAngleForBe(be, state.blockPos, direction.getAxis());
        state.shaft = CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, be.getBlockState(), direction.getOpposite())
                .cardinalLighting(SmartBlockEntityRenderer.getCardinalLighting(level))
                .rotateCentered(angle, direction.getAxis().getPositive())
                .light(state.lightCoords).color(KineticBlockEntityRenderer.getTintColor(be)).extractRenderState();
    }

    @Override
    public void submit(State state, PoseStack matrices, SubmitNodeCollector queue, CameraRenderState cameraState) {
        state.shaft.submit(matrices, queue);
    }

    public static class State extends BlockEntityRenderState {
        public @UnknownNullability SuperByteBufferRenderState shaft;
    }
}
