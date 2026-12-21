package vorez.plugins.server.network.skins;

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

public class ServerSkinShare implements PluginMessageListener, Listener {

    private static final ServerSkinShare INSTANCE = new ServerSkinShare();

    public static void registerSkin() {
        ServerOfflineSkinsReloaded plugin = ServerOfflineSkinsReloaded.getInstance();

        Bukkit.getMessenger().registerIncomingPluginChannel(plugin, SkinPayloadUpload.ID, INSTANCE);
        Bukkit.getMessenger().registerIncomingPluginChannel(plugin, SkinPayloadResponse.ID, INSTANCE);

        Bukkit.getPluginManager().registerEvents(INSTANCE, plugin);
    }

    @Override
    public void onPluginMessageReceived(String channel, Player owner, byte[] message) {
        if (channel.equals(SkinPayloadUpload.ID)) {
            handleSkinUpload(SkinPayloadUpload.decode(message), owner);
        } else if (channel.equals(SkinPayloadResponse.ID)) {
            handleSkinResponse(SkinPayloadResponse.decode(message), owner);
        }
    }

    private static void handleSkinUpload(SkinPayloadUpload payload, Player owner) {
        byte[] data = payload.data();
        if (!SimpleShareSystem.isValidChunk(data, payload.index(), payload.totalChunks()))
            return;

        if (data.length == 0 && payload.totalChunks() == 1) {
            ShareNetwork.sendSkin(owner.getServer(), owner, new SkinPayloadSync(owner.getUniqueId(), 0, 1, new byte[0]));
            return;
        }

        if (!SimpleShareSystem.checkThreshold(owner.getUniqueId() + ":skin_upload"))
            return;

        if (payload.index() == 0 && !SimpleShareSystem.isSkinValidResolution(ByteBuffer.wrap(data)))
            return;

        SkinPayloadSync sync = new SkinPayloadSync(owner.getUniqueId(), payload.index(), payload.totalChunks(), data);
        ShareNetwork.sendSkin(owner.getServer(), owner, sync);
    }

    private static void handleSkinResponse(SkinPayloadResponse payload, Player owner) {
        byte[] data = payload.data();
        if (!SimpleShareSystem.isValidChunk(data, payload.index(), payload.totalChunks()))
            return;

        if (payload.recipientId() == null || payload.recipientId().equals(owner.getUniqueId()))
            return;

        if (!SimpleShareSystem.checkThreshold(owner.getUniqueId() + ":skin_response:" + payload.recipientId()))
            return;

        if (payload.index() == 0 && !SimpleShareSystem.isSkinValidResolution(ByteBuffer.wrap(data)))
            return;

        boolean isLastChunk = (payload.index() == payload.totalChunks() - 1);
        boolean allowed = isLastChunk
                ? ShareNetwork.consumeSkinRequest(owner.getUniqueId(), payload.recipientId())
                : ShareNetwork.hasSkinRequest(owner.getUniqueId(), payload.recipientId());

        if (!allowed)
            return;

        ShareNetwork.sendSkinToPlayer(owner.getServer(),
                payload.recipientId(),
                new SkinPayloadSync(owner.getUniqueId(),
                        payload.index(), payload.totalChunks(), data)
        );
    }

    @EventHandler
    public void onChannelRegister(PlayerRegisterChannelEvent event) {
        if (event.getChannel().equals(SkinPayloadSync.ID)) {
            Player player = event.getPlayer();
            ShareNetwork.requestPlayerSkins(player.getServer(), player);
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        ShareNetwork.sendSkin(player.getServer(), player, new SkinPayloadSync(player.getUniqueId(), 0, 1, new byte[0]));
        ShareNetwork.clearSkinRequests(player.getUniqueId());
        SimpleShareSystem.removeThreshold(player.getUniqueId());
    }
}
