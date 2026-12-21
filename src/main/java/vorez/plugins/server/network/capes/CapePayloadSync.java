package vorez.plugins.server.network.capes;

import vorez.plugins.server.network.PacketByteUtils;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.UUID;

public record CapePayloadSync(UUID playerId, byte[] data) {
    public static final String ID = "offlineskins-reloaded:cape_sync";

    public static CapePayloadSync decode(byte[] rawBytes) {
        ByteArrayInputStream in = new ByteArrayInputStream(rawBytes);
        UUID playerId = PacketByteUtils.readUUID(in);
        byte[] data = PacketByteUtils.readByteArray(in);
        return new CapePayloadSync(playerId, data);
    }

    public byte[] encode() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PacketByteUtils.writeUUID(out, playerId);
        PacketByteUtils.writeByteArray(out, data);
        return out.toByteArray();
    }
}
