package vorez.mods.skins.impl;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.util.concurrent.UncheckedExecutionException;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTextures;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.yggdrasil.ProfileResult;
import com.mojang.logging.LogUtils;
import org.slf4j.Logger;
import vorez.mods.skins.impl.Utils.MinecraftUtils;
import vorez.mods.skins.init.fabric.FabricOfflineSkinsReloaded;
import vorez.network.SmartInternetCheck;

import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

public final class MojangProfileTextures {

    private static final Logger LOG = LogUtils.getLogger();
    public record Textures(String skinUrl, String capeUrl) {}
    public static final Textures EMPTY = new Textures(null, null);
    private MojangProfileTextures() {
    }

    private static final LoadingCache<UUID, Textures> cache =
            CacheBuilder.newBuilder()
                    .maximumSize(4096)
                    .expireAfterAccess(5, TimeUnit.MINUTES)
                    .build(new CacheLoader<>() {
                        @Override
                        public Textures load(UUID uuid) throws IOException {
                            if (FabricOfflineSkinsReloaded.getRuntimeConfig().useDirectMojangTextureLookup)
                                return fetchDirect(uuid);
                            return fetch(uuid);
                        }
                    });

    private static final Cache<UUID, Boolean> FAILED_REQUESTS =
            CacheBuilder.newBuilder()
                    .maximumSize(4096)
                    .expireAfterWrite(30, TimeUnit.SECONDS)
                    .build();

    public static Textures get(UUID uuid) {
        if (uuid == null || SmartInternetCheck.shouldBlockRequests() || FAILED_REQUESTS.getIfPresent(uuid) != null)
            return EMPTY;

        try {
            return cache.get(uuid);
        } catch (ExecutionException | UncheckedExecutionException e) {
            LOG.warn("[OfflineSkins-Reloaded] Failed to fetch Mojang textures for {}: {}", uuid, String.valueOf(e.getCause()));
            FAILED_REQUESTS.put(uuid, true);
            return EMPTY;
        }
    }

    private static Textures fetch(UUID uuid) {
        MinecraftSessionService service = MinecraftUtils.getSessionService();
        ProfileResult result = service.fetchProfile(uuid, true);

        if (result == null)
            throw new IllegalStateException("Mojang returned no profile for " + uuid);

        MinecraftProfileTextures textures = service.getTextures(result.profile());

        if (textures == null)
            return EMPTY;

        return new Textures(urlOf(textures.skin()), urlOf(textures.cape()));
    }

    private static Textures fetchDirect(UUID uuid) throws IOException {
        String url = "https://sessionserver.mojang.com/session/minecraft/profile/" + uuid.toString().replace("-", "");

        HttpURLConnection conn = (HttpURLConnection) URI.create(url).toURL().openConnection(MinecraftUtils.getProxy());
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(10000);
        conn.setUseCaches(false);

        int code = conn.getResponseCode();
        if (code == 204 || code == 404)
            return EMPTY;
        if (code / 100 != 2)
            throw new IOException("HTTP " + code);

        JsonObject profile;
        try (InputStreamReader reader = new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8)) {
            profile = JsonParser.parseReader(reader).getAsJsonObject();
        }

        if (!profile.has("properties"))
            return EMPTY;

        for (JsonElement el : profile.getAsJsonArray("properties")) {
            JsonObject prop = el.getAsJsonObject();
            if (!"textures".equals(prop.get("name").getAsString()))
                continue;

            String json = new String(Base64.getDecoder().decode(prop.get("value").getAsString()), StandardCharsets.UTF_8);
            JsonObject textures = JsonParser.parseString(json).getAsJsonObject().getAsJsonObject("textures");
            if (textures == null)
                return EMPTY;

            return new Textures(urlOf(textures, "SKIN"), urlOf(textures, "CAPE"));
        }
        return EMPTY;
    }

    private static String urlOf(JsonObject textures, String key) {
        if (!textures.has(key))
            return null;
        JsonElement url = textures.getAsJsonObject(key).get("url");
        return url == null || url.isJsonNull() ? null : url.getAsString();
    }

    private static String urlOf(MinecraftProfileTexture texture) {
        return texture == null ? null : texture.getUrl();
    }

    public static void invalidateCache() {
        cache.invalidateAll();
        FAILED_REQUESTS.invalidateAll();
    }
}