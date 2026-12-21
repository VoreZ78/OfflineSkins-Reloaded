package vorez.plugins.server.network.skins;

import vorez.plugins.server.utils.PacketByteUtils;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.UUID;

public record SkinPayloadSync(UUID playerId, int index, int totalChunks, byte[] data) {
    public static final String ID = "offlineskins-reloaded:skin_sync";

    public static SkinPayloadSync decode(byte[] rawBytes) {
        ByteArrayInputStream in = new ByteArrayInputStream(rawBytes);
        UUID playerId = PacketByteUtils.readUUID(in);
        int index = PacketByteUtils.readVarInt(in);
        int totalChunks = PacketByteUtils.readVarInt(in);
        byte[] data = PacketByteUtils.readByteArray(in);
        return new SkinPayloadSync(playerId, index, totalChunks, data);
    }

    public byte[] encode() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PacketByteUtils.writeUUID(out, playerId);
        PacketByteUtils.writeVarInt(out, index);
        PacketByteUtils.writeVarInt(out, totalChunks);
        PacketByteUtils.writeByteArray(out, data);
        return out.toByteArray();
    }
}
