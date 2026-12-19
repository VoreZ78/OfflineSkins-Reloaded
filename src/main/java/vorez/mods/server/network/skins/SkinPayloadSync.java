package vorez.mods.server.network.skins;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.UUID;

public record SkinPayloadSync(UUID playerId, int index, int totalChunks, byte[] data) implements CustomPacketPayload {
    public static final Type<SkinPayloadSync> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("offlineskins-reloaded", "skin_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SkinPayloadSync> CODEC =
            StreamCodec.composite(
                    UUIDUtil.STREAM_CODEC, SkinPayloadSync::playerId,
                    ByteBufCodecs.VAR_INT, SkinPayloadSync::index,
                    ByteBufCodecs.VAR_INT, SkinPayloadSync::totalChunks,
                    ByteBufCodecs.BYTE_ARRAY, SkinPayloadSync::data,
                    SkinPayloadSync::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
