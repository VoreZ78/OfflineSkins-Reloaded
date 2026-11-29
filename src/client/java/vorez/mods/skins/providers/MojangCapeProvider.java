package vorez.mods.skins.providers;

import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTextures;
import vorez.lib.SharedPool;
import vorez.mods.skins.api.interfaces.IPlayerProfile;
import vorez.mods.skins.api.interfaces.ISkin;
import vorez.mods.skins.api.interfaces.ISkinProvider;
import vorez.mods.skins.impl.MojangProfileTextures;
import vorez.mods.skins.impl.Shared;
import vorez.mods.skins.impl.SkinData;
import vorez.mods.skins.impl.Utils.ImageUtils;

import java.nio.ByteBuffer;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;

public class MojangCapeProvider implements ISkinProvider {
    private Function<ByteBuffer, ByteBuffer> _filter;

    @Override
    public ISkin get(IPlayerProfile profile) {
        SkinData cape = new SkinData();
        if (_filter != null)
            cape.setSkinFilter(_filter);
        AtomicBoolean active = new AtomicBoolean(true);
        AtomicReference<UUID> requestedUUID = new AtomicReference<>();
        cape.setRemovalListener(ignored -> active.set(false));
        cape.setMojangUUIDListener(ignored -> loadCape(profile, cape, active, requestedUUID));
        loadCape(profile, cape, active, requestedUUID);
        return cape;
    }

    private void loadCape(IPlayerProfile profile, SkinData cape, AtomicBoolean active, AtomicReference<UUID> requestedUUID) {
        UUID uuid = profile.getPlayerUUID();
        if (!active.get() || Shared.isOfflinePlayer(uuid, profile.getPlayerName()))
            return;
        UUID previous = requestedUUID.getAndSet(uuid);
        if (uuid.equals(previous))
            return;
        SharedPool.execute(() -> {
            if (!active.get())
                return;

            MojangProfileTextures.Textures textures = MojangProfileTextures.get(uuid);
            if (!active.get())
                return;

            String url = textures.capeUrl();
            if (url != null) {
                Shared.downloadImage(url, Runnable::run)
                        .thenAccept(optional -> optional.ifPresent(data -> {
                            if (active.get() && ImageUtils.validateData(data)) {
                                cape.put(data, "cape");
                            }
                        }));
            }
        });
    }

    public MojangCapeProvider withFilter(Function<ByteBuffer, ByteBuffer> filter) {
        _filter = filter;
        return this;
    }
}