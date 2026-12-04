package com.hlysine.create_power_loader.client;

import com.hlysine.create_power_loader.CreatePowerLoader;
import com.hlysine.create_power_loader.content.LoaderType;
import com.zurrtum.create.client.flywheel.lib.model.baked.PartialModel;

public class CPLPartialModels {
    public static final PartialModel ANDESITE_CORE_ACTIVE = block("andesite_chunk_loader/core_active");
    public static final PartialModel ANDESITE_CORE_INACTIVE = block("andesite_chunk_loader/core_inactive");
    public static final PartialModel ANDESITE_CORE_ATTACHED_ACTIVE = block("andesite_chunk_loader/core_attached_active");
    public static final PartialModel ANDESITE_CORE_ATTACHED_INACTIVE = block("andesite_chunk_loader/core_attached_inactive");

    public static final PartialModel BRASS_CORE_ACTIVE = block("brass_chunk_loader/core_active");
    public static final PartialModel BRASS_CORE_INACTIVE = block("brass_chunk_loader/core_inactive");
    public static final PartialModel BRASS_CORE_ATTACHED_ACTIVE = block("brass_chunk_loader/core_attached_active");
    public static final PartialModel BRASS_CORE_ATTACHED_INACTIVE = block("brass_chunk_loader/core_attached_inactive");

    public static final PartialModel STATION_ATTACHMENT = block("station_attachment");

    /**
     * Was {@code getCorePartial} in the per-type renderers.
     */
    public static PartialModel core(LoaderType type, boolean attached, boolean active) {
        if (type == LoaderType.BRASS) {
            if (attached) return active ? BRASS_CORE_ATTACHED_ACTIVE : BRASS_CORE_ATTACHED_INACTIVE;
            return active ? BRASS_CORE_ACTIVE : BRASS_CORE_INACTIVE;
        }
        if (attached) return active ? ANDESITE_CORE_ATTACHED_ACTIVE : ANDESITE_CORE_ATTACHED_INACTIVE;
        return active ? ANDESITE_CORE_ACTIVE : ANDESITE_CORE_INACTIVE;
    }

    private static PartialModel block(String path) {
        return PartialModel.of(CreatePowerLoader.asResource("block/" + path));
    }

    public static void register() {
    }
}
