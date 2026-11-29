package vorez.mods.server.network.skins;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.UUID;

public record SkinPayloadRequest(UUID recipientId) implements CustomPacketPayload {
    public static final Type<SkinPayloadRequest> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("offlineskins-reloaded", "skin_request"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SkinPayloadRequest> CODEC =
            StreamCodec.composite(
                    UUIDUtil.STREAM_CODEC,
                    SkinPayloadRequest::recipientId,
                    SkinPayloadRequest::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}