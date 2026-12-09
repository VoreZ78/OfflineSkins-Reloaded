package vorez.mods.server.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ShareSystemPingPayload() implements CustomPacketPayload {
    public static final Type<ShareSystemPingPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("offlineskins-reloaded", "ping"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ShareSystemPingPayload> CODEC =
            StreamCodec.unit(new ShareSystemPingPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
