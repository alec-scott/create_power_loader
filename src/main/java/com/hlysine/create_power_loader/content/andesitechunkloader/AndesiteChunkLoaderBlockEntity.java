package com.hlysine.create_power_loader.content.andesitechunkloader;

import com.hlysine.create_power_loader.CPLBlockEntityTypes;
import com.hlysine.create_power_loader.content.AbstractChunkLoaderBlockEntity;
import com.hlysine.create_power_loader.content.LoaderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class AndesiteChunkLoaderBlockEntity extends AbstractChunkLoaderBlockEntity {
    private static final int LOADING_RANGE = 1;

    public AndesiteChunkLoaderBlockEntity(BlockPos pos, BlockState state) {
        super(CPLBlockEntityTypes.ANDESITE_CHUNK_LOADER, pos, state, LoaderType.ANDESITE);
    }

    @Override
    public int getLoadingRange() {
        return LOADING_RANGE;
    }
}
