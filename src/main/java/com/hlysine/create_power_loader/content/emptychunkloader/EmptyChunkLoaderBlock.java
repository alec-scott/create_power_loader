package com.hlysine.create_power_loader.content.emptychunkloader;

import com.zurrtum.create.content.kinetics.base.DirectionalKineticBlock;
import com.zurrtum.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Supplier;

public class EmptyChunkLoaderBlock extends DirectionalKineticBlock implements IBE<EmptyChunkLoaderBlockEntity> {

    protected final Supplier<BlockEntityType<EmptyChunkLoaderBlockEntity>> entityEntry;

    public EmptyChunkLoaderBlock(Properties properties, Supplier<BlockEntityType<EmptyChunkLoaderBlockEntity>> entityEntry) {
        super(properties);
        this.entityEntry = entityEntry;
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return state.getValue(FACING).getAxis();
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == state.getValue(FACING).getOpposite();
    }

    @Override
    public Class<EmptyChunkLoaderBlockEntity> getBlockEntityClass() {
        return EmptyChunkLoaderBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends EmptyChunkLoaderBlockEntity> getBlockEntityType() {
        return entityEntry.get();
    }
}
