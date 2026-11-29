package vorez.mods.server.network.capes;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.UUID;

public record CapePayloadRequest(UUID recipientId) implements CustomPacketPayload {
    public static final Type<CapePayloadRequest> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("offlineskins-reloaded", "cape_request"));

    public static final StreamCodec<RegistryFriendlyByteBuf, CapePayloadRequest> CODEC =
            StreamCodec.composite(
                    UUIDUtil.STREAM_CODEC,
                    CapePayloadRequest::recipientId,
                    CapePayloadRequest::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}