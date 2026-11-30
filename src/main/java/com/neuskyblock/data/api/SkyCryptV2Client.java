package com.neuskyblock.data.api;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.neuskyblock.data.decode.ItemDecoder;
import com.neuskyblock.data.decode.LegacyTextParser;
import com.neuskyblock.data.decode.SkullFactory;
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

public final class SkyCryptV2Client {
    private static final String BASE_URL = "https://sky.shiiyu.moe/api/v2/profile/";

    private SkyCryptV2Client() {}

    public static ProfileBundle fetch(MojangUuidClient.PlayerIdentity identity) throws HttpUtil.ApiException {
        JsonObject root = HttpUtil.getJson(BASE_URL + HttpUtil.encodePath(identity.username()));
        if (root.has("error")) {
            throw new HttpUtil.ApiException(400, root.get("error").getAsString());
        }
        if (!root.has("profiles") || !root.get("profiles").isJsonObject()) {
            throw new HttpUtil.ApiException(404, "No SkyBlock profiles found for " + identity.username());
        }

        JsonObject profilesObj = root.getAsJsonObject("profiles");
        List<SkyBlockProfile> profiles = new ArrayList<>();
        for (Map.Entry<String, JsonElement> entry : profilesObj.entrySet()) {
            if (!entry.getValue().isJsonObject()) continue;
            profiles.add(parseProfile(entry.getKey(), entry.getValue().getAsJsonObject()));
        }

        profiles.sort(Comparator.comparing((SkyBlockProfile p) -> !p.current).thenComparing(p -> p.cuteName));
        return new ProfileBundle(
                identity.username(),
                identity.uuid(),
                identity.skinBase64(),
                profiles,
                System.currentTimeMillis(),
                "SkyCrypt v2"
        );
    }

