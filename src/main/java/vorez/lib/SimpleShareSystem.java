package vorez.lib;

import net.minecraft.server.MinecraftServer;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.*;

public class SimpleShareSystem {
    private static final int MAXIMUM_HD_RESOLUTION = 4096;
    public static final int ABSOLUTE_WEIGHT = 28 * 1024;
    public static final int THRESHOLD_TIME = 75;
    public static Map<String, Long> THRESHOLD = new ConcurrentHashMap<>();

    public static byte[] copyBuffer(ByteBuffer data) {
        ByteBuffer buffer = data.asReadOnlyBuffer();

        byte[] result = new byte[buffer.remaining()];
        buffer.get(result);

        return result;
    }

    public static byte[] getGeneratedSkinData(ByteBuffer generatedSkin) {
        return copyBuffer(generatedSkin);
    }

    public static byte[] getGeneratedCapeData(ByteBuffer generatedCape)  {
        return copyBuffer(generatedCape);
    }

    public static boolean isValidData(byte[] data) {
        return data != null && data.length > 0 && data.length <= 4 * 1024 * 1024;
    }

    public static boolean isValidChunk(byte[] data, int index, int totalChunks) {
        return data != null
                && data.length <= ABSOLUTE_WEIGHT
                && totalChunks <= 150
                && index >= 0
                && index < totalChunks;
    }


    public static boolean validateData(ByteBuffer buffer) {
        if (buffer == null || buffer.remaining() < 8)
            return false;

        ByteBuffer copy = buffer.asReadOnlyBuffer().order(ByteOrder.BIG_ENDIAN);

        return copy.get() == (byte) 0x89 &&
                copy.get() == (byte) 0x50 &&
                copy.get() == (byte) 0x4E &&
                copy.get() == (byte) 0x47 &&
                copy.get() == (byte) 0x0D &&
                copy.get() == (byte) 0x0A &&
                copy.get() == (byte) 0x1A &&
                copy.get() == (byte) 0x0A;
    }

    public static boolean isSkinValidResolution(ByteBuffer buffer) {
        if (buffer == null || buffer.remaining() < 24)
            return false;

        ByteBuffer copy = buffer.asReadOnlyBuffer().order(ByteOrder.BIG_ENDIAN);
        if (!validateData(copy))
            return false;

        copy.position(copy.position() + 8);
        if (copy.getInt() != 13)
            return false;

        if (copy.get() != 'I' ||
                copy.get() != 'H' ||
                copy.get() != 'D' ||
                copy.get() != 'R')
            return false;

        long width = Integer.toUnsignedLong(copy.getInt());
        long height = Integer.toUnsignedLong(copy.getInt());
        if (width == 0 || height == 0 || width > MAXIMUM_HD_RESOLUTION || height > MAXIMUM_HD_RESOLUTION)
            return false;

        if (width % 64 != 0)
            return false;

        long scale = width / 64;

        return height == 32 * scale || height == 64 * scale;
    }

    public static boolean isCapeValidResolution(ByteBuffer buffer) {
        if (buffer == null || buffer.remaining() < 24)
            return false;

        ByteBuffer copy = buffer.asReadOnlyBuffer().order(ByteOrder.BIG_ENDIAN);
        if (!validateData(copy))
            return false;

        copy.position(copy.position() + 8);
        if (copy.getInt() != 13)
            return false;

        if (copy.get() != 'I' ||
                copy.get() != 'H' ||
                copy.get() != 'D' ||
                copy.get() != 'R')
            return false;

        long width = Integer.toUnsignedLong(copy.getInt());
        long height = Integer.toUnsignedLong(copy.getInt());
        if (width == 0 || height == 0 || width > MAXIMUM_HD_RESOLUTION || height > MAXIMUM_HD_RESOLUTION)
            return false;

        if (width % 64 == 0) {
            long scale = width / 64;
            if (height == 32 * scale)
                return true;
        }

        if (width % 22 == 0) {
            long scale = width / 22;
            return height == 17 * scale;
        }

        return false;
    }

    public enum ServerType {
        UNKNOWN,
        DEDICATED,
        LAN,
        SINGLEPLAYER
    }

    public static ServerType judgeServerType(MinecraftServer server) {
        if (server == null)
            return ServerType.UNKNOWN;

        if (server.isDedicatedServer())
            return ServerType.DEDICATED;

        if (server.isSingleplayer() && !server.isPublished()) {
            return ServerType.SINGLEPLAYER;
        } else if (server.isSingleplayer() && server.isPublished()) {
            return ServerType.LAN;
        }

        return ServerType.UNKNOWN;
    }

    public static String inputLog(MinecraftServer server, String srvStatus, String levelName) {
        ServerType serverType = judgeServerType(server);
        if (serverType == ServerType.SINGLEPLAYER)
            return null;

        String type = switch (serverType) {
            case DEDICATED -> "Dedicated server";
            case LAN -> "Integrated server";
            case SINGLEPLAYER -> "I am not going to be logged 😭";
            case UNKNOWN -> "Unknown server";
        };

        return "[OfflineSkins Reloaded Share System] " + srvStatus + " on " + type + " [" + levelName + "]";
    }

    public static boolean shouldShareToPlayers(MinecraftServer server) {
        if (server == null) {
            return false;
        }

        return server.getPlayerList().getPlayers().size() > 1;
    }

    public static boolean checkThreshold(String key) {
        if (key == null) return false;

        long now = System.currentTimeMillis();
        long last = THRESHOLD.getOrDefault(key, 0L);

        if (now - last < (THRESHOLD_TIME - 35)) {
            return false;
        }
        THRESHOLD.put(key, now);
        return true;
    }

    public static void removeThreshold(UUID playerId) {
        if (playerId == null) return;
        String prefix = playerId.toString();
        THRESHOLD.keySet().removeIf(k -> k.startsWith(prefix));
    }

    private static final ScheduledExecutorService CHUNK_SCHEDULER =
            Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r, "OfflineSkins-Reloaded-Chunk-Sender");
                t.setDaemon(true);
                return t;
            });

    public static List<ScheduledFuture<?>> scheduleChunks(List<Runnable> sendTasks) {
        List<ScheduledFuture<?>> futures = new ArrayList<>(sendTasks.size());
        for (int i = 0; i < sendTasks.size(); i++) {
            Runnable task = sendTasks.get(i);
            long delayMs = (long) (i + 1) * THRESHOLD_TIME;
            futures.add(CHUNK_SCHEDULER.schedule(task, delayMs, TimeUnit.MILLISECONDS));
        }
        return futures;
    }

}
