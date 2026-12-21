package vorez.plugins.server.network.skins;

import vorez.plugins.server.network.PacketByteUtils;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.UUID;

public record SkinPayloadResponse(UUID recipientId, byte[] data) {
    public static final String ID = "offlineskins-reloaded:skin_response";

    public static SkinPayloadResponse decode(byte[] rawBytes) {
        ByteArrayInputStream in = new ByteArrayInputStream(rawBytes);
        UUID recipientId = PacketByteUtils.readUUID(in);
        byte[] data = PacketByteUtils.readByteArray(in);
        return new SkinPayloadResponse(recipientId, data);
    }

    public byte[] encode() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PacketByteUtils.writeUUID(out, recipientId);
        PacketByteUtils.writeByteArray(out, data);
        return out.toByteArray();
    }
}
