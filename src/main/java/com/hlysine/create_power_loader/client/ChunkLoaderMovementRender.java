package com.hlysine.create_power_loader.client;

import com.hlysine.create_power_loader.config.CPLConfigs;
import com.hlysine.create_power_loader.content.AbstractChunkLoaderBlock;
import com.hlysine.create_power_loader.content.LoaderType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.api.behaviour.movement.MovementRenderBehaviour;
import com.zurrtum.create.client.api.behaviour.movement.MovementRenderState;
import com.zurrtum.create.client.catnip.animation.AnimationTickHolder;
import com.zurrtum.create.client.catnip.render.CachedBuffers;
import com.zurrtum.create.client.catnip.render.SuperByteBufferRenderState;
import com.zurrtum.create.client.foundation.virtualWorld.VirtualRenderWorld;
import com.zurrtum.create.content.contraptions.behaviour.MovementContext;
import com.zurrtum.create.content.trains.entity.CarriageContraption;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

/**
 * PORT-NOTE(26.1 Fabric): was {@code renderInContraption} on the movement behaviour (through
 * {@code ContraptionRenderer}); Create Fly attaches it as the behaviour's render ({@code attachRender}). There is no
 * Flywheel actor visual (upstream had none either), so the core is always drawn this way.
 */
public class ChunkLoaderMovementRender implements MovementRenderBehaviour {
    private final LoaderType type;

    public ChunkLoaderMovementRender(LoaderType type) {
        this.type = type;
    }

    @Override
    public @Nullable MovementRenderState getRenderState(Vec3 camera, Font textRenderer, MovementContext context,
                                                        VirtualRenderWorld renderWorld, PoseStack.Pose transform,
                                                        Matrix4f worldMatrix4f) {
        BlockPos pos = context.localPos;
        BlockState state = context.state;
        Direction direction = state.getValue(AbstractChunkLoaderBlock.FACING);
        int light = LevelRenderer.getLightCoords(renderWorld, pos);
        boolean shouldFunction = shouldFunctionOnContraption(context);

        float speed = context.getAnimationSpeed();
        float time = AnimationTickHolder.getRenderTime() / 40f;
        float angle = shouldFunction ? (time * speed) % 360 : 0;

        SuperByteBufferRenderState core = CachedBuffers.partialFacing(CPLPartialModels.core(type, false, shouldFunction), state, direction)
                .transform(transform).translate(pos).center().rotateZ(angle * Mth.DEG_TO_RAD).uncenter()
                .light(light).useLevelLight(context.world, worldMatrix4f).extractRenderState();
        return core::submit;
    }

    private boolean shouldFunctionOnContraption(MovementContext context) {
        var config = CPLConfigs.server().getFor(type);
        if (context.contraption instanceof CarriageContraption) {
            if (!config.enableTrain.get()) return false;
        } else {
            if (!config.enableContraption.get()) return false;
        }
        ItemStack stack = new ItemStack(context.state.getBlock().asItem());
        return !context.contraption.isActorTypeDisabled(stack) && !context.contraption.isActorTypeDisabled(ItemStack.EMPTY);
    }
}
