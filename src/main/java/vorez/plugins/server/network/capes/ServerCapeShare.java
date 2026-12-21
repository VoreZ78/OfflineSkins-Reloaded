package vorez.plugins.server.network.capes;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.messaging.PluginMessageListener;
import vorez.lib.SimpleShareSystem;
import vorez.plugins.server.init.spigot.ServerOfflineSkinsReloaded;
import vorez.plugins.server.network.ShareNetwork;

import java.nio.ByteBuffer;

public class ServerCapeShare implements PluginMessageListener, Listener {

    private static final ServerCapeShare INSTANCE = new ServerCapeShare();

    public static void registerCape() {
        ServerOfflineSkinsReloaded plugin = ServerOfflineSkinsReloaded.getInstance();

        Bukkit.getMessenger().registerIncomingPluginChannel(plugin, CapePayloadUpload.ID, INSTANCE);
        Bukkit.getMessenger().registerIncomingPluginChannel(plugin, CapePayloadResponse.ID, INSTANCE);

        Bukkit.getPluginManager().registerEvents(INSTANCE, plugin);
    }

    @Override
    public void onPluginMessageReceived(String channel, Player owner, byte[] message) {
        if (channel.equals(CapePayloadUpload.ID)) {
            handleCapeUpload(CapePayloadUpload.decode(message), owner);
        } else if (channel.equals(CapePayloadResponse.ID)) {
            handleCapeResponse(CapePayloadResponse.decode(message), owner);
        }
    }

    private static void handleCapeUpload(CapePayloadUpload payload, Player owner) {
        byte[] data = payload.data();
        if (data == null)
            return;

        if (data.length == 0) {
            ShareNetwork.sendCape(owner.getServer(), owner, new CapePayloadSync(owner.getUniqueId(), new byte[0]));
            return;
        }
        if (!SimpleShareSystem.isCapeValidResolution(ByteBuffer.wrap(data)))
            return;

        CapePayloadSync sync = new CapePayloadSync(owner.getUniqueId(), data);
        ShareNetwork.sendCape(owner.getServer(), owner, sync);
    }

    private static void handleCapeResponse(CapePayloadResponse payload, Player owner) {
        byte[] data = payload.data();

        if (data == null || !SimpleShareSystem.isCapeValidResolution(ByteBuffer.wrap(data)))
            return;

        if (payload.recipientId() == null || payload.recipientId().equals(owner.getUniqueId()))
            return;

        if (!ShareNetwork.consumeCapeRequest(owner.getUniqueId(), payload.recipientId()))
            return;

        ShareNetwork.sendCapeToPlayer(owner.getServer(), payload.recipientId(), new CapePayloadSync(owner.getUniqueId(), data));
    }

    @EventHandler
    public void onChannelRegister(org.bukkit.event.player.PlayerRegisterChannelEvent event) {
        if (event.getChannel().equals(CapePayloadSync.ID)) {
            Player player = event.getPlayer();
            ShareNetwork.requestPlayerCapes(player.getServer(), player);
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        ShareNetwork.sendCape(player.getServer(), player, new CapePayloadSync(player.getUniqueId(), new byte[0]));
        ShareNetwork.clearCapeRequests(player.getUniqueId());
    }
}
