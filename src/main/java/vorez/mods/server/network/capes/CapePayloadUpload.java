package vorez.mods.server.network.capes;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record CapePayloadUpload(int index, int totalChunks, byte[] data) implements CustomPacketPayload {
    public static final Type<CapePayloadUpload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("offlineskins-reloaded", "cape_upload"));

    public static final StreamCodec<RegistryFriendlyByteBuf, CapePayloadUpload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, CapePayloadUpload::index,
                    ByteBufCodecs.VAR_INT, CapePayloadUpload::totalChunks,
                    ByteBufCodecs.BYTE_ARRAY, CapePayloadUpload::data,
                    CapePayloadUpload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
