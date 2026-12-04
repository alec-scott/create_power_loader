package com.hlysine.create_power_loader.config;

import com.hlysine.create_power_loader.CreatePowerLoader;
import com.zurrtum.create.api.stress.BlockStressValues;
import com.zurrtum.create.catnip.config.Builder;

/**
 * PORT-NOTE(26.1 Fabric): was a NeoForge {@code ModConfigSpec} built from catnip's {@code ConfigBase}. Now Create
 * Fly's catnip config ({@link Builder}, a JSON file per type under the config directory). It is not synced to clients:
 * a client reads its own copy (only used for the core animation, particles and contraption rendering), which can
 * differ from the server's.
 */
public class CPLConfigs {
    private static CServer server;

    public static void register() {
        server = Builder.create(CServer::new, CreatePowerLoader.MODID, "server");
        BlockStressValues.IMPACTS.registerProvider(server::getImpact);
    }

    public static CServer server() {
        return server;
    }
}
