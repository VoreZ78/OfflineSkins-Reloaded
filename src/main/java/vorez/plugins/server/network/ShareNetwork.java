package vorez.plugins.server.network;

import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.plugin.messaging.PluginMessageListener;
import vorez.lib.SimpleShareSystem;
import vorez.plugins.server.init.spigot.ServerOfflineSkinsReloaded;
import vorez.plugins.server.network.capes.CapePayloadRequest;
import vorez.plugins.server.network.capes.CapePayloadSync;
import vorez.plugins.server.network.skins.SkinPayloadRequest;
import vorez.plugins.server.network.skins.SkinPayloadSync;

import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;

public class ShareNetwork implements PluginMessageListener {

    private static final ShareNetwork INSTANCE = new ShareNetwork();

    private static final Map<UUID, Set<UUID>> PENDING_SKIN_REQUESTS = new HashMap<>();
    private static final Map<UUID, Set<UUID>> PENDING_CAPE_REQUESTS = new HashMap<>();
    private static final Queue<SkinPayloadSync> SKIN_QUEUE = new ConcurrentLinkedQueue<>();
    private static final Queue<CapePayloadSync> CAPE_QUEUE = new ConcurrentLinkedQueue<>();

    @Override
    public void onPluginMessageReceived(String channel, Player player, byte[] message) {
    }

    public static void registerSkinsPayloads() {
        ServerOfflineSkinsReloaded plugin = ServerOfflineSkinsReloaded.getInstance();

        Bukkit.getMessenger().registerOutgoingPluginChannel(plugin, SkinPayloadSync.ID);
        Bukkit.getMessenger().registerOutgoingPluginChannel(plugin, SkinPayloadRequest.ID);
    }

    public static void registerCapesPayloads() {
        ServerOfflineSkinsReloaded plugin = ServerOfflineSkinsReloaded.getInstance();

        Bukkit.getMessenger().registerOutgoingPluginChannel(plugin, CapePayloadSync.ID);
        Bukkit.getMessenger().registerOutgoingPluginChannel(plugin, CapePayloadRequest.ID);
    }

    public static void pingShareSystem() {
        ServerOfflineSkinsReloaded plugin = ServerOfflineSkinsReloaded.getInstance();
        Bukkit.getMessenger().registerIncomingPluginChannel(plugin, ShareSystemPingPayload.ID, INSTANCE);
    }

    public static void sendSkin(Server server, Player owner, SkinPayloadSync payload) {
        if (server == null || owner == null || payload == null)
            return;

        if (!SimpleShareSystem.shouldShareToPlayers(server))
            return;

        ServerOfflineSkinsReloaded plugin = ServerOfflineSkinsReloaded.getInstance();
        byte[] encoded = payload.encode();

        for (Player recipient : Bukkit.getOnlinePlayers()) {
            if (recipient.getUniqueId().equals(owner.getUniqueId()))
                continue;

            if (!recipient.getListeningPluginChannels().contains(SkinPayloadSync.ID))
                continue;

            recipient.sendPluginMessage(plugin, SkinPayloadSync.ID, encoded);
        }
    }

    public static void sendCape(Server server, Player owner, CapePayloadSync payload) {
        if (server == null || owner == null || payload == null)
            return;

        if (!SimpleShareSystem.shouldShareToPlayers(server))
            return;

        ServerOfflineSkinsReloaded plugin = ServerOfflineSkinsReloaded.getInstance();
        byte[] encoded = payload.encode();

        for (Player recipient : Bukkit.getOnlinePlayers()) {
            if (recipient.getUniqueId().equals(owner.getUniqueId()))
                continue;

            if (!recipient.getListeningPluginChannels().contains(CapePayloadSync.ID))
                continue;

            recipient.sendPluginMessage(plugin, CapePayloadSync.ID, encoded);
        }
    }

    public static void sendSkinToPlayer(Server server, UUID recipientId, SkinPayloadSync payload) {
        if (server == null || recipientId == null || payload == null)
            return;

        if (!SimpleShareSystem.shouldShareToPlayers(server))
            return;

        Player recipient = Bukkit.getPlayer(recipientId);
        if (recipient == null)
            return;

        if (!recipient.getListeningPluginChannels().contains(SkinPayloadSync.ID))
            return;

        recipient.sendPluginMessage(ServerOfflineSkinsReloaded.getInstance(), SkinPayloadSync.ID, payload.encode());
    }

    public static void sendCapeToPlayer(Server server, UUID recipientId, CapePayloadSync payload) {
        if (server == null || recipientId == null || payload == null)
            return;

        if (!SimpleShareSystem.shouldShareToPlayers(server))
            return;

        Player recipient = Bukkit.getPlayer(recipientId);
        if (recipient == null)
            return;

        if (!recipient.getListeningPluginChannels().contains(CapePayloadSync.ID))
            return;

        recipient.sendPluginMessage(ServerOfflineSkinsReloaded.getInstance(), CapePayloadSync.ID, payload.encode());
    }