    private static SkyBlockProfile parseProfile(String profileId, JsonObject root) {
        String cuteName = str(root, "cute_name", "Unknown");
        String gameMode = str(root, "game_mode", "normal");
        boolean current = bool(root, "current", false);
        SkyBlockProfile p = new SkyBlockProfile(profileId, cuteName, gameMode, current, "SkyCrypt v2");

        JsonObject data = obj(root, "data");
        if (data == null) return p;

        // API flags
        JsonObject api = obj(data, "api");
        if (api != null) {
            p.skillsApiEnabled = bool(api, "skills", true);
            p.inventoryApiEnabled = bool(api, "inventory", true);
            p.collectionsApiEnabled = bool(api, "collections", true);
            p.bankingApiEnabled = bool(api, "banking", true);
            p.museumApiEnabled = bool(api, "museum", true);
        }

        // SkyBlock level
        JsonObject sbLevel = obj(data, "skyblock_level");
        if (sbLevel != null) {
            p.skyblockLevel = dbl(sbLevel, "level", 0);
            p.skyblockLevelProgress = dbl(sbLevel, "progress", 0);
        }

        // Economy & Networth
        p.purse = dbl(data, "purse", 0);
        p.bank = dbl(data, "bank", 0);
        JsonObject networth = obj(data, "networth");
        if (networth != null) {
            p.networth = dbl(networth, "networth", 0);
            p.unsoulboundNetworth = dbl(networth, "unsoulboundNetworth", 0);
        }

        // Fairy souls
        JsonObject fairy = obj(data, "fairy_souls");
        if (fairy != null) {
            p.fairySouls = (int) dbl(fairy, "collected", 0);
            p.fairySoulsMax = Math.max(247, (int) dbl(fairy, "total", 247));
        }

        // Weight
        JsonObject weight = obj(data, "weight");
        if (weight != null) {
            JsonObject senither = obj(weight, "senither");
            if (senither != null) p.senitherWeight = dbl(senither, "overall", 0);
            JsonObject lily = obj(weight, "lily");
            if (lily != null) p.lilyWeight = dbl(lily, "total", 0);
        }

        // Skills
        JsonObject skillsWrap = obj(data, "skills");
        if (skillsWrap != null) {
            p.skillAverage = dbl(skillsWrap, "averageSkillLevel", 0);
            JsonObject skillsMap = obj(skillsWrap, "skills");
            if (skillsMap != null) {
                for (Map.Entry<String, JsonElement> e : skillsMap.entrySet()) {
                    if (!e.getValue().isJsonObject()) continue;
                    JsonObject s = e.getValue().getAsJsonObject();
                    String key = e.getKey().toLowerCase(Locale.ROOT);
                    int level = (int) dbl(s, "level", 0);
                    int max = (int) dbl(s, "maxLevel", 50);
                    double totalXp = dbl(s, "xp", 0);
                    double xpCurrent = dbl(s, "xpCurrent", 0);
                    double xpForNext = dbl(s, "xpForNext", 0);
                    float prog = (float) Math.clamp(dbl(s, "progress", 0), 0.0, 1.0);
                    boolean maxed = level >= max && max > 0;
                    p.skills.put(key, new SkyBlockProfile.SkillData(
                            key, capitalize(key), level, max, maxed ? 1.0f : prog, totalXp, xpCurrent, xpForNext, maxed
                    ));
                }
            }
        }

        // Slayers
        JsonObject slayerWrap = obj(data, "slayer");
        if (slayerWrap != null) {
            JsonObject slayers = obj(slayerWrap, "slayers");
            if (slayers != null) {
                for (Map.Entry<String, JsonElement> e : slayers.entrySet()) {
                    if (!e.getValue().isJsonObject()) continue;
                    JsonObject sl = e.getValue().getAsJsonObject();
                    JsonObject lvl = obj(sl, "level");
                    int level = lvl != null ? (int) dbl(lvl, "currentLevel", 0) : 0;
                    int max = lvl != null ? (int) dbl(lvl, "maxLevel", 9) : 9;
                    double xp = lvl != null ? dbl(lvl, "xp", 0) : 0;
                    double next = lvl != null ? dbl(lvl, "xpForNext", 0) : 0;
                    int[] kills = new int[5];
                    JsonObject killsObj = obj(sl, "kills");
                    if (killsObj != null) {
                        for (int t = 1; t <= 5; t++) {
                            kills[t - 1] = (int) dbl(killsObj, String.valueOf(t), 0);
                        }
                    }
                    p.slayers.put(e.getKey().toLowerCase(Locale.ROOT),
                            new SkyBlockProfile.SlayerData(e.getKey().toLowerCase(Locale.ROOT), capitalize(e.getKey()), level, max, xp, next, kills));
                }
            }
        }

        // Player stats
        JsonObject statsObj = obj(data, "stats");
        if (statsObj != null) {
            for (Map.Entry<String, JsonElement> e : statsObj.entrySet()) {
                if (e.getValue().isJsonPrimitive()) {
                    try {
                        p.stats.put(e.getKey(), e.getValue().getAsDouble());
                    } catch (Exception ignored) {}
                }
            }
        }

        // Dungeons
        parseDungeons(p, obj(data, "dungeons"));

        // Pets
        parsePets(p, obj(data, "pets"));

        // Inventories
        parseInventories(p, obj(data, "items"));

        // Collections
        parseCollections(p, obj(data, "collections"));

        // Mining / HotM
        parseMining(p, obj(data, "mining"));

        // Crimson Isle + Trophy Fish
        parseCrimson(p, obj(data, "crimson_isle"));

        // Rift
        parseRift(p, obj(data, "rift"));

        // Garden
        parseGarden(p, obj(data, "garden"));

        // Museum
        parseMuseum(p, obj(data, "museum"));

        // Bestiary
        parseBestiary(p, obj(data, "bestiary"));

        // Extra / Misc
        parseExtra(p, data);

        return p;
    }

