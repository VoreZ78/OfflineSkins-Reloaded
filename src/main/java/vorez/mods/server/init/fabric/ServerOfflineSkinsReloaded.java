package vorez.mods.server.init.fabric;

import net.fabricmc.api.ModInitializer;
import vorez.mods.server.api.Server;
import vorez.mods.server.network.ShareNetwork;
import vorez.mods.server.network.capes.ServerCapeShare;
import vorez.mods.server.network.skins.ServerSkinShare;

public class ServerOfflineSkinsReloaded implements ModInitializer {

    @Override
    public void onInitialize() {
        ShareNetwork.registerSkinsPayloads();
        ShareNetwork.registerCapesPayloads();

        ServerSkinShare.registerSkin();
        ServerCapeShare.registerCape();

        Server.registerModLogs();

        ShareNetwork.pingShareSystem();
    }
}