    public static void requestPlayerSkins(Server server, Player newPlayer) {
        if (server == null || newPlayer == null)
            return;

        if (!SimpleShareSystem.shouldShareToPlayers(server))
            return;

        if (!newPlayer.getListeningPluginChannels().contains(SkinPayloadSync.ID))
            return;

        ServerOfflineSkinsReloaded plugin = ServerOfflineSkinsReloaded.getInstance();
        SkinPayloadRequest request = new SkinPayloadRequest(newPlayer.getUniqueId());
        byte[] encoded = request.encode();

        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.getUniqueId().equals(newPlayer.getUniqueId()))
                continue;

            if (!player.getListeningPluginChannels().contains(SkinPayloadRequest.ID))
                continue;

            PENDING_SKIN_REQUESTS.computeIfAbsent(player.getUniqueId(), ignored -> new HashSet<>()).add(newPlayer.getUniqueId());
            player.sendPluginMessage(plugin, SkinPayloadRequest.ID, encoded);
        }
    }

    public static void requestPlayerCapes(Server server, Player newPlayer) {
        if (server == null || newPlayer == null)
            return;

        if (!SimpleShareSystem.shouldShareToPlayers(server))
            return;

        if (!newPlayer.getListeningPluginChannels().contains(CapePayloadSync.ID))
            return;

        ServerOfflineSkinsReloaded plugin = ServerOfflineSkinsReloaded.getInstance();
        CapePayloadRequest request = new CapePayloadRequest(newPlayer.getUniqueId());
        byte[] encoded = request.encode();

        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.getUniqueId().equals(newPlayer.getUniqueId()))
                continue;

            if (!player.getListeningPluginChannels().contains(CapePayloadRequest.ID))
                continue;

            PENDING_CAPE_REQUESTS.computeIfAbsent(player.getUniqueId(), ignored -> new HashSet<>()).add(newPlayer.getUniqueId());
            player.sendPluginMessage(plugin, CapePayloadRequest.ID, encoded);
        }
    }

    public static boolean consumeSkinRequest(UUID senderId, UUID recipientId) {
        if (senderId == null || recipientId == null)
            return false;

        Set<UUID> recipients = PENDING_SKIN_REQUESTS.get(senderId);
        if (recipients == null || !recipients.remove(recipientId))
            return false;

        if (recipients.isEmpty())
            PENDING_SKIN_REQUESTS.remove(senderId);

        return true;
    }

    public static boolean consumeCapeRequest(UUID senderId, UUID recipientId) {
        if (senderId == null || recipientId == null)
            return false;

        Set<UUID> recipients = PENDING_CAPE_REQUESTS.get(senderId);
        if (recipients == null || !recipients.remove(recipientId))
            return false;

        if (recipients.isEmpty())
            PENDING_CAPE_REQUESTS.remove(senderId);

        return true;
    }

    public static boolean hasSkinRequest(UUID senderId, UUID recipientId) {
        if (senderId == null || recipientId == null)
            return false;

        Set<UUID> recipients = PENDING_SKIN_REQUESTS.get(senderId);
        return recipients != null && recipients.contains(recipientId);
    }

    public static boolean hasCapeRequest(UUID senderId, UUID recipientId) {
        if (senderId == null || recipientId == null)
            return false;

        Set<UUID> recipients = PENDING_CAPE_REQUESTS.get(senderId);
        return recipients != null && recipients.contains(recipientId);
    }

    public static void receiveSkin(SkinPayloadSync payload) {
        if (payload == null)
            return;

        SKIN_QUEUE.offer(payload);
    }

    public static void receiveCape(CapePayloadSync payload) {
        if (payload == null)
            return;

        CAPE_QUEUE.offer(payload);
    }

    public static void clearSkinQueue() {
        SKIN_QUEUE.clear();
    }

    public static void clearCapeQueue() {
        CAPE_QUEUE.clear();
    }

    public static void clearSkinRequests(UUID playerId) {
        if (playerId == null)
            return;

        PENDING_SKIN_REQUESTS.remove(playerId);

        for (Set<UUID> recipients : PENDING_SKIN_REQUESTS.values())
            recipients.remove(playerId);

        PENDING_SKIN_REQUESTS.entrySet().removeIf(entry -> entry.getValue().isEmpty());
    }

    public static void clearCapeRequests(UUID playerId) {
        if (playerId == null)
            return;

        PENDING_CAPE_REQUESTS.remove(playerId);

        for (Set<UUID> recipients : PENDING_CAPE_REQUESTS.values())
            recipients.remove(playerId);

        PENDING_CAPE_REQUESTS.entrySet().removeIf(entry -> entry.getValue().isEmpty());
    }

    public static SkinPayloadSync pollSkin() {
        return SKIN_QUEUE.poll();
    }

    public static CapePayloadSync pollCape() {
        return CAPE_QUEUE.poll();
    }
}
