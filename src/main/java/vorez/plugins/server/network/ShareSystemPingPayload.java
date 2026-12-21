package vorez.plugins.server.network;

public record ShareSystemPingPayload() {
    public static final String ID = "offlineskins-reloaded:ping";

    public static ShareSystemPingPayload decode(byte[] rawBytes) {
        return new ShareSystemPingPayload();
    }

    public byte[] encode() {
        return new byte[0];
    }
}