    private static void parseDungeons(SkyBlockProfile p, JsonObject dungeons) {
        if (dungeons == null) return;
        JsonObject catacombs = obj(dungeons, "catacombs");
        if (catacombs != null) {
            p.dungeons.unlocked = bool(catacombs, "visited", true);
            JsonObject level = obj(catacombs, "level");
            if (level != null) {
                p.dungeons.cataLevel = (int) dbl(level, "level", 0);
                p.dungeons.cataProgress = (float) Math.clamp(dbl(level, "progress", 0), 0.0, 1.0);
                p.dungeons.cataXp = dbl(level, "xp", 0);
            }
            parseFloors(p.dungeons.normalFloors, obj(catacombs, "floors"), "F");
        }
        JsonObject master = obj(dungeons, "master_catacombs");
        if (master != null) {
            parseFloors(p.dungeons.masterFloors, obj(master, "floors"), "M");
        }
        p.dungeons.secretsFound = (int) dbl(dungeons, "secrets_found", 0);
        p.dungeons.selectedClass = capitalize(str(dungeons, "selected_class", "None"));

        JsonObject classes = obj(dungeons, "classes");
        if (classes != null) {
            for (Map.Entry<String, JsonElement> e : classes.entrySet()) {
                if (!e.getValue().isJsonObject()) continue;
                JsonObject c = e.getValue().getAsJsonObject();
                JsonObject lvl = obj(c, "level");
                if (lvl == null) continue;
                int l = (int) dbl(lvl, "level", 0);
                int max = (int) dbl(lvl, "maxLevel", 50);
                float prog = (float) Math.clamp(dbl(lvl, "progress", 0), 0.0, 1.0);
                p.dungeons.classes.put(e.getKey().toLowerCase(Locale.ROOT), new SkyBlockProfile.SkillData(
                        e.getKey(), capitalize(e.getKey()), l, max, l >= max ? 1.0f : prog,
                        dbl(lvl, "xp", 0), dbl(lvl, "xpCurrent", 0), dbl(lvl, "xpForNext", 0), l >= max
                ));
            }
        }
    }

    private static void parseFloors(Map<String, SkyBlockProfile.FloorData> target, JsonObject floors, String prefix) {
        if (floors == null) return;
        for (Map.Entry<String, JsonElement> e : floors.entrySet()) {
            if (!e.getValue().isJsonObject()) continue;
            JsonObject f = e.getValue().getAsJsonObject();
            JsonObject stats = obj(f, "stats");
            int comps = stats != null ? (int) dbl(stats, "tier_completions", 0) : 0;
            int bestScore = stats != null ? (int) dbl(stats, "best_score", 0) : 0;
            String fastestS = formatMs(stats != null ? dbl(stats, "fastest_time_s", 0) : 0);
            String fastestSPlus = formatMs(stats != null ? dbl(stats, "fastest_time_s_plus", 0) : 0);
            String id = prefix + e.getKey();
            target.put(id, new SkyBlockProfile.FloorData(id, str(f, "name", id), comps, bestScore, fastestS, fastestSPlus));
        }
    }

