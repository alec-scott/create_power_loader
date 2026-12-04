package com.hlysine.create_power_loader.content.emptychunkloader;

import com.hlysine.create_power_loader.CPLBlockEntityTypes;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class EmptyChunkLoaderBlockEntity extends KineticBlockEntity {

    public EmptyChunkLoaderBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static EmptyChunkLoaderBlockEntity andesite(BlockPos pos, BlockState state) {
        return new EmptyChunkLoaderBlockEntity(CPLBlockEntityTypes.EMPTY_ANDESITE_CHUNK_LOADER, pos, state);
    }

    public static EmptyChunkLoaderBlockEntity brass(BlockPos pos, BlockState state) {
        return new EmptyChunkLoaderBlockEntity(CPLBlockEntityTypes.EMPTY_BRASS_CHUNK_LOADER, pos, state);
    }
}
