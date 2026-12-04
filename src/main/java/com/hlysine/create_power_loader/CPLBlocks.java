package com.hlysine.create_power_loader;

import com.hlysine.create_power_loader.content.ChunkLoaderMovementBehaviour;
import com.hlysine.create_power_loader.content.LoaderType;
import com.hlysine.create_power_loader.content.andesitechunkloader.AndesiteChunkLoaderBlock;
import com.hlysine.create_power_loader.content.brasschunkloader.BrassChunkLoaderBlock;
import com.hlysine.create_power_loader.content.emptychunkloader.EmptyChunkLoaderBlock;
import com.hlysine.create_power_loader.content.emptychunkloader.EmptyChunkLoaderBlockItem;
import com.zurrtum.create.api.behaviour.movement.MovementBehaviour;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * PORT-NOTE(26.1 Fabric): was a Registrate chain. Blocks and their items are registered directly, as Create Fly does.
 * Datagen-only parts (blockstates, item models, tags, loot) come from the committed {@code src/generated/resources};
 * the {@code create:contraption_controlled} and mineable tags are there too.
 */
public class CPLBlocks {
    public static final EmptyChunkLoaderBlock EMPTY_ANDESITE_CHUNK_LOADER = register(
            "empty_andesite_chunk_loader",
            p -> new EmptyChunkLoaderBlock(p, () -> CPLBlockEntityTypes.EMPTY_ANDESITE_CHUNK_LOADER),
            loaderProperties(MapColor.PODZOL)
    );

    public static final AndesiteChunkLoaderBlock ANDESITE_CHUNK_LOADER = register(
            "andesite_chunk_loader",
            AndesiteChunkLoaderBlock::new,
            loaderProperties(MapColor.PODZOL).lightLevel(state -> 4)
    );

    public static final EmptyChunkLoaderBlock EMPTY_BRASS_CHUNK_LOADER = register(
            "empty_brass_chunk_loader",
            p -> new EmptyChunkLoaderBlock(p, () -> CPLBlockEntityTypes.EMPTY_BRASS_CHUNK_LOADER),
            loaderProperties(MapColor.TERRACOTTA_YELLOW)
    );

    public static final BrassChunkLoaderBlock BRASS_CHUNK_LOADER = register(
            "brass_chunk_loader",
            BrassChunkLoaderBlock::new,
            loaderProperties(MapColor.TERRACOTTA_YELLOW).lightLevel(state -> 6)
    );

    public static final EmptyChunkLoaderBlockItem EMPTY_ANDESITE_CHUNK_LOADER_ITEM =
            registerItem(EMPTY_ANDESITE_CHUNK_LOADER, EmptyChunkLoaderBlockItem::createAndesite);
    public static final BlockItem ANDESITE_CHUNK_LOADER_ITEM = registerItem(ANDESITE_CHUNK_LOADER, BlockItem::new);
    public static final EmptyChunkLoaderBlockItem EMPTY_BRASS_CHUNK_LOADER_ITEM =
            registerItem(EMPTY_BRASS_CHUNK_LOADER, EmptyChunkLoaderBlockItem::createBrass);
    public static final BlockItem BRASS_CHUNK_LOADER_ITEM = registerItem(BRASS_CHUNK_LOADER, BlockItem::new);

    private static BlockBehaviour.Properties loaderProperties(MapColor color) {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.BEACON)
                .mapColor(color)
                .isRedstoneConductor((state, getter, pos) -> false)
                .noOcclusion();
    }

    private static <T extends Block> T register(String id, Function<BlockBehaviour.Properties, T> factory, BlockBehaviour.Properties properties) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, CreatePowerLoader.asResource(id));
        return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
    }

    @SuppressWarnings("deprecation")
    private static <T extends Block, U extends BlockItem> U registerItem(T block, BiFunction<T, Item.Properties, U> factory) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, block.builtInRegistryHolder().key().identifier());
        U item = factory.apply(block, new Item.Properties().useBlockDescriptionPrefix().setId(key));
        item.registerBlocks(Item.BY_BLOCK, item);
        return Registry.register(BuiltInRegistries.ITEM, key, item);
    }

    public static void register() {
        MovementBehaviour.REGISTRY.register(ANDESITE_CHUNK_LOADER, new ChunkLoaderMovementBehaviour(LoaderType.ANDESITE));
        MovementBehaviour.REGISTRY.register(BRASS_CHUNK_LOADER, new ChunkLoaderMovementBehaviour(LoaderType.BRASS));
    }
}