    private static void parsePets(SkyBlockProfile p, JsonObject petsObj) {
        if (petsObj == null || !petsObj.has("pets") || !petsObj.get("pets").isJsonArray()) return;
        for (JsonElement el : petsObj.getAsJsonArray("pets")) {
            if (!el.isJsonObject()) continue;
            JsonObject pet = el.getAsJsonObject();
            String type = str(pet, "type", "UNKNOWN");
            String displayName = str(pet, "display_name", capitalize(type));
            String tier = str(pet, "tier", "COMMON").toUpperCase(Locale.ROOT);
            JsonObject lvl = obj(pet, "level");
            int level = lvl != null ? (int) dbl(lvl, "level", 1) : 1;
            int maxLevel = lvl != null ? (int) dbl(lvl, "maxLevel", 100) : 100;
            float progress = lvl != null ? (float) Math.clamp(dbl(lvl, "progress", 0), 0.0, 1.0) : 0.0f;
            double xp = lvl != null ? dbl(lvl, "xp", 0) : 0;
            boolean active = bool(pet, "active", false);
            String heldItem = str(pet, "heldItem", "None");
            int candy = (int) dbl(pet, "candyUsed", 0);

            int color = StatsCalculator.rarityColor(tier);
            String texturePath = str(pet, "texture_path", "");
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
            if (pet.has("lore") && pet.get("lore").isJsonArray()) {
                tooltip.add(Component.empty());
                for (JsonElement line : pet.getAsJsonArray("lore")) {
                    if (line.isJsonPrimitive()) tooltip.add(LegacyTextParser.parse(line.getAsString()));
                }
            }

            ItemStack head = !texturePath.isBlank()
                    ? SkullFactory.fromTextureUrl(texturePath.substring(texturePath.lastIndexOf('/') + 1), nameComp, tooltip)
                    : new ItemStack(Items.BONE);
            PvItem icon = new PvItem(head, nameComp, tooltip, type, tier, color, 1, String.valueOf(level));
            p.pets.add(new SkyBlockProfile.PetData(type, displayName, tier, color, level, maxLevel, progress, xp, active, heldItem, candy, icon));
        }
    }

    private static void parseInventories(SkyBlockProfile p, JsonObject items) {
        if (items == null) return;
        String[] keys = {
                "inventory", "armor", "equipment", "enderchest", "storage",
                "wardrobe", "accessories", "potion_bag", "fishing_bag", "quiver", "personal_vault", "candy_bag"
        };
        for (String key : keys) {
            if (!items.has(key)) continue;
            JsonElement el = items.get(key);
            if (el.isJsonArray()) {
                p.inventories.put(key, ItemDecoder.decodeSkyCryptItemList(el));
            } else if (el.isJsonObject()) {
                JsonObject wrapper = el.getAsJsonObject();
                if (wrapper.has("armor")) {
                    p.inventories.put(key, ItemDecoder.decodeSkyCryptItemList(wrapper.get("armor")));
                } else if (wrapper.has("equipment")) {
                    p.inventories.put(key, ItemDecoder.decodeSkyCryptItemList(wrapper.get("equipment")));
                } else if (wrapper.has("accessories")) {
                    p.inventories.put(key, ItemDecoder.decodeSkyCryptItemList(wrapper.get("accessories")));
                } else if (wrapper.has("data") && wrapper.get("data").isJsonPrimitive()) {
                    p.inventories.put(key, ItemDecoder.decodeBase64NbtInventory(wrapper.get("data").getAsString()));
                }
            }
        }
    }

    private static void parseCollections(SkyBlockProfile p, JsonObject cols) {
        if (cols == null) return;
        for (Map.Entry<String, JsonElement> catEntry : cols.entrySet()) {
            if (!catEntry.getValue().isJsonObject()) continue;
            String category = capitalize(catEntry.getKey());
            JsonObject catObj = catEntry.getValue().getAsJsonObject();
            JsonElement colArr = catObj.get("collections");
            if (colArr == null || !colArr.isJsonArray()) continue;

            List<SkyBlockProfile.CollectionEntry> entries = new ArrayList<>();
            for (JsonElement el : colArr.getAsJsonArray()) {
                if (!el.isJsonObject()) continue;
                JsonObject c = el.getAsJsonObject();
                String id = str(c, "id", "");
                String name = str(c, "name", capitalize(id.replace('_', ' ')));
                int tier = (int) dbl(c, "tier", 0);
                int maxTier = (int) dbl(c, "maxTier", 1);
                long amount = (long) dbl(c, "totalAmount", dbl(c, "amount", 0));
                long nextAmt = (long) dbl(c, "nextTierAmount", 0);
                boolean maxed = tier >= maxTier && maxTier > 0;

                Component title = LegacyTextParser.parse((maxed ? "§6" : "§e") + name + " §7" + tier + "/" + maxTier);
                List<Component> lore = List.of(
                        title,
                        LegacyTextParser.parse("§7Amount: §f" + StatsCalculator.formatCommas(amount)),
                        LegacyTextParser.parse(maxed ? "§6MAXED COLLECTION!" : "§7Next Tier: §e" + StatsCalculator.formatCommas(nextAmt))
                );
                PvItem icon = new PvItem(new ItemStack(Items.PAINTING), title, lore, id, maxed ? "LEGENDARY" : "RARE",
                        maxed ? 0xFFAA00 : 0x55FF55, 1, String.valueOf(tier));
                entries.add(new SkyBlockProfile.CollectionEntry(id, name, category, tier, maxTier, amount, nextAmt, maxed, icon));
            }
            if (!entries.isEmpty()) {
                p.collections.put(category, entries);
            }
        }
    }

