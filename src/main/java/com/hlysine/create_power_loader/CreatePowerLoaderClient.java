package com.hlysine.create_power_loader;

import com.hlysine.create_power_loader.client.ChunkLoaderMovementRender;
import com.hlysine.create_power_loader.client.ChunkLoaderRenderer;
import com.hlysine.create_power_loader.client.CPLPartialModels;
import com.hlysine.create_power_loader.client.EmptyChunkLoaderRenderer;
import com.hlysine.create_power_loader.client.LoadingRangeScrollBehaviour;
import com.hlysine.create_power_loader.client.ponder.CPLPonders;
import com.hlysine.create_power_loader.content.ChunkLoaderMovementBehaviour;
import com.zurrtum.create.api.behaviour.movement.MovementBehaviour;
import com.zurrtum.create.client.AllBlockEntityBehaviours;
import com.zurrtum.create.client.AllItemTooltips;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.tooltip.KineticTooltipBehaviour;
import com.zurrtum.create.client.ponder.foundation.PonderIndex;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;

/**
 * PORT-NOTE(26.1 Fabric): was the NeoForge client {@code @Mod}. Also takes over what Registrate did on the client:
 * block entity renderers, the Create tooltip modifier (item description + kinetic stats), and (Create Fly style)
 * client behaviours: goggle kinetic stats and the brass loader's loading range value box.
 */
public class CreatePowerLoaderClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        CPLPartialModels.register();

        BlockEntityRenderers.register(CPLBlockEntityTypes.EMPTY_ANDESITE_CHUNK_LOADER, EmptyChunkLoaderRenderer::new);
        BlockEntityRenderers.register(CPLBlockEntityTypes.EMPTY_BRASS_CHUNK_LOADER, EmptyChunkLoaderRenderer::new);
        BlockEntityRenderers.register(CPLBlockEntityTypes.ANDESITE_CHUNK_LOADER, ChunkLoaderRenderer::new);
        BlockEntityRenderers.register(CPLBlockEntityTypes.BRASS_CHUNK_LOADER, ChunkLoaderRenderer::new);

        AllBlockEntityBehaviours.add(CPLBlockEntityTypes.EMPTY_ANDESITE_CHUNK_LOADER, KineticTooltipBehaviour::new);
        AllBlockEntityBehaviours.add(CPLBlockEntityTypes.EMPTY_BRASS_CHUNK_LOADER, KineticTooltipBehaviour::new);
        AllBlockEntityBehaviours.add(CPLBlockEntityTypes.ANDESITE_CHUNK_LOADER, KineticTooltipBehaviour::new);
        AllBlockEntityBehaviours.add(CPLBlockEntityTypes.BRASS_CHUNK_LOADER, KineticTooltipBehaviour::new, LoadingRangeScrollBehaviour::new);

        attachMovementRender(CPLBlocks.ANDESITE_CHUNK_LOADER);
        attachMovementRender(CPLBlocks.BRASS_CHUNK_LOADER);

        AllItemTooltips.register(CPLBlocks.EMPTY_ANDESITE_CHUNK_LOADER_ITEM);
        AllItemTooltips.register(CPLBlocks.EMPTY_BRASS_CHUNK_LOADER_ITEM);
        AllItemTooltips.register(CPLBlocks.ANDESITE_CHUNK_LOADER_ITEM);
        AllItemTooltips.register(CPLBlocks.BRASS_CHUNK_LOADER_ITEM);

        PonderIndex.addPlugin(new CPLPonders());
    }

    private static void attachMovementRender(net.minecraft.world.level.block.Block block) {
        if (MovementBehaviour.REGISTRY.get(block) instanceof ChunkLoaderMovementBehaviour behaviour)
            behaviour.attachRender = new ChunkLoaderMovementRender(behaviour.type);
    }
}
