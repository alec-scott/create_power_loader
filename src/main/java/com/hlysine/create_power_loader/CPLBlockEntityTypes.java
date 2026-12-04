package com.hlysine.create_power_loader;

import com.hlysine.create_power_loader.content.andesitechunkloader.AndesiteChunkLoaderBlockEntity;
import com.hlysine.create_power_loader.content.brasschunkloader.BrassChunkLoaderBlockEntity;
import com.hlysine.create_power_loader.content.emptychunkloader.EmptyChunkLoaderBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;


/**
 * PORT-NOTE(26.1 Fabric): was Registrate; renderers are registered on the client in {@code client/CPLClientRegistry}.
 */
public class CPLBlockEntityTypes {
    public static final BlockEntityType<EmptyChunkLoaderBlockEntity> EMPTY_ANDESITE_CHUNK_LOADER =
            register("empty_andesite_chunk_loader", EmptyChunkLoaderBlockEntity::andesite, CPLBlocks.EMPTY_ANDESITE_CHUNK_LOADER);

    public static final BlockEntityType<AndesiteChunkLoaderBlockEntity> ANDESITE_CHUNK_LOADER =
            register("andesite_chunk_loader", AndesiteChunkLoaderBlockEntity::new, CPLBlocks.ANDESITE_CHUNK_LOADER);

    public static final BlockEntityType<EmptyChunkLoaderBlockEntity> EMPTY_BRASS_CHUNK_LOADER =
            register("empty_brass_chunk_loader", EmptyChunkLoaderBlockEntity::brass, CPLBlocks.EMPTY_BRASS_CHUNK_LOADER);

    public static final BlockEntityType<BrassChunkLoaderBlockEntity> BRASS_CHUNK_LOADER =
            register("brass_chunk_loader", BrassChunkLoaderBlockEntity::new, CPLBlocks.BRASS_CHUNK_LOADER);

    private static <T extends net.minecraft.world.level.block.entity.BlockEntity> BlockEntityType<T> register(
            String id, FabricBlockEntityTypeBuilder.Factory<T> factory, Block... blocks) {
        return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, CreatePowerLoader.asResource(id), FabricBlockEntityTypeBuilder.create(factory, blocks).build());
    }

    public static void register() {
    }
}
