package vorez.plugins.server.network.skins;

import vorez.plugins.server.network.PacketByteUtils;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.UUID;

public record SkinPayloadSync(UUID playerId, byte[] data) {
    public static final String ID = "offlineskins-reloaded:skin_sync";

    public static SkinPayloadSync decode(byte[] rawBytes) {
        ByteArrayInputStream in = new ByteArrayInputStream(rawBytes);
        UUID playerId = PacketByteUtils.readUUID(in);
        byte[] data = PacketByteUtils.readByteArray(in);
        return new SkinPayloadSync(playerId, data);
    }

    public byte[] encode() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PacketByteUtils.writeUUID(out, playerId);
        PacketByteUtils.writeByteArray(out, data);
        return out.toByteArray();
    }
}
