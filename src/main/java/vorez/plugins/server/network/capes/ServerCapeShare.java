package vorez.plugins.server.network.capes;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRegisterChannelEvent;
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
        if (!SimpleShareSystem.isValidChunk(data, payload.index(), payload.totalChunks()))
            return;

        if (data.length == 0 && payload.totalChunks() == 1) {
            ShareNetwork.sendCape(owner.getServer(), owner, new CapePayloadSync(owner.getUniqueId(), 0, 1, new byte[0]));
            return;
        }

        if (!SimpleShareSystem.checkThreshold(owner.getUniqueId() + ":cape_upload"))
            return;

        if (payload.index() == 0 && !SimpleShareSystem.isCapeValidResolution(ByteBuffer.wrap(data)))
            return;

        CapePayloadSync sync = new CapePayloadSync(owner.getUniqueId(), payload.index(), payload.totalChunks(), data);
        ShareNetwork.sendCape(owner.getServer(), owner, sync);
    }

    private static void handleCapeResponse(CapePayloadResponse payload, Player owner) {
        byte[] data = payload.data();
        if (!SimpleShareSystem.isValidChunk(data, payload.index(), payload.totalChunks()))
            return;

        if (payload.recipientId() == null || payload.recipientId().equals(owner.getUniqueId()))
            return;

        if (!SimpleShareSystem.checkThreshold(owner.getUniqueId() + ":cape_response:" + payload.recipientId()))
            return;

        if (payload.index() == 0 && !SimpleShareSystem.isCapeValidResolution(ByteBuffer.wrap(data)))
            return;

        boolean isLastChunk = (payload.index() == payload.totalChunks() - 1);
        boolean allowed = isLastChunk
                ? ShareNetwork.consumeCapeRequest(owner.getUniqueId(), payload.recipientId())
                : ShareNetwork.hasCapeRequest(owner.getUniqueId(), payload.recipientId());

        if (!allowed)
            return;

        ShareNetwork.sendCapeToPlayer(owner.getServer(),
                payload.recipientId(),
                new CapePayloadSync(owner.getUniqueId(),
                        payload.index(), payload.totalChunks(), data)
        );
    }

    @EventHandler
    public void onChannelRegister(PlayerRegisterChannelEvent event) {
        if (event.getChannel().equals(CapePayloadSync.ID)) {
            Player player = event.getPlayer();
            ShareNetwork.requestPlayerCapes(player.getServer(), player);
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        ShareNetwork.sendCape(player.getServer(), player, new CapePayloadSync(player.getUniqueId(), 0, 1, new byte[0]));
        ShareNetwork.clearCapeRequests(player.getUniqueId());
        SimpleShareSystem.removeThreshold(player.getUniqueId());
    }
}
