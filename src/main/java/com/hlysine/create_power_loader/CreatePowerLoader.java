package com.hlysine.create_power_loader;

import com.hlysine.create_power_loader.config.CPLConfigs;
import com.hlysine.create_power_loader.content.ChunkLoadManager;
import com.hlysine.create_power_loader.content.ChunkTickets;
import com.mojang.logging.LogUtils;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;

/**
 * PORT-NOTE(26.1 Fabric): was the NeoForge {@code @Mod} class.
 * <ul>
 *     <li>Registrate → direct registration ({@link CPLBlocks}, {@link CPLBlockEntityTypes}, {@link CPLCreativeTabs});
 *     the tooltip modifier moved to the client ({@code CreatePowerLoaderClient}).</li>
 *     <li>NeoForge ticket controller → {@link ChunkTickets}: tickets are added back on {@code ServerLevelEvents.LOAD}
 *     and validated on the level's first tick.</li>
 *     <li>{@code LevelTickEvent.Pre} → {@code ServerTickEvents.START_LEVEL_TICK}.</li>
 *     <li>{@code RegisterCommandsEvent} → {@link CommandRegistrationCallback}.</li>
 *     <li>JEI conversion recipes: registered by {@code compat.jei.CPLJeiPlugin} (JEI entrypoint).</li>
 * </ul>
 */
public class CreatePowerLoader implements ModInitializer {
    public static final String MODID = "create_power_loader";
    private static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public void onInitialize() {
        CPLTags.register();
        CPLBlocks.register();
        CPLBlockEntityTypes.register();
        CPLCreativeTabs.register();
        ChunkLoadManager.register();

        CPLConfigs.register();

        ServerLevelEvents.LOAD.register((server, level) -> ChunkTickets.onLevelLoad(level));
        ServerTickEvents.START_LEVEL_TICK.register(ChunkLoadManager::onServerWorldTick);
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> CPLCommands.register(dispatcher));
    }

    public static Identifier asResource(String path) {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }
}
