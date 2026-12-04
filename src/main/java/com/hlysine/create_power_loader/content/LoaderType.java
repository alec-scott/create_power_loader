package com.hlysine.create_power_loader.content;

import com.zurrtum.create.client.catnip.lang.Lang;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

public enum LoaderType implements StringRepresentable {
    ANDESITE, BRASS;

    @Override
    public @NotNull String getSerializedName() {
        return Lang.asId(name());
    }
}
