package vorez.plugins.server.messages;

import org.bukkit.Bukkit;
import vorez.plugins.server.init.spigot.ServerOfflineSkinsReloaded;

import java.util.logging.Logger;

import static vorez.lib.SimpleShareSystem.inputLog;

public class ServerMessages {
    private static volatile org.bukkit.Server currentServer;
    private static volatile String worldLevelName;
    private static volatile boolean canLog = false;
    public static void registerModLogs() {
        ServerOfflineSkinsReloaded plugin = ServerOfflineSkinsReloaded.getInstance();
        Logger log = plugin.getLogger();

        currentServer = Bukkit.getServer();
        worldLevelName = Bukkit.getWorlds().isEmpty() ? "world" : Bukkit.getWorlds().get(0).getName();
        canLog = false;

        String msg = inputLog(currentServer, "Started", worldLevelName);
        log.info(msg);
        canLog = true;
    }

    public static void unregisterModLogs() {
        ServerOfflineSkinsReloaded plugin = ServerOfflineSkinsReloaded.getInstance();
        if (currentServer != null) {
            if (canLog && plugin != null) {
                String msg = inputLog(currentServer, "Stopped", worldLevelName);
                plugin.getLogger().info(msg);
            }
            currentServer = null;
            worldLevelName = null;
            canLog = false;
        }
    }
}
