package vorez.plugins.server.init.spigot;

import org.bukkit.plugin.java.JavaPlugin;
import vorez.plugins.server.messages.ServerMessages;
import vorez.plugins.server.network.ShareNetwork;
import vorez.plugins.server.network.capes.ServerCapeShare;
import vorez.plugins.server.network.skins.ServerSkinShare;

public class ServerOfflineSkinsReloaded extends JavaPlugin {

    private static ServerOfflineSkinsReloaded instance;

    @Override
    public void onEnable() {
        instance = this;
        ShareNetwork.registerSkinsPayloads();
        ShareNetwork.registerCapesPayloads();

        ServerSkinShare.registerSkin();
        ServerCapeShare.registerCape();

        ServerMessages.registerModLogs();

        ShareNetwork.pingShareSystem();
    }

    @Override
    public void onDisable() {
        ServerMessages.unregisterModLogs();

        getServer().getMessenger().unregisterIncomingPluginChannel(this);
        getServer().getMessenger().unregisterOutgoingPluginChannel(this);

        instance = null;
    }

    public static ServerOfflineSkinsReloaded getInstance() {
        return instance;
    }
}
