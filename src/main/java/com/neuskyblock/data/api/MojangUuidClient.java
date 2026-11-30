package com.neuskyblock.data.api;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class MojangUuidClient {
    public record PlayerIdentity(String username, String uuid, String skinBase64) {}

    private static final Map<String, PlayerIdentity> CACHE = new ConcurrentHashMap<>();

    private MojangUuidClient() {}

    public static PlayerIdentity resolve(String rawName) throws HttpUtil.ApiException {
        String key = rawName.trim().toLowerCase(Locale.ROOT);
        PlayerIdentity cached = CACHE.get(key);
        if (cached != null) {
            return cached;
        }

        // Primary: PlayerDB (returns username, raw_id and skin texture in one request without strict Mojang rate limits)
        try {
            JsonObject root = HttpUtil.getJson("https://playerdb.co/api/player/minecraft/" + HttpUtil.encodePath(rawName.trim()));
            if (root.has("success") && root.get("success").getAsBoolean() && root.has("data")) {
                JsonObject player = root.getAsJsonObject("data").getAsJsonObject("player");
                String name = player.get("username").getAsString();
                String uuid = player.get("raw_id").getAsString();
                String skin = extractSkinFromPlayerDb(player);
                PlayerIdentity identity = new PlayerIdentity(name, uuid, skin);
                CACHE.put(key, identity);
                CACHE.put(name.toLowerCase(Locale.ROOT), identity);
                return identity;
            }
        } catch (Exception ignored) {
            // Fall through to official Mojang API
        }

        JsonObject mojang = HttpUtil.getJson("https://api.mojang.com/users/profiles/minecraft/" + HttpUtil.encodePath(rawName.trim()));
        String name = mojang.has("name") ? mojang.get("name").getAsString() : rawName.trim();
        String uuid = mojang.has("id") ? mojang.get("id").getAsString() : "";
        String skin = fetchSkinFromSessionServer(uuid);
        PlayerIdentity identity = new PlayerIdentity(name, uuid, skin);
        CACHE.put(key, identity);
        CACHE.put(name.toLowerCase(Locale.ROOT), identity);
        return identity;
    }

    private static String extractSkinFromPlayerDb(JsonObject player) {
        if (!player.has("properties") || !player.get("properties").isJsonArray()) {
            return "";
        }
        JsonArray props = player.getAsJsonArray("properties");
        for (JsonElement el : props) {
            if (!el.isJsonObject()) continue;
            JsonObject obj = el.getAsJsonObject();
            if ("textures".equals(obj.has("name") ? obj.get("name").getAsString() : "")) {
                return obj.has("value") ? obj.get("value").getAsString() : "";
            }
        }
        return "";
    }

    private static String fetchSkinFromSessionServer(String uuid) {
        if (uuid == null || uuid.isBlank()) return "";
        try {
            JsonObject session = HttpUtil.getJson("https://sessionserver.mojang.com/session/minecraft/profile/" + uuid);
            return extractSkinFromPlayerDb(session);
        } catch (Exception ignored) {
            return "";
        }
    }
}
