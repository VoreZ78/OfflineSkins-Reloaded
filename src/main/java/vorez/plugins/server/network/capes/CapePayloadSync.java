package vorez.plugins.server.network.capes;

import vorez.plugins.server.utils.PacketByteUtils;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.UUID;

public record CapePayloadSync(UUID playerId, int index, int totalChunks, byte[] data) {
    public static final String ID = "offlineskins-reloaded:cape_sync";

    public static CapePayloadSync decode(byte[] rawBytes) {
        ByteArrayInputStream in = new ByteArrayInputStream(rawBytes);
        UUID playerId = PacketByteUtils.readUUID(in);
        int index = PacketByteUtils.readVarInt(in);
        int totalChunks = PacketByteUtils.readVarInt(in);
        byte[] data = PacketByteUtils.readByteArray(in);
        return new CapePayloadSync(playerId, index, totalChunks, data);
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
