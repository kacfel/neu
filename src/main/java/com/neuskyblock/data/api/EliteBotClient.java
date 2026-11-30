package com.neuskyblock.data.api;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.neuskyblock.data.model.ProfileBundle;
import com.neuskyblock.data.model.SkyBlockProfile;
import com.neuskyblock.data.model.StatsCalculator;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class EliteBotClient {
    private static final String BASE_URL = "https://api.elitebot.dev/account/";

    private EliteBotClient() {}

    public static ProfileBundle fetch(MojangUuidClient.PlayerIdentity identity) throws HttpUtil.ApiException {
        JsonObject root = HttpUtil.getJson(BASE_URL + HttpUtil.encodePath(identity.uuid()));
        if (!root.has("profiles") || !root.get("profiles").isJsonArray()) {
            throw new HttpUtil.ApiException(404, "EliteBot API returned no profiles for " + identity.username());
        }

        List<SkyBlockProfile> profiles = new ArrayList<>();
        for (JsonElement el : root.getAsJsonArray("profiles")) {
            if (!el.isJsonObject()) continue;
            JsonObject prof = el.getAsJsonObject();
            String id = prof.has("profileId") ? prof.get("profileId").getAsString() : "";
            String name = prof.has("profileName") ? prof.get("profileName").getAsString() : "Profile";
            String mode = prof.has("gameMode") && prof.get("gameMode").isJsonPrimitive()
                    ? prof.get("gameMode").getAsString() : "normal";
            boolean selected = prof.has("selected") && prof.get("selected").getAsBoolean();

            SkyBlockProfile p = new SkyBlockProfile(id, name, mode, selected, "EliteBot Fallback");
            if (prof.has("members") && prof.get("members").isJsonArray()) {
                for (JsonElement mEl : prof.getAsJsonArray("members")) {
                    if (!mEl.isJsonObject()) continue;
                    JsonObject m = mEl.getAsJsonObject();
                    String mUuid = m.has("uuid") ? m.get("uuid").getAsString().replace("-", "") : "";
                    if (!mUuid.equalsIgnoreCase(identity.uuid().replace("-", ""))) continue;

                    if (m.has("skyblockXp") && m.get("skyblockXp").isJsonPrimitive()) {
                        double sbXp = m.get("skyblockXp").getAsDouble();
                        p.skyblockLevel = Math.floor(sbXp / 100.0);
                        p.skyblockLevelProgress = (sbXp % 100.0) / 100.0;
                    }
                    if (m.has("purse") && m.get("purse").isJsonPrimitive()) {
                        p.purse = m.get("purse").getAsDouble();
                    }
                    if (m.has("skills") && m.get("skills").isJsonObject()) {
                        JsonObject skills = m.getAsJsonObject("skills");
                        for (Map.Entry<String, JsonElement> sEntry : skills.entrySet()) {
                            if (!sEntry.getValue().isJsonPrimitive()) continue;
                            String key = sEntry.getKey().toLowerCase(Locale.ROOT);
                            double xp = sEntry.getValue().getAsDouble();
                            int cap = ("farming".equals(key) || "mining".equals(key) || "combat".equals(key) || "enchanting".equals(key) || "taming".equals(key)) ? 60 : 50;
                            p.skills.put(key, StatsCalculator.computeSkill(key,
                                    Character.toUpperCase(key.charAt(0)) + key.substring(1), xp, cap));
                        }
                    }
                }
            }
            profiles.add(p);
        }

        if (profiles.isEmpty()) {
            throw new HttpUtil.ApiException(404, "No SkyBlock profiles found.");
        }
        return new ProfileBundle(identity.username(), identity.uuid(), identity.skinBase64(), profiles, System.currentTimeMillis(), "EliteBot Fallback");
    }
}
