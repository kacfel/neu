package com.neuskyblock.data.api;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.neuskyblock.data.decode.ItemDecoder;
import com.neuskyblock.data.decode.LegacyTextParser;
import com.neuskyblock.data.model.ProfileBundle;
import com.neuskyblock.data.model.PvItem;
import com.neuskyblock.data.model.SkyBlockProfile;
import com.neuskyblock.data.model.StatsCalculator;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class HypixelV2Client {
    private static final String BASE_URL = "https://api.hypixel.net/v2/skyblock/profiles?uuid=";

    private HypixelV2Client() {}

    public static ProfileBundle fetch(MojangUuidClient.PlayerIdentity identity) throws HttpUtil.ApiException {
        String apiKey = PvConfig.getApiKey();
        if (apiKey.isEmpty()) {
            throw new HttpUtil.ApiException(401, "Missing Hypixel API key. Run /pvkey <key>");
        }

        String rawUuid = identity.uuid().replace("-", "").toLowerCase(Locale.ROOT);
        JsonObject root = HttpUtil.getJson(BASE_URL + HttpUtil.encodePath(rawUuid), apiKey);

        if (!bool(root, "success", false)) {
            throw new HttpUtil.ApiException(400, str(root, "cause", "Hypixel API error."));
        }
        if (!root.has("profiles") || !root.get("profiles").isJsonArray()) {
            throw new HttpUtil.ApiException(404, "No SkyBlock profiles found for " + identity.username());
        }

        List<SkyBlockProfile> profiles = new ArrayList<>();
        for (JsonElement el : root.getAsJsonArray("profiles")) {
            if (!el.isJsonObject()) continue;
            JsonObject prof = el.getAsJsonObject();
            JsonObject members = obj(prof, "members");
            if (members == null) continue;

            JsonObject member = findMember(members, rawUuid);
            if (member == null) continue;

            profiles.add(parseProfile(prof, member));
        }

        if (profiles.isEmpty()) {
            throw new HttpUtil.ApiException(404, "No SkyBlock profiles found for " + identity.username());
        }

        profiles.sort(Comparator.comparing((SkyBlockProfile p) -> !p.current).thenComparing(p -> p.cuteName));
        return new ProfileBundle(
                identity.username(),
                identity.uuid(),
                identity.skinBase64(),
                profiles,
                System.currentTimeMillis(),
                "Hypixel API v2"
        );
    }

    private static SkyBlockProfile parseProfile(JsonObject prof, JsonObject m) {
        String profileId = str(prof, "profile_id", "");
        String cuteName = str(prof, "cute_name", "Unknown");
        String gameMode = str(prof, "game_mode", "normal");
        boolean selected = bool(prof, "selected", false);
        SkyBlockProfile p = new SkyBlockProfile(profileId, cuteName, gameMode, selected, "Hypixel API v2");

        // SkyBlock Level
        JsonObject leveling = obj(m, "leveling");
        if (leveling != null) {
            double sbXp = dbl(leveling, "experience", 0);
            p.skyblockLevel = Math.floor(sbXp / 100.0);
            p.skyblockLevelProgress = (sbXp % 100.0) / 100.0;
        }

        // Economy
        JsonObject currencies = obj(m, "currencies");
        if (currencies != null) {
            p.purse = dbl(currencies, "coin_purse", 0);
        }
        JsonObject banking = obj(prof, "banking");
        if (banking != null) {
            p.bank = dbl(banking, "balance", 0);
            p.bankingApiEnabled = true;
        } else {
            p.bankingApiEnabled = false;
        }

        // Fairy Souls
        JsonObject fairy = obj(m, "fairy_soul");
        if (fairy != null) {
            p.fairySouls = (int) dbl(fairy, "total_collected", 0);
            p.fairySoulsMax = 247;
        }

        // Skills
        JsonObject playerData = obj(m, "player_data");
        JsonObject expObj = playerData != null ? obj(playerData, "experience") : null;
        if (expObj != null) {
            double sumLevels = 0;
            int count = 0;
            for (Map.Entry<String, JsonElement> e : expObj.entrySet()) {
                if (!e.getValue().isJsonPrimitive() || !e.getKey().startsWith("SKILL_")) continue;
                String key = e.getKey().substring("SKILL_".length()).toLowerCase(Locale.ROOT);
                double xp = e.getValue().getAsDouble();
                int cap = switch (key) {
                    case "farming", "mining", "combat", "enchanting", "taming" -> 60;
                    case "runecrafting", "social" -> 25;
                    default -> 50;
                };
                SkyBlockProfile.SkillData skill = StatsCalculator.computeSkill(key, capitalize(key), xp, cap);
                p.skills.put(key, skill);
                if (!"runecrafting".equals(key) && !"social".equals(key) && !"carpentry".equals(key)) {
                    sumLevels += skill.level();
                    count++;
                }
            }
            p.skillAverage = count > 0 ? sumLevels / count : 0;
        } else {
            p.skillsApiEnabled = false;
        }

        // Inventories (Base64 GZIP NBT)
        parseInventories(p, obj(m, "inventory"));

        // Pets
        parsePets(p, obj(m, "pets_data"));

        // Dungeons
        parseDungeons(p, obj(m, "dungeons"));

        // Mining / HotM
        parseMining(p, obj(m, "mining_core"));

        // Rift
        parseRift(p, obj(m, "rift"));

        // Extra
        JsonObject playerStats = obj(m, "player_stats");
        if (playerStats != null) {
            JsonObject kills = obj(playerStats, "kills");
            if (kills != null) p.extra.totalKills = (long) dbl(kills, "total", 0);
            JsonObject deaths = obj(playerStats, "deaths");
            if (deaths != null) p.extra.totalDeaths = (long) dbl(deaths, "total", 0);
        }
        JsonObject itemData = obj(m, "item_data");
        if (itemData != null) {
            p.extra.soulflow = (long) dbl(itemData, "soulflow", 0);
        }

        return p;
    }

    private static void parseInventories(SkyBlockProfile p, JsonObject inv) {
        if (inv == null) {
            p.inventoryApiEnabled = false;
            return;
        }
        p.inventoryApiEnabled = inv.has("inv_contents");
        decodeNbtField(p, "inventory", obj(inv, "inv_contents"));
        decodeNbtField(p, "armor", obj(inv, "inv_armor"));
        decodeNbtField(p, "equipment", obj(inv, "equipment_contents"));
        decodeNbtField(p, "enderchest", obj(inv, "ender_chest_contents"));
        decodeNbtField(p, "wardrobe", obj(inv, "wardrobe_contents"));
        decodeNbtField(p, "personal_vault", obj(inv, "personal_vault_contents"));

        JsonObject bags = obj(inv, "bag_contents");
        if (bags != null) {
            decodeNbtField(p, "accessories", obj(bags, "talisman_bag"));
            decodeNbtField(p, "potion_bag", obj(bags, "potion_bag"));
            decodeNbtField(p, "fishing_bag", obj(bags, "fishing_bag"));
            decodeNbtField(p, "quiver", obj(bags, "quiver"));
        }

        JsonObject backpacks = obj(inv, "backpack_contents");
        if (backpacks != null) {
            List<PvItem> allStorage = new ArrayList<>();
            for (Map.Entry<String, JsonElement> e : backpacks.entrySet()) {
                if (!e.getValue().isJsonObject()) continue;
                String b64 = str(e.getValue().getAsJsonObject(), "data", "");
                if (!b64.isEmpty()) {
                    allStorage.addAll(ItemDecoder.decodeBase64NbtInventory(b64));
                }
            }
            if (!allStorage.isEmpty()) {
                p.inventories.put("storage", allStorage);
            }
        }
    }

    private static void decodeNbtField(SkyBlockProfile p, String targetKey, JsonObject wrapper) {
        if (wrapper == null) return;
        String b64 = str(wrapper, "data", "");
        if (!b64.isEmpty()) {
            p.inventories.put(targetKey, ItemDecoder.decodeBase64NbtInventory(b64));
        }
    }

    private static void parsePets(SkyBlockProfile p, JsonObject petsData) {
        if (petsData == null || !petsData.has("pets") || !petsData.get("pets").isJsonArray()) return;
        for (JsonElement el : petsData.getAsJsonArray("pets")) {
            if (!el.isJsonObject()) continue;
            JsonObject pet = el.getAsJsonObject();
            String type = str(pet, "type", "UNKNOWN");
            String displayName = capitalize(type.replace('_', ' '));
            String tier = str(pet, "tier", "COMMON").toUpperCase(Locale.ROOT);
            double xp = dbl(pet, "exp", 0);
            boolean active = bool(pet, "active", false);
            String heldItem = str(pet, "heldItem", "None");
            int candy = (int) dbl(pet, "candyUsed", 0);
            int maxLevel = "GOLDEN_DRAGON".equals(type) ? 200 : 100;
            int level = Math.min(maxLevel, Math.max(1, (int) Math.floor(Math.pow(xp / 100.0, 0.35))));

            int color = StatsCalculator.rarityColor(tier);
            Component nameComp = LegacyTextParser.parse("§7[Lvl " + level + "] " + rarityCode(tier) + displayName);
            List<Component> tooltip = new ArrayList<>();
            tooltip.add(nameComp);
            tooltip.add(LegacyTextParser.parse("§7Rarity: " + rarityCode(tier) + tier));
            tooltip.add(LegacyTextParser.parse("§7XP: §5" + StatsCalculator.formatCommas(xp)));
            if (!"None".equals(heldItem) && !heldItem.isBlank()) {
                tooltip.add(LegacyTextParser.parse("§7Held Item: §e" + capitalize(heldItem.replace('_', ' '))));
            }
            if (candy > 0) {
                tooltip.add(LegacyTextParser.parse("§7Pet Candy Used: §a" + candy + "/10"));
            }

            PvItem icon = new PvItem(new ItemStack(Items.BONE), nameComp, tooltip, type, tier, color, 1, String.valueOf(level));
            p.pets.add(new SkyBlockProfile.PetData(type, displayName, tier, color, level, maxLevel, 0f, xp, active, heldItem, candy, icon));
        }
    }

    private static void parseDungeons(SkyBlockProfile p, JsonObject dungeons) {
        if (dungeons == null) return;
        p.dungeons.secretsFound = (int) dbl(dungeons, "secrets", 0);
        p.dungeons.selectedClass = capitalize(str(dungeons, "selected_dungeon_class", "None"));

        JsonObject types = obj(dungeons, "dungeon_types");
        JsonObject catacombs = types != null ? obj(types, "catacombs") : null;
        if (catacombs != null) {
            p.dungeons.unlocked = true;
            p.dungeons.cataXp = dbl(catacombs, "experience", 0);
        }
    }

    private static void parseMining(SkyBlockProfile p, JsonObject mining) {
        if (mining == null) return;
        p.mining.hotmXp = dbl(mining, "experience", 0);
        p.mining.mithrilPowder = (long) dbl(mining, "powder_mithril", 0);
        p.mining.mithrilPowderTotal = p.mining.mithrilPowder + (long) dbl(mining, "powder_spent_mithril", 0);
        p.mining.gemstonePowder = (long) dbl(mining, "powder_gemstone", 0);
        p.mining.gemstonePowderTotal = p.mining.gemstonePowder + (long) dbl(mining, "powder_spent_gemstone", 0);
        p.mining.glacitePowder = (long) dbl(mining, "powder_glacite", 0);
        p.mining.glacitePowderTotal = p.mining.glacitePowder + (long) dbl(mining, "powder_spent_glacite", 0);
    }

    private static void parseRift(SkyBlockProfile p, JsonObject rift) {
        if (rift == null) return;
        JsonObject lifetime = obj(rift, "lifetime_purchased_motes");
        if (lifetime != null) {
            p.rift.lifetimeMotes = (long) dbl(lifetime, "total", 0);
        }
    }

    private static JsonObject findMember(JsonObject members, String rawUuid) {
        if (members.has(rawUuid) && members.get(rawUuid).isJsonObject()) {
            return members.getAsJsonObject(rawUuid);
        }
        for (Map.Entry<String, JsonElement> e : members.entrySet()) {
            if (e.getKey().replace("-", "").equalsIgnoreCase(rawUuid) && e.getValue().isJsonObject()) {
                return e.getValue().getAsJsonObject();
            }
        }
        return null;
    }

    private static JsonObject obj(JsonObject parent, String key) {
        return parent != null && parent.has(key) && parent.get(key).isJsonObject()
                ? parent.getAsJsonObject(key) : null;
    }

    private static String str(JsonObject parent, String key, String def) {
        return parent != null && parent.has(key) && parent.get(key).isJsonPrimitive()
                ? parent.get(key).getAsString() : def;
    }

    private static boolean bool(JsonObject parent, String key, boolean def) {
        if (parent != null && parent.has(key) && parent.get(key).isJsonPrimitive()) {
            try { return parent.get(key).getAsBoolean(); } catch (Exception ignored) {}
        }
        return def;
    }

    private static double dbl(JsonObject parent, String key, double def) {
        if (parent != null && parent.has(key) && parent.get(key).isJsonPrimitive()) {
            try { return parent.get(key).getAsDouble(); } catch (Exception ignored) {}
        }
        return def;
    }

    private static String capitalize(String s) {
        if (s == null || s.isBlank()) return "";
        String[] parts = s.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (part.isEmpty()) continue;
            if (!sb.isEmpty()) sb.append(' ');
            sb.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1).toLowerCase(Locale.ROOT));
        }
        return sb.toString();
    }

    private static String rarityCode(String tier) {
        return switch (tier.toUpperCase(Locale.ROOT)) {
            case "UNCOMMON" -> "§a";
            case "RARE" -> "§9";
            case "EPIC" -> "§5";
            case "LEGENDARY" -> "§6";
            case "MYTHIC" -> "§d";
            case "DIVINE" -> "§b";
            default -> "§f";
        };
    }
}
