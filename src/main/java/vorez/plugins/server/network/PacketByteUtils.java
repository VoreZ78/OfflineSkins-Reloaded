package vorez.plugins.server.network;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.UUID;

public class PacketByteUtils {

    public static int readVarInt(ByteArrayInputStream in) {
        int value = 0;
        int position = 0;
        int currentByte;

        while (true) {
            currentByte = in.read();
            if (currentByte == -1) throw new RuntimeException("Unexpected end of stream while reading VarInt");

            value |= (currentByte & 0x7F) << position;
            if ((currentByte & 0x80) == 0) break;

            position += 7;
            if (position >= 32) throw new RuntimeException("VarInt is too big");
        }
        return value;
    }

    public static void writeVarInt(ByteArrayOutputStream out, int value) {
        while (true) {
            if ((value & ~0x7F) == 0) {
                out.write(value);
                return;
            }
            out.write((value & 0x7F) | 0x80);
            value >>>= 7;
        }
    }

    public static byte[] readByteArray(ByteArrayInputStream in) {
        int length = readVarInt(in);
        if (length == 0) return new byte[0];
        byte[] data = new byte[length];
        int read = in.read(data, 0, length);
        if (read < length) {
            throw new RuntimeException("Expected " + length + " bytes, got " + read);
        }
        return data;
    }

    public static void writeByteArray(ByteArrayOutputStream out, byte[] data) {
        writeVarInt(out, data.length);
        try {
            out.write(data);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static UUID readUUID(ByteArrayInputStream in) {
        byte[] bytes = new byte[16];
        if (in.read(bytes, 0, 16) < 16) {
            throw new RuntimeException("Unexpected end of stream while reading UUID");
        }
        ByteBuffer buffer = ByteBuffer.wrap(bytes);
        return new UUID(buffer.getLong(), buffer.getLong());
    }

    public static void writeUUID(ByteArrayOutputStream out, UUID uuid) {
        ByteBuffer buffer = ByteBuffer.allocate(16);
        buffer.putLong(uuid.getMostSignificantBits());
        buffer.putLong(uuid.getLeastSignificantBits());
        try {
            out.write(buffer.array());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
