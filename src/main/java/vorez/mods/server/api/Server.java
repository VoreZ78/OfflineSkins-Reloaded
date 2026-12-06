package vorez.mods.server.api;

import com.mojang.logging.LogUtils;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;
import org.slf4j.Logger;

import static vorez.lib.SimpleShareSystem.inputLog;

public class Server {

    private static volatile MinecraftServer currentServer;
    private static volatile String worldLevelName;
    private static final Logger LOG = LogUtils.getLogger();

    public static void registerServer() {

        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            currentServer = server;
            worldLevelName = server.getWorldData().getLevelName();
            LOG.info(inputLog(server, "Started", worldLevelName));
        });

        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            if (currentServer == server) {
                LOG.info(inputLog(server, "Stopped", worldLevelName));
                currentServer = null;
                worldLevelName = null;
            }
        });
    }

    public static MinecraftServer getServer() {
        return currentServer;
    }
}
