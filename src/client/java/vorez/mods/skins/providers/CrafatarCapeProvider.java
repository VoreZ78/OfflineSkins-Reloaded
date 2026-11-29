package vorez.mods.skins.providers;

import vorez.lib.SharedPool;
import vorez.mods.skins.api.interfaces.IPlayerProfile;
import vorez.mods.skins.api.interfaces.ISkin;
import vorez.mods.skins.api.interfaces.ISkinProvider;
import vorez.mods.skins.impl.Shared;
import vorez.mods.skins.impl.SkinData;
import vorez.mods.skins.impl.Utils.ImageUtils;

import java.nio.ByteBuffer;
import java.util.function.Function;

public class CrafatarCapeProvider implements ISkinProvider {
    private Function<ByteBuffer, ByteBuffer> _filter;

    @Override
    public ISkin get(IPlayerProfile profile) {
        SkinData cape = new SkinData();
        if (_filter != null)
            cape.setSkinFilter(_filter);
        SharedPool.execute(() -> {
            if (!Shared.isOfflinePlayer(profile.getPlayerUUID(), profile.getPlayerName())) {
                Shared.downloadImage(
                        String.format("https://crafatar.com/capes/%s", profile.getPlayerUUID()),
                        Runnable::run
                ).thenAccept(optional -> optional.ifPresent(data -> {
                    if (ImageUtils.validateData(data)) {
                        cape.put(data, "cape");
                    }
                }));
            }
        });
        return cape;
    }
    public CrafatarCapeProvider withFilter(Function<ByteBuffer, ByteBuffer> filter) {
        _filter = filter;
        return this;
    }
}