    private static void parseMining(SkyBlockProfile p, JsonObject mining) {
        if (mining == null) return;
        JsonObject core = obj(mining, "core");
        if (core != null) {
            JsonObject tier = obj(core, "tier");
            if (tier != null) {
                p.mining.hotmTier = (int) dbl(tier, "level", 0);
                p.mining.hotmXp = dbl(tier, "xp", 0);
                p.mining.hotmProgress = (float) Math.clamp(dbl(tier, "progress", 0), 0.0, 1.0);
            }
            JsonObject tokens = obj(core, "tokens");
            if (tokens != null) {
                p.mining.tokensSpent = (int) dbl(tokens, "spent", 0);
                p.mining.tokensTotal = (int) dbl(tokens, "total", 0);
            }
            p.mining.selectedAbility = capitalize(str(core, "selected_pickaxe_ability", "None").replace('_', ' '));
            JsonObject powder = obj(core, "powder");
            if (powder != null) {
                JsonObject mithril = obj(powder, "mithril");
                if (mithril != null) {
                    p.mining.mithrilPowder = (long) dbl(mithril, "available", 0);
                    p.mining.mithrilPowderTotal = (long) dbl(mithril, "total", 0);
                }
                JsonObject gem = obj(powder, "gemstone");
                if (gem != null) {
                    p.mining.gemstonePowder = (long) dbl(gem, "available", 0);
                    p.mining.gemstonePowderTotal = (long) dbl(gem, "total", 0);
                }
                JsonObject glacite = obj(powder, "glacite");
                if (glacite != null) {
                    p.mining.glacitePowder = (long) dbl(glacite, "available", 0);
                    p.mining.glacitePowderTotal = (long) dbl(glacite, "total", 0);
                }
            }
            JsonObject nodes = obj(core, "nodes");
            if (nodes != null) {
                for (Map.Entry<String, JsonElement> e : nodes.entrySet()) {
                    if (e.getValue().isJsonPrimitive()) {
                        p.mining.perks.put(capitalize(e.getKey().replace('_', ' ')), (int) dbl(nodes, e.getKey(), 0));
                    }
                }
            }
            JsonObject crystals = obj(core, "crystals");
            if (crystals != null) {
                for (Map.Entry<String, JsonElement> e : crystals.entrySet()) {
                    if (e.getValue().isJsonObject()) {
                        p.mining.crystals.put(capitalize(e.getKey().replace("_crystal", "")), str(e.getValue().getAsJsonObject(), "state", "NOT_FOUND"));
                    }
                }
            }
        }
        JsonObject comm = obj(mining, "commissions");
        if (comm != null) {
            p.mining.commissionsMilestone = (int) dbl(comm, "milestone", 0);
            p.mining.commissionsTotal = (int) dbl(comm, "completions", 0);
        }
        p.mining.nucleusRuns = (int) dbl(mining, "crystal_nucleus_runs", 0);
    }

