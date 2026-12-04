package com.hlysine.create_power_loader.util;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapLike;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;

/**
 * PORT-NOTE(26.1 Fabric): Create Fly saves trains and edge points with {@code encode/decode(DynamicOps)} instead of
 * {@code CompoundTag}s. The mixins keep storing Power Loader's data as one {@code CPLData} compound, converted here.
 */
public final class CPLDataCodec {
    public static final String KEY = "CPLData";

    private CPLDataCodec() {
    }

    public static <T> DataResult<T> append(DataResult<T> encoded, DynamicOps<T> ops, CompoundTag data) {
        T value = NbtOps.INSTANCE.convertTo(ops, data);
        return encoded.flatMap(map -> ops.mergeToMap(map, ops.createString(KEY), value));
    }

    public static <T> CompoundTag read(DynamicOps<T> ops, T input) {
        MapLike<T> map = ops.getMap(input).result().orElse(null);
        if (map == null) return new CompoundTag();
        T value = map.get(KEY);
        if (value == null) return new CompoundTag();
        Tag tag = ops.convertTo(NbtOps.INSTANCE, value);
        return tag instanceof CompoundTag compound ? compound : new CompoundTag();
    }
}
