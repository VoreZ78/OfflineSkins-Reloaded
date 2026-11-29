package vorez.mods.server.api;

import com.mojang.logging.LogUtils;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;
import org.slf4j.Logger;

public class IntegratedServer {

    private static volatile MinecraftServer currentServer;
    private static volatile String worldLevelName;
    private static final Logger LOG = LogUtils.getLogger();

    public static void registerIntegratedServer() {

        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            if (!server.isDedicatedServer()) {
                currentServer = server;
                worldLevelName = server.getWorldData().getLevelName();
                LOG.info("[OfflineSkins Reloaded Share System] Started integrated server [{}]", worldLevelName);
            }
        });

        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            if (currentServer == server) {
                LOG.info("[OfflineSkins Reloaded Share System] Stopped integrated server [{}]", worldLevelName);
                currentServer = null;
                worldLevelName = null;
            }
        });
    }

    public static boolean isRunning() {
        return currentServer != null;
    }

    public static MinecraftServer getServer() {
        return currentServer;
    }
}
