package vorez.lib;

import org.bukkit.Bukkit;
import org.bukkit.Server;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class SimpleShareSystem {
    private static final int MAXIMUM_HD_RESOLUTION = 4096;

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
        return data != null && data.length > 0;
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

    public static String inputLog(Server server, String srvStatus, String levelName) {
        Server target = server != null ? server : Bukkit.getServer();
        String type = target.getName();
        return "[OfflineSkins Reloaded Share System] " + srvStatus + " on " + type + " [" + levelName + "]";
    }

    public static boolean shouldShareToPlayers(Server server) {
        if (server == null) {
            return false;
        }

        return server.getOnlinePlayers().size() > 1;
    }
}
