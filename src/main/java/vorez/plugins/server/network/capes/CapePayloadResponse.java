package vorez.plugins.server.network.capes;

import vorez.plugins.server.network.PacketByteUtils;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.UUID;

public record CapePayloadResponse(UUID recipientId, byte[] data) {
    public static final String ID = "offlineskins-reloaded:cape_response";

    public static CapePayloadResponse decode(byte[] rawBytes) {
        ByteArrayInputStream in = new ByteArrayInputStream(rawBytes);
        UUID recipientId = PacketByteUtils.readUUID(in);
        byte[] data = PacketByteUtils.readByteArray(in);
        return new CapePayloadResponse(recipientId, data);
    }

    public byte[] encode() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PacketByteUtils.writeUUID(out, recipientId);
        PacketByteUtils.writeByteArray(out, data);
        return out.toByteArray();
    }
}
