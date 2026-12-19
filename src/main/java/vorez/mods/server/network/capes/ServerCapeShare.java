package vorez.mods.server.network.capes;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import vorez.lib.SimpleShareSystem;
import vorez.mods.server.network.ShareNetwork;

import java.nio.ByteBuffer;

public class ServerCapeShare {
    private static void handleCapeUpload(CapePayloadUpload payload, ServerPlayNetworking.Context context) {
        ServerPlayer owner = context.player();
        byte[] data = payload.data();
        if (!SimpleShareSystem.isValidChunk(data, payload.index(), payload.totalChunks()))
            return;

        if (data.length == 0 && payload.totalChunks() == 1) {
            ShareNetwork.sendCape(context.server(), owner, new CapePayloadSync(owner.getUUID(), 0, 1, new byte[0]));
            return;
        }

        if (!SimpleShareSystem.checkThreshold(owner.getUUID() + ":cape_upload"))
            return;

        if (payload.index() == 0 && !SimpleShareSystem.isCapeValidResolution(ByteBuffer.wrap(data)))
            return;

        CapePayloadSync sync = new CapePayloadSync(owner.getUUID(), payload.index(), payload.totalChunks(), data);
        ShareNetwork.sendCape(context.server(), owner, sync);
    }

    private static void handleCapeResponse(CapePayloadResponse payload, ServerPlayNetworking.Context context) {
        ServerPlayer owner = context.player();
        byte[] data = payload.data();
        if (!SimpleShareSystem.isValidChunk(data, payload.index(), payload.totalChunks()))
            return;

        if (payload.recipientId() == null || payload.recipientId().equals(owner.getUUID()))
            return;

        if (!SimpleShareSystem.checkThreshold(owner.getUUID() + ":cape_response:" + payload.recipientId()))
            return;

        if (payload.index() == 0 && !SimpleShareSystem.isCapeValidResolution(ByteBuffer.wrap(data)))
            return;

        boolean isLastChunk = (payload.index() == payload.totalChunks() - 1);
        boolean allowed = isLastChunk
                ? ShareNetwork.consumeCapeRequest(owner.getUUID(), payload.recipientId())
                : ShareNetwork.hasCapeRequest(owner.getUUID(), payload.recipientId());

        if (!allowed)
            return;

        ShareNetwork.sendCapeToPlayer(context.server(),
                payload.recipientId(),
                new CapePayloadSync(owner.getUUID(),
                        payload.index(), payload.totalChunks(), data)
        );
    }

    public static void registerCape() {
        ServerPlayNetworking.registerGlobalReceiver(
                CapePayloadUpload.TYPE,
                ServerCapeShare::handleCapeUpload
        );
        ServerPlayNetworking.registerGlobalReceiver(
                CapePayloadResponse.TYPE,
                ServerCapeShare::handleCapeResponse
        );
        ServerPlayerEvents.LEAVE.register(player -> {
            ShareNetwork.sendCape(player.level().getServer(), player, new CapePayloadSync(player.getUUID(), 0, 1, new byte[0]));
            ShareNetwork.clearCapeRequests(player.getUUID());
            SimpleShareSystem.removeThreshold(player.getUUID());
        });
        ServerPlayerEvents.JOIN.register(player ->
                ShareNetwork.requestPlayerCapes(player.level().getServer(), player));
    }
}
