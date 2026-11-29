package vorez.mods.skins.providers;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import vorez.lib.SimpleShareSystem;
import vorez.mods.server.network.ShareNetwork;
import vorez.mods.server.network.capes.CapePayloadSync;
import vorez.mods.skins.api.SkinProviderAPI;
import vorez.mods.skins.api.interfaces.IPlayerProfile;
import vorez.mods.skins.api.interfaces.ISkin;
import vorez.mods.skins.api.interfaces.ISkinProvider;
import vorez.mods.skins.impl.ConfigOptions;
import vorez.mods.skins.impl.GameProfileCompat;
import vorez.mods.skins.impl.PlayerProfile;
import vorez.mods.skins.impl.SkinData;
import vorez.mods.skins.impl.Utils.ImageUtils;
import vorez.mods.skins.impl.Utils.SkinUtils;
import vorez.mods.skins.init.fabric.FabricOfflineSkinsReloaded;
import vorez.mods.skins.providers.shareSystem.ClientCapeShare;

import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

public class ShareCapeProvider implements ISkinProvider {
    private static final Map<UUID, byte[]> sharedCapes = new ConcurrentHashMap<>();
    private static final Set<UUID> pendingUpdates = ConcurrentHashMap.newKeySet();
    private Function<ByteBuffer, ByteBuffer> _filter;
    private static boolean sharedCapeApplied = false;
    private static byte[] lastSharedCapeData = null;

    @Override
    public ISkin get(IPlayerProfile profile) {
        SkinData cape = new SkinData();
        if (_filter != null)
            cape.setSkinFilter(_filter);
        if (profile == null)
            return null;

        GameProfile original = (GameProfile) profile.getOriginal();
        UUID originalUUID = GameProfileCompat.id(original);
        byte[] data = sharedCapes.get(originalUUID);

        if (data == null)
            return null;

        cape.put(data, "cape");
        return cape;
    }

    public static void shareCape(GameProfile profile) {
        ConfigOptions options = FabricOfflineSkinsReloaded.getRuntimeConfig();
        if (profile == null)
            return;

        if (!options.shareCached || ! options.useCachedCape) {
            if (sharedCapeApplied && ClientCapeShare.removeCape()) {
                sharedCapeApplied = false;
                lastSharedCapeData = null;
            }
            return;
        }

        ISkin cape = SkinProviderAPI.CAPE.getCachedSkin(PlayerProfile.wrapGameProfile(profile));
        if (cape == null || !cape.isDataReady())
            return;

        ByteBuffer buffer = cape.getData();
        if (!SimpleShareSystem.isCapeValidResolution(buffer))
            return;

        byte[] capeData = SimpleShareSystem.getGeneratedCapeData(buffer);
        if (!SimpleShareSystem.isValidData(capeData))
            return;

        if (sharedCapeApplied && Arrays.equals(lastSharedCapeData, capeData))
            return;

        if (!ClientCapeShare.sendCape(capeData))
            return;

        lastSharedCapeData = capeData.clone();
        sharedCapeApplied = true;
    }

    public static void respondToRequest(UUID recipientId) {
        ConfigOptions options = FabricOfflineSkinsReloaded.getRuntimeConfig();
        if (recipientId == null)
            return;

        if (!options.shareCached || !options.useCachedCape)
            return;

        Minecraft client = Minecraft.getInstance();
        if (client.player == null)
            return;

        GameProfile profile = client.player.getGameProfile();
        ISkin cape = SkinProviderAPI.CAPE.getCachedSkin(PlayerProfile.wrapGameProfile(profile));
        if (cape == null || !cape.isDataReady())
            return;

        ByteBuffer buffer = cape.getData();
        if (!SimpleShareSystem.isCapeValidResolution(buffer))
            return;

        byte[] capeData = SimpleShareSystem.getGeneratedCapeData(buffer);
        if (!SimpleShareSystem.isValidData(capeData))
            return;

        ClientCapeShare.sendCape(recipientId, capeData);
    }

    public static void processReceivedCapes() {
        Minecraft client = Minecraft.getInstance();
        if (client.level == null)
            return;

        CapePayloadSync payload;
        while ((payload = ShareNetwork.pollCape()) != null) {
            UUID playerId = payload.playerId();
            byte[] data = payload.data();

            if (playerId == null || data == null)
                continue;

            if (data.length == 0) {
                sharedCapes.remove(playerId);
                pendingUpdates.add(playerId);
                continue;
            }

            if (!SimpleShareSystem.isValidData(data))
                continue;

            if (!SimpleShareSystem.isCapeValidResolution(ByteBuffer.wrap(data)))
                continue;

            if (!ImageUtils.validateData(data))
                continue;

            sharedCapes.put(playerId, data.clone());
            pendingUpdates.add(playerId);
        }

        for (UUID playerId : pendingUpdates) {
            Player player = client.level.getPlayerByUUID(playerId);
            if (player == null)
                continue;

            PlayerProfile profile = PlayerProfile.wrapGameProfile(player.getGameProfile());

            FabricOfflineSkinsReloaded.delayCapeAppearanceOnServer(player.getGameProfile());

            SkinUtils.clearPlayerTextureSuppliers(profile.getPlayerName());
            SkinProviderAPI.CAPE.recache(profile);
            pendingUpdates.remove(playerId);
        }
    }

    public static void clearSharedCapes() {
        sharedCapeApplied = false;
        lastSharedCapeData = null;

        sharedCapes.clear();
        pendingUpdates.clear();

        Minecraft client = Minecraft.getInstance();

        if (client.level == null)
            return;

        for (Player player : client.level.players()) {
            PlayerProfile profile = PlayerProfile.wrapGameProfile(player.getGameProfile());

            SkinUtils.clearPlayerTextureSuppliers(profile.getPlayerName());
            SkinProviderAPI.CAPE.recache(profile);
        }
    }

    public static void clearSharedCape() {
        ClientCapeShare.removeCape();

        sharedCapeApplied = false;
        lastSharedCapeData = null;
    }

    public ShareCapeProvider withFilter(Function<ByteBuffer, ByteBuffer> filter) {
        _filter = filter;
        return this;
    }
}