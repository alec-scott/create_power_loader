package com.hlysine.create_power_loader.client;

import com.hlysine.create_power_loader.content.AbstractChunkLoaderBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.AllPartialModels;
import com.zurrtum.create.client.catnip.animation.AnimationTickHolder;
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
import net.minecraft.util.Mth;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.UnknownNullability;
import org.jspecify.annotations.Nullable;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.ATTACHED;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING;

/**
 * PORT-NOTE(26.1 Fabric): was {@code AbstractChunkLoaderRenderer} + one subclass per type ({@code renderSafe} into a
 * buffer). Now extract/submit, as Create Fly's renderers: the half shaft (or station attachment) turns with the
 * kinetic network, the core spins at its own clamped speed. The core partial is picked from the block entity's type.
 */
public class ChunkLoaderRenderer implements BlockEntityRenderer<AbstractChunkLoaderBlockEntity, ChunkLoaderRenderer.State> {

    public ChunkLoaderRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(AbstractChunkLoaderBlockEntity be, State state, float tickProgress, Vec3 cameraPos,
                                   @Nullable CrumblingOverlay crumblingOverlay) {
        Level level = SmartBlockEntityRenderer.extractBase(be, state, crumblingOverlay);
        CardinalLighting cardinalLighting = SmartBlockEntityRenderer.getCardinalLighting(level);
        Direction direction = be.getBlockState().getValue(FACING);
        boolean attached = be.getBlockState().getValue(ATTACHED);
        boolean active = attached ? be.isLoaderActive : be.canLoadChunks();
        int color = KineticBlockEntityRenderer.getTintColor(be);
        Direction axisDirection = direction.getAxis().getPositive();

        float shaftAngle = KineticBlockEntityRenderer.getAngleForBe(be, state.blockPos, direction.getAxis());
        state.shaft = CachedBuffers.partialFacing(
                        attached ? CPLPartialModels.STATION_ATTACHMENT : AllPartialModels.SHAFT_HALF,
                        be.getBlockState(),
                        direction.getOpposite()
                ).cardinalLighting(cardinalLighting).rotateCentered(shaftAngle, axisDirection)
                .light(state.lightCoords).color(color).extractRenderState();

        float time = AnimationTickHolder.getRenderTime(level);
        float speed = be.getSpeed() / 16f;
        if (!active)
            speed = Mth.clamp(speed, -0.5f, 0.5f);
        if (speed > 0)
            speed = Mth.clamp(speed, 0.1f, 8);
        if (speed < 0)
            speed = Mth.clamp(speed, -8, 0.1f);
        float coreAngle = (time * speed * 3 / 10f) % 360 / 180f * (float) Math.PI;

        state.core = CachedBuffers.partialFacing(CPLPartialModels.core(be.type, attached, active), be.getBlockState(), direction)
                .cardinalLighting(cardinalLighting).rotateCentered(coreAngle, axisDirection)
                .light(state.lightCoords).color(color).extractRenderState();
    }

    @Override
    public void submit(State state, PoseStack matrices, SubmitNodeCollector queue, CameraRenderState cameraState) {
        state.shaft.submit(matrices, queue);
        state.core.submit(matrices, queue);
    }

    public static class State extends BlockEntityRenderState {
        public @UnknownNullability SuperByteBufferRenderState shaft;
        public @UnknownNullability SuperByteBufferRenderState core;
    }
}
