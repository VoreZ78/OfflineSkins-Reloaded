package vorez.plugins.server.network.skins;

import vorez.plugins.server.network.PacketByteUtils;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

public record SkinPayloadUpload(byte[] data) {
    public static final String ID = "offlineskins-reloaded:skin_upload";

    public static SkinPayloadUpload decode(byte[] rawBytes) {
        ByteArrayInputStream in = new ByteArrayInputStream(rawBytes);
        byte[] data = PacketByteUtils.readByteArray(in);
        return new SkinPayloadUpload(data);
    }

    public byte[] encode() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PacketByteUtils.writeByteArray(out, data);
        return out.toByteArray();
    }
}
