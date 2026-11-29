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
        if (data == null)
            return;

        if (data.length == 0) {
            ShareNetwork.sendSkin(context.server(), owner, new SkinPayloadSync(owner.getUUID(), new byte[0]));
            return;
        }
        if (!SimpleShareSystem.isSkinValidResolution(ByteBuffer.wrap(data)))
            return;

        SkinPayloadSync sync = new SkinPayloadSync(owner.getUUID(), data);
        ShareNetwork.sendSkin(context.server(), owner, sync);
    }
    private static void handleSkinResponse(SkinPayloadResponse payload, ServerPlayNetworking.Context context) {
        ServerPlayer owner = context.player();
        byte[] data = payload.data();

        if (data == null || !SimpleShareSystem.isSkinValidResolution(ByteBuffer.wrap(data)))
            return;

        if (payload.recipientId() == null || payload.recipientId().equals(owner.getUUID()))
            return;

        if (!ShareNetwork.consumeSkinRequest(owner.getUUID(), payload.recipientId()))
            return;

        ShareNetwork.sendSkinToPlayer(context.server(), payload.recipientId(), new SkinPayloadSync(owner.getUUID(), data));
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
            ShareNetwork.sendSkin(player.level().getServer(), player, new SkinPayloadSync(player.getUUID(), new byte[0]));
            ShareNetwork.clearSkinRequests(player.getUUID());
        });
        ServerPlayerEvents.JOIN.register(player ->
                ShareNetwork.requestPlayerSkins(player.level().getServer(), player));
    }
}