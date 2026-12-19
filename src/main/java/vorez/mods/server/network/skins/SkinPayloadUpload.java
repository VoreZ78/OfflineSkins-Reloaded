package vorez.mods.server.network.skins;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record SkinPayloadUpload(int index, int totalChunks,byte[] data) implements CustomPacketPayload {
    public static final Type<SkinPayloadUpload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath("offlineskins-reloaded", "skin_upload"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SkinPayloadUpload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, SkinPayloadUpload::index,
                    ByteBufCodecs.VAR_INT, SkinPayloadUpload::totalChunks,
                    ByteBufCodecs.BYTE_ARRAY, SkinPayloadUpload::data,
                    SkinPayloadUpload::new
            );
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}