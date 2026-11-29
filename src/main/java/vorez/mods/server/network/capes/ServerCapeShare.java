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
        if (data == null)
            return;

        if (data.length == 0) {
            ShareNetwork.sendCape(context.server(), owner, new CapePayloadSync(owner.getUUID(), new byte[0]));
            return;
        }
        if (!SimpleShareSystem.isCapeValidResolution(ByteBuffer.wrap(data)))
            return;

        CapePayloadSync sync = new CapePayloadSync(owner.getUUID(), data);
        ShareNetwork.sendCape(context.server(), owner, sync);
    }
    private static void handleCapeResponse(CapePayloadResponse payload, ServerPlayNetworking.Context context) {
        ServerPlayer owner = context.player();
        byte[] data = payload.data();

        if (data == null || !SimpleShareSystem.isCapeValidResolution(ByteBuffer.wrap(data)))
            return;

        if (payload.recipientId() == null || payload.recipientId().equals(owner.getUUID()))
            return;

        if (!ShareNetwork.consumeCapeRequest(owner.getUUID(), payload.recipientId()))
            return;

        ShareNetwork.sendCapeToPlayer(context.server(), payload.recipientId(), new CapePayloadSync(owner.getUUID(), data));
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
            ShareNetwork.sendCape(player.level().getServer(), player, new CapePayloadSync(player.getUUID(), new byte[0]));
            ShareNetwork.clearCapeRequests(player.getUUID());
        });
        ServerPlayerEvents.JOIN.register(player ->
                ShareNetwork.requestPlayerCapes(player.level().getServer(), player));
    }
}