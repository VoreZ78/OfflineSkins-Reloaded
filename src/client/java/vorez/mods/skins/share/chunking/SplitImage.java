package vorez.mods.skins.share.chunking;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public final class SplitImage {
    public static final int ABSOLUTE_WEIGHT = 28 * 1024;

    private SplitImage() {}

    public static List<ChunkingUtils> split(UUID transferId, byte[] fullData) {
        List<ChunkingUtils> chunks = new ArrayList<>();
        if (fullData == null || fullData.length == 0) {
            return chunks;
        }

        int totalChunks = (int) Math.ceil((double) fullData.length / ABSOLUTE_WEIGHT);

        for (int i = 0; i < totalChunks; i++) {
            int start = i * ABSOLUTE_WEIGHT;
            int end = Math.min(fullData.length, start + ABSOLUTE_WEIGHT);

            byte[] part = Arrays.copyOfRange(fullData, start, end);
            chunks.add(new ChunkingUtils(transferId, i, totalChunks, part));
        }

        return chunks;
    }
}
