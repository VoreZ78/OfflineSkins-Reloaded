package vorez.mods.server.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import vorez.lib.SimpleShareSystem;
import vorez.mods.server.network.capes.CapePayloadRequest;
import vorez.mods.server.network.capes.CapePayloadResponse;
import vorez.mods.server.network.capes.CapePayloadSync;
import vorez.mods.server.network.capes.CapePayloadUpload;
import vorez.mods.server.network.skins.SkinPayloadRequest;
import vorez.mods.server.network.skins.SkinPayloadResponse;
import vorez.mods.server.network.skins.SkinPayloadSync;
import vorez.mods.server.network.skins.SkinPayloadUpload;

import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;

public class ShareNetwork {
    private static final Map<UUID, Set<UUID>> PENDING_SKIN_REQUESTS = new HashMap<>();
    private static final Map<UUID, Set<UUID>> PENDING_CAPE_REQUESTS = new HashMap<>();
    private static final Queue<SkinPayloadSync> SKIN_QUEUE = new ConcurrentLinkedQueue<>();
    private static final Queue<CapePayloadSync> CAPE_QUEUE = new ConcurrentLinkedQueue<>();
    public static void registerSkinsPayloads() {
        PayloadTypeRegistry.serverboundPlay().register(
                SkinPayloadUpload.TYPE,
                SkinPayloadUpload.CODEC
        );

        PayloadTypeRegistry.clientboundPlay().register(
                SkinPayloadSync.TYPE,
                SkinPayloadSync.CODEC
        );

        PayloadTypeRegistry.clientboundPlay().register(
                SkinPayloadRequest.TYPE,
                SkinPayloadRequest.CODEC
        );

        PayloadTypeRegistry.serverboundPlay().register(
                SkinPayloadResponse.TYPE,
                SkinPayloadResponse.CODEC
        );
    }

    public static void registerCapesPayloads() {
        PayloadTypeRegistry.serverboundPlay().register(
                CapePayloadUpload.TYPE,
                CapePayloadUpload.CODEC
        );

        PayloadTypeRegistry.clientboundPlay().register(
                CapePayloadSync.TYPE,
                CapePayloadSync.CODEC
        );

        PayloadTypeRegistry.clientboundPlay().register(
                CapePayloadRequest.TYPE,
                CapePayloadRequest.CODEC
        );

        PayloadTypeRegistry.serverboundPlay().register(
                CapePayloadResponse.TYPE,
                CapePayloadResponse.CODEC
        );
    }

    public static void pingShareSystem() {
        PayloadTypeRegistry.serverboundPlay().register(
                ShareSystemPingPayload.TYPE,
                ShareSystemPingPayload.CODEC
        );

        ServerPlayNetworking.registerGlobalReceiver(
                ShareSystemPingPayload.TYPE,
                (payload, context) -> {}
        );
    }

    public static void sendSkin(MinecraftServer server, ServerPlayer owner, SkinPayloadSync payload) {
        if (server == null || owner == null || payload == null)
            return;

        if (!SimpleShareSystem.shouldShareToPlayers(server))
            return;

        for (ServerPlayer recipient : server.getPlayerList().getPlayers()) {
            if (recipient.getUUID().equals(owner.getUUID()))
                continue;

            if (!ServerPlayNetworking.canSend(recipient, SkinPayloadSync.TYPE))
                continue;

            ServerPlayNetworking.send(recipient, payload);
        }
    }

    public static void sendCape(MinecraftServer server, ServerPlayer owner, CapePayloadSync payload) {
        if (server == null || owner == null || payload == null)
            return;

        if (!SimpleShareSystem.shouldShareToPlayers(server))
            return;

        for (ServerPlayer recipient : server.getPlayerList().getPlayers()) {
            if (recipient.getUUID().equals(owner.getUUID()))
                continue;

            if (!ServerPlayNetworking.canSend(recipient, CapePayloadSync.TYPE))
                continue;

            ServerPlayNetworking.send(recipient, payload);
        }
    }

    public static void sendSkinToPlayer(MinecraftServer server, UUID recipientId, SkinPayloadSync payload) {
        if (server == null || recipientId == null || payload == null)
            return;

        if (!SimpleShareSystem.shouldShareToPlayers(server))
            return;

        ServerPlayer recipient = server.getPlayerList().getPlayer(recipientId);
        if (recipient == null)
            return;

        if (!ServerPlayNetworking.canSend(recipient, SkinPayloadSync.TYPE))
            return;

        ServerPlayNetworking.send(recipient, payload);
    }

    public static void sendCapeToPlayer(MinecraftServer server, UUID recipientId, CapePayloadSync payload) {
        if (server == null || recipientId == null || payload == null)
            return;

        if (!SimpleShareSystem.shouldShareToPlayers(server))
            return;

        ServerPlayer recipient = server.getPlayerList().getPlayer(recipientId);
        if (recipient == null)
            return;

        if (!ServerPlayNetworking.canSend(recipient, CapePayloadSync.TYPE))
            return;

        ServerPlayNetworking.send(recipient, payload);
    }

    public static void requestPlayerSkins(MinecraftServer server, ServerPlayer newPlayer) {
        if (server == null || newPlayer == null)
            return;

        if (!SimpleShareSystem.shouldShareToPlayers(server))
            return;

        if (!ServerPlayNetworking.canSend(newPlayer, SkinPayloadSync.TYPE))
            return;

        SkinPayloadRequest request = new SkinPayloadRequest(newPlayer.getUUID());
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.getUUID().equals(newPlayer.getUUID()))
                continue;

            if (!ServerPlayNetworking.canSend(player, SkinPayloadRequest.TYPE))
                continue;

            PENDING_SKIN_REQUESTS.computeIfAbsent(player.getUUID(), ignored -> new HashSet<>()).add(newPlayer.getUUID());
            ServerPlayNetworking.send(player, request);
        }
    }

    public static void requestPlayerCapes(MinecraftServer server, ServerPlayer newPlayer) {
        if (server == null || newPlayer == null)
            return;

        if (!SimpleShareSystem.shouldShareToPlayers(server))
            return;

        if (!ServerPlayNetworking.canSend(newPlayer, CapePayloadSync.TYPE))
            return;

        CapePayloadRequest request = new CapePayloadRequest(newPlayer.getUUID());
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.getUUID().equals(newPlayer.getUUID()))
                continue;

            if (!ServerPlayNetworking.canSend(player, CapePayloadRequest.TYPE))
                continue;

            PENDING_CAPE_REQUESTS.computeIfAbsent(player.getUUID(), ignored -> new HashSet<>()).add(newPlayer.getUUID());
            ServerPlayNetworking.send(player, request);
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