package vorez.mods.skins.providers.shareSystem;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import vorez.lib.SimpleShareSystem;
import vorez.mods.server.network.ShareNetwork;
import vorez.mods.server.network.capes.CapePayloadRequest;
import vorez.mods.server.network.capes.CapePayloadResponse;
import vorez.mods.server.network.capes.CapePayloadSync;
import vorez.mods.server.network.capes.CapePayloadUpload;
import vorez.mods.skins.providers.ShareCapeProvider;

import java.util.UUID;

public class ClientCapeShare {
    public static boolean sendCape(byte[] capeData) {
        if (!SimpleShareSystem.isValidData(capeData))
            return false;

        if (!ClientPlayNetworking.canSend(CapePayloadUpload.TYPE))
            return false;

        ClientPlayNetworking.send(new CapePayloadUpload(capeData));
        return true;
    }

    public static boolean sendCape(UUID recipientId, byte[] capeData) {
        if (recipientId == null || !SimpleShareSystem.isValidData(capeData))
            return false;

        if (!ClientPlayNetworking.canSend(CapePayloadResponse.TYPE))
            return false;

        ClientPlayNetworking.send(new CapePayloadResponse(recipientId, capeData));
        return true;
    }

    public static boolean removeCape() {
        if (!ClientPlayNetworking.canSend(CapePayloadUpload.TYPE))
            return false;

        ClientPlayNetworking.send(new CapePayloadUpload(new byte[0]));
        return true;
    }

    public static void registerReceiver() {
        ClientPlayNetworking.registerGlobalReceiver(
                CapePayloadRequest.TYPE,
                (payload, context) -> {
                    context.client().execute(() -> {
                        if (context.client().player == null)
                            return;

                        ShareCapeProvider.respondToRequest(payload.recipientId());
                    });
                }
        );
        ClientPlayNetworking.registerGlobalReceiver(
                CapePayloadSync.TYPE,
                (payload, context) -> {
                    ShareNetwork.receiveCape(payload);
                }
        );
    }
}