    private static void parseCrimson(SkyBlockProfile p, JsonObject crimson) {
        if (crimson == null) return;
        JsonObject factions = obj(crimson, "factions");
        if (factions != null) {
            p.crimson.faction = capitalize(str(factions, "selected_faction", "None"));
            p.crimson.mageReputation = (int) dbl(factions, "mages_reputation", 0);
            p.crimson.barbarianReputation = (int) dbl(factions, "barbarians_reputation", 0);
        }
        JsonObject dojo = obj(crimson, "dojo");
        if (dojo != null) {
            p.crimson.dojoPoints = (int) dbl(dojo, "total_points", 0);
            p.crimson.dojoRank = str(dojo, "rank", "None");
        }
        JsonObject kuudra = obj(crimson, "kuudra");
        if (kuudra != null) {
            JsonObject tiers = obj(kuudra, "tiers");
            if (tiers != null) {
                for (Map.Entry<String, JsonElement> e : tiers.entrySet()) {
                    if (e.getValue().isJsonObject()) {
                        p.crimson.kuudraTiers.put(capitalize(e.getKey()), (int) dbl(e.getValue().getAsJsonObject(), "completions", 0));
                    }
                }
            }
        }
        JsonObject trophy = obj(crimson, "trophy_fish");
        if (trophy != null) {
            p.crimson.trophyTotalCaught = (int) dbl(trophy, "total_caught", 0);
            p.crimson.trophyRank = str(trophy, "stage", "None");
            JsonObject fish = obj(trophy, "fish");
            if (fish != null) {
                for (Map.Entry<String, JsonElement> e : fish.entrySet()) {
                    if (!e.getValue().isJsonObject()) continue;
                    JsonObject f = e.getValue().getAsJsonObject();
                    p.crimson.trophyFish.add(new SkyBlockProfile.TrophyFishEntry(
                            e.getKey(),
                            str(f, "display_name", capitalize(e.getKey().replace('_', ' '))),
                            (int) dbl(f, "bronze", 0),
                            (int) dbl(f, "silver", 0),
                            (int) dbl(f, "gold", 0),
                            (int) dbl(f, "diamond", 0),
                            (int) dbl(f, "total", 0)
                    ));
                }
            }
        }
    }

    private static void parseRift(SkyBlockProfile p, JsonObject rift) {
        if (rift == null) return;
        p.rift.visits = (int) dbl(rift, "visits", 0);
        JsonObject motes = obj(rift, "motes");
        if (motes != null) {
            p.rift.motes = (long) dbl(motes, "purse", 0);
            p.rift.lifetimeMotes = (long) dbl(motes, "lifetime", 0);
        }
        JsonObject enigma = obj(rift, "enigma");
        if (enigma != null) {
            p.rift.enigmaSouls = (int) dbl(enigma, "souls", 0);
        }
        JsonObject timecharms = obj(rift, "timecharms");
        if (timecharms != null) {
            p.rift.timecharms = (int) dbl(timecharms, "count", 0);
        }
    }

    private static void parseGarden(SkyBlockProfile p, JsonObject garden) {
        if (garden == null) return;
        JsonObject lvl = obj(garden, "level");
        if (lvl != null) {
            p.garden.level = (int) dbl(lvl, "level", 0);
            p.garden.xp = dbl(lvl, "xp", 0);
            p.garden.progress = (float) Math.clamp(dbl(lvl, "progress", 0), 0.0, 1.0);
        }
        JsonObject visitors = obj(garden, "visitors");
        if (visitors != null) {
            p.garden.visitorsServed = (int) dbl(visitors, "completed", 0);
            p.garden.uniqueVisitors = (int) dbl(visitors, "unique_visitors", 0);
        }
        p.garden.copper = (long) dbl(garden, "copper", 0);
        p.garden.unlockedPlots = (int) dbl(garden, "unlocked_plots_count", 0);
        JsonObject crops = obj(garden, "crop_milestones");
        if (crops != null) {
            for (Map.Entry<String, JsonElement> e : crops.entrySet()) {
                if (e.getValue().isJsonObject()) {
                    JsonObject levelObj = obj(e.getValue().getAsJsonObject(), "level");
                    p.garden.cropMilestones.put(capitalize(e.getKey().replace('_', ' ')),
                            levelObj != null ? (int) dbl(levelObj, "level", 0) : 0);
                }
            }
        }
    }

