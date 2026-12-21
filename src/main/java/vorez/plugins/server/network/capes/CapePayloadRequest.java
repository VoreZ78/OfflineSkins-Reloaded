package vorez.plugins.server.network.capes;

import vorez.plugins.server.network.PacketByteUtils;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.UUID;

public record CapePayloadRequest(UUID recipientId) {
    public static final String ID = "offlineskins-reloaded:cape_request";

    public static CapePayloadRequest decode(byte[] rawBytes) {
        ByteArrayInputStream in = new ByteArrayInputStream(rawBytes);
        UUID recipientId = PacketByteUtils.readUUID(in);
        return new CapePayloadRequest(recipientId);
    }

    public byte[] encode() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PacketByteUtils.writeUUID(out, recipientId);
        return out.toByteArray();
    }
}
