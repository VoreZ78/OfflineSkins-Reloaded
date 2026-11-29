package vorez.mods.server.network.capes;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.UUID;

public record CapePayloadResponse(UUID recipientId, byte[] data) implements CustomPacketPayload {
    public static final Type<CapePayloadResponse> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("offlineskins-reloaded", "cape_response"));

    public static final StreamCodec<RegistryFriendlyByteBuf, CapePayloadResponse> CODEC =
            StreamCodec.composite(
                    UUIDUtil.STREAM_CODEC,
                    CapePayloadResponse::recipientId,
                    ByteBufCodecs.BYTE_ARRAY,
                    CapePayloadResponse::data,
                    CapePayloadResponse::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}