package com.hlysine.create_power_loader.client;

import com.hlysine.create_power_loader.CreatePowerLoader;
import com.hlysine.create_power_loader.content.AbstractChunkLoaderBlock;
import com.hlysine.create_power_loader.content.brasschunkloader.BrassChunkLoaderBlockEntity.LoadingRange;
import com.zurrtum.create.catnip.math.VecHelper;
import com.zurrtum.create.client.catnip.lang.Lang;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.scrollValue.INamedIconOptions;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.scrollValue.ScrollOptionBehaviour;
import com.zurrtum.create.client.foundation.gui.AllIcons;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import static com.hlysine.create_power_loader.content.AbstractChunkLoaderBlock.ATTACHED;

/**
 * PORT-NOTE(26.1 Fabric): client half of the brass chunk loader's loading range option (value box, label and icons);
 * the value is in the block entity's {@code ServerScrollOptionBehaviour}.
 */
public class LoadingRangeScrollBehaviour extends ScrollOptionBehaviour<LoadingRange> {
    public LoadingRangeScrollBehaviour(SmartBlockEntity be) {
        super(
                LoadingRangeIcon.class,
                LoadingRangeIcon::from,
                Component.translatable(CreatePowerLoader.MODID + ".brass_chunk_loader.loading_range"),
                be,
                new LoadingRangeValueBox()
        );
        onlyActiveWhen(() -> !be.getBlockState().getValue(ATTACHED));
    }

    private static class LoadingRangeValueBox extends CenteredSideValueBoxTransform {
        public LoadingRangeValueBox() {
            super((blockState, direction) -> {
                Direction facing = blockState.getValue(AbstractChunkLoaderBlock.FACING);
                return facing.getAxis() != direction.getAxis();
            });
        }

        @Override
        protected Vec3 getSouthLocation() {
            return VecHelper.voxelSpace(8, 8, 15.5);
        }

        @Override
        public Vec3 getLocalOffset(BlockState state) {
            Direction facing = state.getValue(AbstractChunkLoaderBlock.FACING);
            return super.getLocalOffset(state).add(Vec3.atLowerCornerOf(facing.getUnitVec3i()).scale(-4 / 16f));
        }
    }

    private enum LoadingRangeIcon implements INamedIconOptions {
        LOAD_1x1(CPLIcons.I_1x1),
        LOAD_3x3(CPLIcons.I_3x3),
        LOAD_5x5(CPLIcons.I_5x5),
        ;

        private final String translationKey;
        private final AllIcons icon;

        LoadingRangeIcon(AllIcons icon) {
            this.icon = icon;
            this.translationKey = CreatePowerLoader.MODID + ".brass_chunk_loader." + Lang.asId(name());
        }

        static LoadingRangeIcon from(LoadingRange range) {
            return values()[range.ordinal()];
        }

        @Override
        public AllIcons getIcon() {
            return icon;
        }

        @Override
        public String getTranslationKey() {
            return translationKey;
        }
    }
}
