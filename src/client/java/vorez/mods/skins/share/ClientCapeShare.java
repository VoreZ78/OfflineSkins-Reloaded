package vorez.mods.skins.share;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import vorez.lib.SimpleShareSystem;
import vorez.mods.server.network.ShareNetwork;
import vorez.mods.server.network.capes.CapePayloadRequest;
import vorez.mods.server.network.capes.CapePayloadResponse;
import vorez.mods.server.network.capes.CapePayloadSync;
import vorez.mods.server.network.capes.CapePayloadUpload;
import vorez.mods.skins.providers.ShareCapeProvider;
import vorez.mods.skins.share.chunking.ChunkingUtils;
import vorez.mods.skins.share.chunking.GlueImage;
import vorez.mods.skins.share.chunking.SplitImage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ScheduledFuture;

public class ClientCapeShare {
    private static final GlueImage CAPE_GLUER = new GlueImage();
    private static List<ScheduledFuture<?>> activeUploadTasks = Collections.emptyList();

    private static void cancelActiveUpload() {
        for (ScheduledFuture<?> future : activeUploadTasks) {
            future.cancel(false);
        }
        activeUploadTasks = Collections.emptyList();
    }

    public static boolean sendCape(byte[] capeData) {
        if (!SimpleShareSystem.isValidData(capeData))
            return false;

        if (!ClientPlayNetworking.canSend(CapePayloadUpload.TYPE))
            return false;

        cancelActiveUpload();

        if (capeData.length <= SplitImage.ABSOLUTE_WEIGHT) {
            ClientPlayNetworking.send(new CapePayloadUpload(0, 1, capeData));
            return true;
        }

        UUID transferId = UUID.randomUUID();
        List<Runnable> tasks = new ArrayList<>();
        for (ChunkingUtils chunk : SplitImage.split(transferId, capeData)) {
            tasks.add(() -> {
                if (ClientPlayNetworking.canSend(CapePayloadUpload.TYPE)) {
                    ClientPlayNetworking.send(new CapePayloadUpload(chunk.index(), chunk.totalChunks(), chunk.data()));
                }
            });
        }
        activeUploadTasks = SimpleShareSystem.scheduleChunks(tasks);
        return true;
    }

    public static boolean sendCape(UUID recipientId, byte[] capeData) {
        if (recipientId == null || !SimpleShareSystem.isValidData(capeData))
            return false;

        if (!ClientPlayNetworking.canSend(CapePayloadResponse.TYPE))
            return false;

        if (capeData.length <= SplitImage.ABSOLUTE_WEIGHT) {
            ClientPlayNetworking.send(new CapePayloadResponse(recipientId, 0, 1, capeData));
            return true;
        }

        List<Runnable> tasks = new ArrayList<>();
        for (ChunkingUtils chunk : SplitImage.split(recipientId, capeData)) {
            tasks.add(() -> {
                if (ClientPlayNetworking.canSend(CapePayloadResponse.TYPE)) {
                    ClientPlayNetworking.send(new CapePayloadResponse(recipientId, chunk.index(), chunk.totalChunks(), chunk.data()));
                }
            });
        }
        SimpleShareSystem.scheduleChunks(tasks);
        return true;
    }

    public static boolean removeCape() {
        cancelActiveUpload();

        if (!ClientPlayNetworking.canSend(CapePayloadUpload.TYPE))
            return false;

        ClientPlayNetworking.send(new CapePayloadUpload(0, 1, new byte[0]));
        return true;
    }

    public static void clearBuffer() {
        cancelActiveUpload();
        CAPE_GLUER.clear();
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
                    if (payload.totalChunks() == 1) {
                        if (payload.data() == null || payload.data().length == 0) {
                            CAPE_GLUER.remove(payload.playerId());
                        }
                        ShareNetwork.receiveCape(payload);
                        return;
                    }

                    ChunkingUtils chunk = new ChunkingUtils(payload.playerId(), payload.index(), payload.totalChunks(), payload.data());
                    byte[] fullCape = CAPE_GLUER.addChunk(chunk);

                    if (fullCape != null) {
                        ShareNetwork.receiveCape(new CapePayloadSync(payload.playerId(), 0, 1, fullCape));
                    }
                }
        );
    }
}
