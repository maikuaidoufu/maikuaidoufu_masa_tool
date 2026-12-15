package cn.maikuaidoufu;

import cn.maikuaidoufu.net.RegionNetworking;
import cn.maikuaidoufu.server.FeaturePermissions;
import cn.maikuaidoufu.server.PermissionCommands;
import cn.maikuaidoufu.server.RegionManager;
import cn.maikuaidoufu.server.RegionStore;
import cn.maikuaidoufu.server.ServerConfig;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MasaToolMod implements ModInitializer
{
    public static final String MOD_ID = "maikuaidoufu_masa_tool";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize()
    {
        RegionNetworking.registerPayloads();
        RegionNetworking.registerServerHandlers();
        PermissionCommands.register();

        ServerLifecycleEvents.SERVER_STARTED.register(server ->
        {
            ServerConfig.load();
            FeaturePermissions.load();
            RegionStore.load(server);
        });

        ServerLifecycleEvents.SERVER_STOPPING.register(server -> RegionStore.save());
        ServerLifecycleEvents.SERVER_STOPPED.register(server ->
        {
            RegionManager.clear();
            RegionNetworking.clearRateLimits();
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> RegionStore.tick());

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
        {
            RegionNetworking.sendSnapshot(handler.player);
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
            RegionNetworking.onPlayerDisconnect(handler.player)
        );

        LOGGER.info("Doufu's Masa Tool common/server initialized");
    }
}
