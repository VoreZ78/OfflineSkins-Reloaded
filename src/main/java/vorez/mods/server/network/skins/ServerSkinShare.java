package vorez.mods.server.network.skins;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import vorez.lib.SimpleShareSystem;
import vorez.mods.server.network.ShareNetwork;

import java.nio.ByteBuffer;

public class ServerSkinShare {
    private static void handleSkinUpload(SkinPayloadUpload payload, ServerPlayNetworking.Context context) {
        ServerPlayer owner = context.player();
        byte[] data = payload.data();
        if (!SimpleShareSystem.isValidChunk(data, payload.index(), payload.totalChunks()))
            return;

        if (data.length == 0 && payload.totalChunks() == 1) {
            ShareNetwork.sendSkin(context.server(), owner, new SkinPayloadSync(owner.getUUID(), 0, 1, new byte[0]));
            return;
        }

        if (!SimpleShareSystem.checkThreshold(owner.getUUID() + ":skin_upload"))
            return;

        if (payload.index() == 0 && !SimpleShareSystem.isSkinValidResolution(ByteBuffer.wrap(data)))
            return;

        SkinPayloadSync sync = new SkinPayloadSync(owner.getUUID(), payload.index(), payload.totalChunks(), data);
        ShareNetwork.sendSkin(context.server(), owner, sync);
    }

    private static void handleSkinResponse(SkinPayloadResponse payload, ServerPlayNetworking.Context context) {
        ServerPlayer owner = context.player();
        byte[] data = payload.data();
        if (!SimpleShareSystem.isValidChunk(data, payload.index(), payload.totalChunks()))
            return;

        if (payload.recipientId() == null || payload.recipientId().equals(owner.getUUID()))
            return;

        if (!SimpleShareSystem.checkThreshold(owner.getUUID() + ":skin_response:" + payload.recipientId()))
            return;

        if (payload.index() == 0 && !SimpleShareSystem.isSkinValidResolution(ByteBuffer.wrap(data)))
            return;

        boolean isLastChunk = (payload.index() == payload.totalChunks() - 1);
        boolean allowed = isLastChunk
                ? ShareNetwork.consumeSkinRequest(owner.getUUID(), payload.recipientId())
                : ShareNetwork.hasSkinRequest(owner.getUUID(), payload.recipientId());

        if (!allowed)
            return;

        ShareNetwork.sendSkinToPlayer(context.server(),
                payload.recipientId(),
                new SkinPayloadSync(owner.getUUID(),
                        payload.index(), payload.totalChunks(), data)
        );
    }

    public static void registerSkin() {
        ServerPlayNetworking.registerGlobalReceiver(
                SkinPayloadUpload.TYPE,
                ServerSkinShare::handleSkinUpload
        );
        ServerPlayNetworking.registerGlobalReceiver(
                SkinPayloadResponse.TYPE,
                ServerSkinShare::handleSkinResponse
        );
        ServerPlayerEvents.LEAVE.register(player -> {
            ShareNetwork.sendSkin(player.level().getServer(), player, new SkinPayloadSync(player.getUUID(), 0, 1, new byte[0]));
            ShareNetwork.clearSkinRequests(player.getUUID());
            SimpleShareSystem.removeThreshold(player.getUUID());
        });
        ServerPlayerEvents.JOIN.register(player ->
                ShareNetwork.requestPlayerSkins(player.level().getServer(), player));
    }
}
