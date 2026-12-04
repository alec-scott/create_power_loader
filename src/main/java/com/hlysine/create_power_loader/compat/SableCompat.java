package com.hlysine.create_power_loader.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * PORT-NOTE(26.1 Fabric): upstream projected chunk loaders on Sable sub-levels (Create: Aeronautics) back into the
 * world through Sable Companion, a NeoForge jar-in-jar. There is no Sable Companion build for Fabric 26.1 on the
 * classpath here, so this is the identity until one is added (see PORTING-26.1.md).
 */
public class SableCompat {
    public static BlockPos projectOutOfSubLevel(Level level, BlockPos blockPos) {
        return blockPos;
    }
}
