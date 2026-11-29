package vorez.mods.skins.providers;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import vorez.lib.SimpleShareSystem;
import vorez.mods.server.network.ShareNetwork;
import vorez.mods.server.network.skins.SkinPayloadSync;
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
import vorez.mods.skins.providers.shareSystem.ClientSkinShare;

import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

public class ShareSkinProvider implements ISkinProvider {
    private static final Map<UUID, byte[]> sharedSkins = new ConcurrentHashMap<>();
    private static final Set<UUID> pendingUpdates = ConcurrentHashMap.newKeySet();
    private Function<ByteBuffer, ByteBuffer> _filter;
    private static boolean sharedSkinApplied = false;
    private static byte[] lastSharedSkinData = null;

    @Override
    public ISkin get(IPlayerProfile profile) {
        SkinData skin = new SkinData();
        if (_filter != null)
            skin.setSkinFilter(_filter);
        if (profile == null)
            return null;

        GameProfile original = (GameProfile) profile.getOriginal();
        UUID originalUUID = GameProfileCompat.id(original);
        byte[] data = sharedSkins.get(originalUUID);

        if (data == null)
            return null;

        skin.put(data, ImageUtils.judgeSkinType(data));
        return skin;
    }

    public static void shareSkin(GameProfile profile) {
        ConfigOptions options = FabricOfflineSkinsReloaded.getRuntimeConfig();
        if (profile == null)
            return;

        if (!options.shareCached || !options.useCachedSkin) {
            if (sharedSkinApplied && ClientSkinShare.removeSkin()) {
                sharedSkinApplied = false;
                lastSharedSkinData = null;
            }
            return;
        }

        ISkin skin = SkinProviderAPI.SKIN.getCachedSkin(PlayerProfile.wrapGameProfile(profile));
        if (skin == null || !skin.isDataReady())
            return;

        ByteBuffer buffer = skin.getData();
        if (!SimpleShareSystem.isSkinValidResolution(buffer))
            return;

        byte[] skinData = SimpleShareSystem.getGeneratedSkinData(buffer);
        if (!SimpleShareSystem.isValidData(skinData))
            return;

        if (sharedSkinApplied && Arrays.equals(lastSharedSkinData, skinData))
            return;

        if (!ClientSkinShare.sendSkin(skinData))
            return;

        lastSharedSkinData = skinData.clone();
        sharedSkinApplied = true;
    }

    public static void respondToRequest(UUID recipientId) {
        ConfigOptions options = FabricOfflineSkinsReloaded.getRuntimeConfig();
        if (recipientId == null)
            return;

        if (!options.shareCached || !options.useCachedSkin)
            return;

        Minecraft client = Minecraft.getInstance();
        if (client.player == null)
            return;

        GameProfile profile = client.player.getGameProfile();
        ISkin skin = SkinProviderAPI.SKIN.getCachedSkin(PlayerProfile.wrapGameProfile(profile));
        if (skin == null || !skin.isDataReady())
            return;

        ByteBuffer buffer = skin.getData();
        if (!SimpleShareSystem.isSkinValidResolution(buffer))
            return;

        byte[] skinData = SimpleShareSystem.getGeneratedSkinData(buffer);

        if (!SimpleShareSystem.isValidData(skinData))
            return;

        ClientSkinShare.sendSkin(recipientId, skinData);
    }

    public static void processReceivedSkins() {
        Minecraft client = Minecraft.getInstance();
        if (client.level == null)
            return;

        SkinPayloadSync payload;
        while ((payload = ShareNetwork.pollSkin()) != null) {
            UUID playerId = payload.playerId();
            byte[] data = payload.data();

            if (playerId == null || data == null)
                continue;

            if (data.length == 0) {
                sharedSkins.remove(playerId);
                pendingUpdates.add(playerId);
                continue;
            }

            if (!SimpleShareSystem.isValidData(data))
                continue;

            if (!SimpleShareSystem.isSkinValidResolution(ByteBuffer.wrap(data)))
                continue;

            if (!ImageUtils.validateData(data))
                continue;

            sharedSkins.put(playerId, data.clone());
            pendingUpdates.add(playerId);
        }

        for (UUID playerId : pendingUpdates) {
            Player player = client.level.getPlayerByUUID(playerId);
            if (player == null)
                continue;

            PlayerProfile profile = PlayerProfile.wrapGameProfile(player.getGameProfile());

            FabricOfflineSkinsReloaded.delaySkinAppearanceOnServer(player.getGameProfile());

            SkinUtils.clearPlayerTextureSuppliers(profile.getPlayerName());
            SkinProviderAPI.SKIN.recache(profile);
            pendingUpdates.remove(playerId);
        }
    }

    public static void clearSharedSkins() {
        sharedSkinApplied = false;
        lastSharedSkinData = null;

        sharedSkins.clear();
        pendingUpdates.clear();

        Minecraft client = Minecraft.getInstance();

        if (client.level == null)
            return;

        for (Player player : client.level.players()) {
            PlayerProfile profile = PlayerProfile.wrapGameProfile(player.getGameProfile());

            SkinUtils.clearPlayerTextureSuppliers(profile.getPlayerName());
            SkinProviderAPI.SKIN.recache(profile);
        }
    }

    public static void clearSharedSkin() {
        ClientSkinShare.removeSkin();

        sharedSkinApplied = false;
        lastSharedSkinData = null;
    }
    // For mixins
    public static ISkin getSharedSkin(GameProfile profile) {
        if (profile == null)
            return null;

        UUID originalUUID = GameProfileCompat.id(profile);
        byte[] data = sharedSkins.get(originalUUID);

        if (data == null)
            return null;

        SkinData skin = new SkinData();
        skin.setSkinFilter(ImageUtils::legacySkinFilter);
        skin.put(data, ImageUtils.judgeSkinType(data));

        return skin;
    }

    public ShareSkinProvider withFilter(Function<ByteBuffer, ByteBuffer> filter) {
        _filter = filter;
        return this;
    }
}