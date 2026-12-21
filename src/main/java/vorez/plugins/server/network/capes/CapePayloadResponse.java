package vorez.plugins.server.network.capes;

import vorez.plugins.server.utils.PacketByteUtils;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.UUID;

public record CapePayloadResponse(UUID recipientId, int index, int totalChunks, byte[] data) {
    public static final String ID = "offlineskins-reloaded:cape_response";

    public static CapePayloadResponse decode(byte[] rawBytes) {
        ByteArrayInputStream in = new ByteArrayInputStream(rawBytes);
        UUID recipientId = PacketByteUtils.readUUID(in);
        int index = PacketByteUtils.readVarInt(in);
        int totalChunks = PacketByteUtils.readVarInt(in);
        byte[] data = PacketByteUtils.readByteArray(in);
        return new CapePayloadResponse(recipientId, index, totalChunks, data);
    }

    public byte[] encode() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PacketByteUtils.writeUUID(out, recipientId);
        PacketByteUtils.writeVarInt(out, index);
        PacketByteUtils.writeVarInt(out, totalChunks);
        PacketByteUtils.writeByteArray(out, data);
        return out.toByteArray();
    }
}
