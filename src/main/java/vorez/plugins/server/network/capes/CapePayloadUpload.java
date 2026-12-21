package vorez.plugins.server.network.capes;

import vorez.plugins.server.network.PacketByteUtils;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

public record CapePayloadUpload(byte[] data) {
    public static final String ID = "offlineskins-reloaded:cape_upload";

    public static CapePayloadUpload decode(byte[] rawBytes) {
        ByteArrayInputStream in = new ByteArrayInputStream(rawBytes);
        byte[] data = PacketByteUtils.readByteArray(in);
        return new CapePayloadUpload(data);
    }

    public byte[] encode() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PacketByteUtils.writeByteArray(out, data);
        return out.toByteArray();
    }
}