    private static void parseMuseum(SkyBlockProfile p, JsonObject museum) {
        if (museum == null) return;
        p.museum.enabled = bool(museum, "api", p.museumApiEnabled);
        p.museum.totalValue = dbl(museum, "value", 0);
        p.museum.appraisalValue = dbl(museum, "appraisal", 0);
        JsonObject categories = obj(museum, "categories");
        if (categories != null) {
            p.museum.donatedWeapons = countDonated(obj(categories, "weapons"));
            p.museum.donatedArmor = countDonated(obj(categories, "armor"));
            p.museum.donatedRarities = countDonated(obj(categories, "rarities"));
            p.museum.donatedSpecial = countDonated(obj(categories, "special"));
        }
    }

    private static int countDonated(JsonObject cat) {
        if (cat == null) return 0;
        return (int) dbl(cat, "donated", 0);
    }

    private static void parseBestiary(SkyBlockProfile p, JsonObject bestiary) {
        if (bestiary == null) return;
        p.bestiary.level = (int) dbl(bestiary, "level", 0);
        p.bestiary.maxLevel = (int) dbl(bestiary, "maxLevel", 0);
        p.bestiary.familiesUnlocked = (int) dbl(bestiary, "familiesUnlocked", 0);
        p.bestiary.familiesMaxed = (int) dbl(bestiary, "familiesCompleted", 0);
    }

    private static void parseExtra(SkyBlockProfile p, JsonObject data) {
        JsonObject accessories = obj(data, "accessories");
        if (accessories != null) {
            p.extra.magicalPower = (int) dbl(accessories, "magical_power", 0);
            p.extra.selectedPower = capitalize(str(accessories, "selected_power", "None").replace('_', ' '));
        }
        JsonObject minions = obj(data, "minions");
        if (minions != null) {
            p.extra.uniqueMinions = (int) dbl(minions, "unlocked_tiers", 0);
            p.extra.minionSlots = (int) dbl(minions, "minion_slots", 0);
        }
        JsonObject misc = obj(data, "misc");
        if (misc != null) {
            JsonObject kills = obj(misc, "kills");
            if (kills != null) p.extra.totalKills = (long) dbl(kills, "total", 0);
            JsonObject deaths = obj(misc, "deaths");
            if (deaths != null) p.extra.totalDeaths = (long) dbl(deaths, "total", 0);
            JsonObject auctions = obj(misc, "auctions");
            if (auctions != null) {
                p.extra.auctionsCreated = (int) dbl(auctions, "created", 0);
                p.extra.auctionsWon = (int) dbl(auctions, "won", 0);
                p.extra.goldEarnedAuctions = (long) dbl(auctions, "gold_earned", 0);
                p.extra.goldSpentAuctions = (long) dbl(auctions, "gold_spent", 0);
            }
            p.extra.soulflow = (long) dbl(misc, "soulflow", 0);
        }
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
        String[] parts = s.trim().split("\s+");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (part.isEmpty()) continue;
            if (!sb.isEmpty()) sb.append(' ');
            sb.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1).toLowerCase(Locale.ROOT));
        }
        return sb.toString();
    }

    private static String formatMs(double ms) {
        if (ms <= 0) return "--:--";
        long totalSec = (long) (ms / 1000.0);
        return String.format(Locale.ROOT, "%d:%02d", totalSec / 60, totalSec % 60);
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
