package vorez.plugins.server.network.skins;

import vorez.plugins.server.network.PacketByteUtils;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.UUID;

public record SkinPayloadRequest(UUID recipientId) {
    public static final String ID = "offlineskins-reloaded:skin_request";

    public static SkinPayloadRequest decode(byte[] rawBytes) {
        ByteArrayInputStream in = new ByteArrayInputStream(rawBytes);
        UUID recipientId = PacketByteUtils.readUUID(in);
        return new SkinPayloadRequest(recipientId);
    }

    public byte[] encode() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PacketByteUtils.writeUUID(out, recipientId);
        return out.toByteArray();
    }
}
