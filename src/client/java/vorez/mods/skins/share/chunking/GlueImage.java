package vorez.mods.skins.share.chunking;

import vorez.lib.SimpleShareSystem;

import java.io.ByteArrayOutputStream;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class GlueImage {
    private final Map<UUID, byte[][]> storage = new ConcurrentHashMap<>();

    public byte[] addChunk(ChunkingUtils chunk) {
        if (chunk == null
                || chunk.transferId() == null
                || !SimpleShareSystem.isValidChunk(chunk.data(), chunk.index(), chunk.totalChunks())) {
            return null;
        }

        byte[][] box = storage.computeIfAbsent(chunk.transferId(),
                id -> new byte[chunk.totalChunks()][]);

        if (box.length != chunk.totalChunks()) {
            box = new byte[chunk.totalChunks()][];
            storage.put(chunk.transferId(), box);
        }

        box[chunk.index()] = chunk.data();

        for (byte[] imagePart : box) {
            if (imagePart == null) {
                return null;
            }
        }

        storage.remove(chunk.transferId());
        ByteArrayOutputStream result = new ByteArrayOutputStream();
        for (byte[] imagePart : box) {
            result.writeBytes(imagePart);
        }

        return result.toByteArray();
    }

    public void remove(UUID transferId) {
        if (transferId != null) {
            storage.remove(transferId);
        }
    }

    public void clear() {
        storage.clear();
    }
}
