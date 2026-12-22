package vorez.mods.server.messages;

import com.mojang.logging.LogUtils;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import org.slf4j.Logger;
import vorez.lib.SimpleShareSystem;

import static vorez.lib.SimpleShareSystem.inputLog;

public class ServerMessages {

    private static volatile MinecraftServer currentServer;
    private static volatile String worldLevelName;
    private static volatile boolean canLog = false;
    private static final Logger LOG = LogUtils.getLogger();

    public static void registerModLogs() {

        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            currentServer = server;
            worldLevelName = server.getWorldData().getLevelName();
            canLog = false;
            if (SimpleShareSystem.judgeServerType(server) == SimpleShareSystem.ServerType.SINGLEPLAYER)
                return;
            LOG.info(inputLog(server, "Started", worldLevelName));
            canLog = true;
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (!canLog && currentServer == server) {
                if (SimpleShareSystem.judgeServerType(server) == SimpleShareSystem.ServerType.LAN) {
                    LOG.info(inputLog(server, "Started", worldLevelName));
                    canLog = true;
                }
            }
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            if (currentServer == server) {
                if (canLog) {
                    LOG.info(inputLog(server, "Stopped", worldLevelName));
                }
                currentServer = null;
                worldLevelName = null;
                canLog = false;
            }
        });
    }
}
