package com.hlysine.create_power_loader.client.ponder;

import com.hlysine.create_power_loader.CPLBlocks;
import com.hlysine.create_power_loader.CreatePowerLoader;
import com.zurrtum.create.client.infrastructure.ponder.AllCreatePonderTags;
import com.zurrtum.create.client.ponder.api.level.PonderLevel;
import com.zurrtum.create.client.ponder.api.registration.IndexExclusionHelper;
import com.zurrtum.create.client.ponder.api.registration.PonderPlugin;
import com.zurrtum.create.client.ponder.api.registration.PonderSceneRegistrationHelper;
import com.zurrtum.create.client.ponder.api.registration.PonderTagRegistrationHelper;
import com.zurrtum.create.client.ponder.api.registration.SharedTextRegistrationHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

/**
 * PORT-NOTE(26.1 Fabric): keyed by {@link Item} (Create Fly style) instead of Registrate entries.
 */
public class CPLPonders implements PonderPlugin {

    @Override
    public String getModId() {
        return CreatePowerLoader.MODID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<Identifier> helper) {
        PonderSceneRegistrationHelper<Item> HELPER = helper.withKeyFunction(BuiltInRegistries.ITEM::getKey);

        HELPER.forComponents(CPLBlocks.ANDESITE_CHUNK_LOADER_ITEM)
                .addStoryBoard("andesite_chunk_loader/basic_usage", AndesiteChunkLoaderScenes::basicUsage, AllCreatePonderTags.KINETIC_APPLIANCES)
                .addStoryBoard("andesite_chunk_loader/redstone", AndesiteChunkLoaderScenes::redstone, AllCreatePonderTags.KINETIC_APPLIANCES);
        HELPER.forComponents(CPLBlocks.BRASS_CHUNK_LOADER_ITEM)
                .addStoryBoard("brass_chunk_loader/basic_usage", BrassChunkLoaderScenes::basicUsage, AllCreatePonderTags.KINETIC_APPLIANCES)
                .addStoryBoard("brass_chunk_loader/redstone", BrassChunkLoaderScenes::redstone, AllCreatePonderTags.KINETIC_APPLIANCES)
                .addStoryBoard("brass_chunk_loader/loading_contraptions", BrassChunkLoaderScenes::loadingContraptions, AllCreatePonderTags.KINETIC_APPLIANCES)
                .addStoryBoard("brass_chunk_loader/attach_station", BrassChunkLoaderScenes::attachStation, AllCreatePonderTags.KINETIC_APPLIANCES);
        HELPER.forComponents(CPLBlocks.EMPTY_ANDESITE_CHUNK_LOADER_ITEM, CPLBlocks.EMPTY_BRASS_CHUNK_LOADER_ITEM)
                .addStoryBoard("empty_chunk_loader/usage", EmptyChunkLoaderScenes::usage);
    }

    @Override
    public void registerTags(PonderTagRegistrationHelper<Identifier> helper) {
        PonderTagRegistrationHelper<Item> HELPER = helper.withKeyFunction(BuiltInRegistries.ITEM::getKey);

        HELPER.addToTag(AllCreatePonderTags.KINETIC_APPLIANCES)
                .add(CPLBlocks.ANDESITE_CHUNK_LOADER_ITEM)
                .add(CPLBlocks.BRASS_CHUNK_LOADER_ITEM);
    }

    @Override
    public void registerSharedText(SharedTextRegistrationHelper helper) {
    }

    @Override
    public void onPonderLevelRestore(PonderLevel ponderLevel) {
    }

    @Override
    public void indexExclusions(IndexExclusionHelper helper) {
    }
}
