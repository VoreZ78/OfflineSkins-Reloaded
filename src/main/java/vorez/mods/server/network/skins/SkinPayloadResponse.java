package vorez.mods.server.network.skins;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.UUID;

public record SkinPayloadResponse(UUID recipientId, int index, int totalChunks, byte[] data) implements CustomPacketPayload {
    public static final Type<SkinPayloadResponse> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("offlineskins-reloaded", "skin_response"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SkinPayloadResponse> CODEC =
            StreamCodec.composite(
                    UUIDUtil.STREAM_CODEC, SkinPayloadResponse::recipientId,
                    ByteBufCodecs.VAR_INT, SkinPayloadResponse::index,
                    ByteBufCodecs.VAR_INT, SkinPayloadResponse::totalChunks,
                    ByteBufCodecs.BYTE_ARRAY, SkinPayloadResponse::data,
                    SkinPayloadResponse::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
