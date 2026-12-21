package vorez.plugins.server.network.capes;

import vorez.plugins.server.utils.PacketByteUtils;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

public record CapePayloadUpload(int index, int totalChunks, byte[] data) {
    public static final String ID = "offlineskins-reloaded:cape_upload";

    public static CapePayloadUpload decode(byte[] rawBytes) {
        ByteArrayInputStream in = new ByteArrayInputStream(rawBytes);
        int index = PacketByteUtils.readVarInt(in);
        int totalChunks = PacketByteUtils.readVarInt(in);
        byte[] data = PacketByteUtils.readByteArray(in);
        return new CapePayloadUpload(index, totalChunks, data);
    }

    public byte[] encode() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PacketByteUtils.writeVarInt(out, index);
        PacketByteUtils.writeVarInt(out, totalChunks);
        PacketByteUtils.writeByteArray(out, data);
        return out.toByteArray();
    }
}
