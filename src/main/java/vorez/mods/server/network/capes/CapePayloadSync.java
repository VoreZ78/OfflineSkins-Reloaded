package vorez.mods.server.network.capes;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.UUID;

public record CapePayloadSync(UUID playerId, byte[] data) implements CustomPacketPayload {
    public static final Type<CapePayloadSync> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("offlineskins-reloaded", "cape_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, CapePayloadSync> CODEC =
            StreamCodec.composite(
                    UUIDUtil.STREAM_CODEC,
                    CapePayloadSync::playerId,
                    ByteBufCodecs.BYTE_ARRAY,
                    CapePayloadSync::data,
                    CapePayloadSync::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
