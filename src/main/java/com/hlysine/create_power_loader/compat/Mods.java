package com.hlysine.create_power_loader.compat;

import net.fabricmc.loader.api.FabricLoader;

/**
 * For compatibility with and without another mod present, we have to define load conditions of the specific code
 */
public enum Mods {
    JEI("jei");

    private final String id;

    Mods(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public boolean isLoaded() {
        return FabricLoader.getInstance().isModLoaded(id);
    }
}
