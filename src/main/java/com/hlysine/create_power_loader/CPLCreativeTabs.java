package com.hlysine.create_power_loader;

import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

/**
 * PORT-NOTE(26.1 Fabric): was a NeoForge DeferredRegister; upstream placed the tab after Create's "palettes" tab
 * ({@code withTabsBefore}), which Fabric's builder does not offer.
 */
public class CPLCreativeTabs {
    public static final ResourceKey<CreativeModeTab> MAIN_KEY = ResourceKey.create(Registries.CREATIVE_MODE_TAB, CreatePowerLoader.asResource("main"));

    public static void register() {
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, MAIN_KEY, FabricCreativeModeTab.builder()
                .title(Component.translatable("itemGroup.create_power_loader.main"))
                .icon(() -> new ItemStack(CPLBlocks.BRASS_CHUNK_LOADER_ITEM))
                .displayItems((params, output) -> {
                    output.accept(new ItemStack(CPLBlocks.EMPTY_ANDESITE_CHUNK_LOADER_ITEM));
                    output.accept(new ItemStack(CPLBlocks.EMPTY_BRASS_CHUNK_LOADER_ITEM));
                    output.accept(new ItemStack(CPLBlocks.ANDESITE_CHUNK_LOADER_ITEM));
                    output.accept(new ItemStack(CPLBlocks.BRASS_CHUNK_LOADER_ITEM));
                })
                .build());
    }
}
