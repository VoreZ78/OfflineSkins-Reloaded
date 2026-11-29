package vorez.mods.skins.providers.shareSystem;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import vorez.lib.SimpleShareSystem;
import vorez.mods.server.network.ShareNetwork;
import vorez.mods.server.network.skins.SkinPayloadRequest;
import vorez.mods.server.network.skins.SkinPayloadResponse;
import vorez.mods.server.network.skins.SkinPayloadSync;
import vorez.mods.server.network.skins.SkinPayloadUpload;
import vorez.mods.skins.providers.ShareSkinProvider;

import java.util.UUID;

public class ClientSkinShare {
    public static boolean sendSkin(byte[] skinData) {
        if (!SimpleShareSystem.isValidData(skinData))
            return false;

        if (!ClientPlayNetworking.canSend(SkinPayloadUpload.TYPE))
            return false;

        ClientPlayNetworking.send(new SkinPayloadUpload(skinData));
        return true;
    }

    public static boolean sendSkin(UUID recipientId, byte[] skinData) {
        if (recipientId == null || !SimpleShareSystem.isValidData(skinData))
            return false;

        if (!ClientPlayNetworking.canSend(SkinPayloadResponse.TYPE))
            return false;

        ClientPlayNetworking.send(new SkinPayloadResponse(recipientId, skinData));
        return true;
    }

    public static boolean removeSkin() {
        if (!ClientPlayNetworking.canSend(SkinPayloadUpload.TYPE))
            return false;

        ClientPlayNetworking.send(new SkinPayloadUpload(new byte[0]));
        return true;
    }

    public static void registerReceiver() {
        ClientPlayNetworking.registerGlobalReceiver(
                SkinPayloadRequest.TYPE,
                (payload, context) -> {
                    context.client().execute(() -> {
                        if (context.client().player == null)
                            return;

                        ShareSkinProvider.respondToRequest(payload.recipientId());
                    });
                }
        );
        ClientPlayNetworking.registerGlobalReceiver(
                SkinPayloadSync.TYPE,
                (payload, context) -> {
                    ShareNetwork.receiveSkin(payload);
                }
        );
    }
}
