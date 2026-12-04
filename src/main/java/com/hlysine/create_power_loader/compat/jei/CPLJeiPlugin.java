package com.hlysine.create_power_loader.compat.jei;

import com.hlysine.create_power_loader.CPLBlocks;
import com.hlysine.create_power_loader.CreatePowerLoader;
import com.zurrtum.create.client.compat.jei.JeiClientPlugin;
import com.zurrtum.create.client.compat.jei.display.MysteriousItemConversionDisplay;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.Identifier;

import java.util.List;

/**
 * PORT-NOTE(26.1 Fabric): was {@code CPLRecipes}, which added to Create's static list of mysterious conversions.
 * Create Fly's list is fixed, so the two conversions are added to its category from here (JEI entrypoint, loaded
 * only with JEI).
 */
public class CPLJeiPlugin implements IModPlugin {
    @Override
    public Identifier getPluginUid() {
        return CreatePowerLoader.asResource("jei_plugin");
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(JeiClientPlugin.MYSTERY_CONVERSION, List.of(
                new MysteriousItemConversionDisplay(CreatePowerLoader.asResource("to_andesite_chunk_loader"),
                        CPLBlocks.EMPTY_ANDESITE_CHUNK_LOADER_ITEM, CPLBlocks.ANDESITE_CHUNK_LOADER_ITEM),
                new MysteriousItemConversionDisplay(CreatePowerLoader.asResource("to_brass_chunk_loader"),
                        CPLBlocks.EMPTY_BRASS_CHUNK_LOADER_ITEM, CPLBlocks.BRASS_CHUNK_LOADER_ITEM)
        ));
    }
}
