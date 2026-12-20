package vorez.mods.skins.share;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import vorez.lib.SimpleShareSystem;
import vorez.mods.server.network.ShareNetwork;
import vorez.mods.server.network.skins.SkinPayloadRequest;
import vorez.mods.server.network.skins.SkinPayloadResponse;
import vorez.mods.server.network.skins.SkinPayloadSync;
import vorez.mods.server.network.skins.SkinPayloadUpload;
import vorez.mods.skins.providers.ShareSkinProvider;
import vorez.mods.skins.share.chunking.ChunkingUtils;
import vorez.mods.skins.share.chunking.GlueImage;
import vorez.mods.skins.share.chunking.SplitImage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ScheduledFuture;

public class ClientSkinShare {
    private static final GlueImage SKIN_GLUER = new GlueImage();
    private static List<ScheduledFuture<?>> activeUploadTasks = Collections.emptyList();

    private static void cancelActiveUpload() {
        for (ScheduledFuture<?> future : activeUploadTasks) {
            future.cancel(false);
        }
        activeUploadTasks = Collections.emptyList();
    }

    public static boolean sendSkin(byte[] skinData) {
        if (!SimpleShareSystem.isValidData(skinData))
            return false;

        if (!ClientPlayNetworking.canSend(SkinPayloadUpload.TYPE))
            return false;

        cancelActiveUpload();

        if (skinData.length <= SplitImage.ABSOLUTE_WEIGHT) {
            ClientPlayNetworking.send(new SkinPayloadUpload(0, 1, skinData));
            return true;
        }

        UUID transferId = UUID.randomUUID();
        List<Runnable> tasks = new ArrayList<>();
        for (ChunkingUtils chunk : SplitImage.split(transferId, skinData)) {
            tasks.add(() -> {
                if (ClientPlayNetworking.canSend(SkinPayloadUpload.TYPE)) {
                    ClientPlayNetworking.send(new SkinPayloadUpload(chunk.index(), chunk.totalChunks(), chunk.data()));
                }
            });
        }
        activeUploadTasks = SimpleShareSystem.scheduleChunks(tasks);
        return true;
    }

    public static boolean sendSkin(UUID recipientId, byte[] skinData) {
        if (recipientId == null || !SimpleShareSystem.isValidData(skinData))
            return false;

        if (!ClientPlayNetworking.canSend(SkinPayloadResponse.TYPE))
            return false;

        if (skinData.length <= SplitImage.ABSOLUTE_WEIGHT) {
            ClientPlayNetworking.send(new SkinPayloadResponse(recipientId, 0, 1, skinData));
            return true;
        }

        List<Runnable> tasks = new ArrayList<>();
        for (ChunkingUtils chunk : SplitImage.split(recipientId, skinData)) {
            tasks.add(() -> {
                if (ClientPlayNetworking.canSend(SkinPayloadResponse.TYPE)) {
                    ClientPlayNetworking.send(new SkinPayloadResponse(recipientId, chunk.index(), chunk.totalChunks(), chunk.data()));
                }
            });
        }
        SimpleShareSystem.scheduleChunks(tasks);
        return true;
    }

    public static boolean removeSkin() {
        cancelActiveUpload();

        if (!ClientPlayNetworking.canSend(SkinPayloadUpload.TYPE))
            return false;

        ClientPlayNetworking.send(new SkinPayloadUpload(0, 1, new byte[0]));
        return true;
    }

    public static void clearBuffer() {
        cancelActiveUpload();
        SKIN_GLUER.clear();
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
                    if (payload.totalChunks() == 1) {
                        if (payload.data() == null || payload.data().length == 0) {
                            SKIN_GLUER.remove(payload.playerId());
                        }
                        ShareNetwork.receiveSkin(payload);
                        return;
                    }

                    ChunkingUtils chunk = new ChunkingUtils(payload.playerId(), payload.index(), payload.totalChunks(), payload.data());
                    byte[] fullSkin = SKIN_GLUER.addChunk(chunk);

                    if (fullSkin != null) {
                        ShareNetwork.receiveSkin(new SkinPayloadSync(payload.playerId(), 0, 1, fullSkin));
                    }
                }
        );
    }
}
