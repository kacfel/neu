package com.neuskyblock.data.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class SkyBlockProfile {
    public final String profileId;
    public final String cuteName;
    public final String gameMode;
    public final boolean current;
    public final String sourceApi;

    public double skyblockLevel;
    public double skyblockLevelProgress;
    public double networth;
    public double unsoulboundNetworth;
    public double purse;
    public double bank;
    public int fairySouls;
    public int fairySoulsMax = 247;
    public double skillAverage;
    public double senitherWeight;
    public double lilyWeight;

    public boolean skillsApiEnabled = true;
    public boolean inventoryApiEnabled = true;
    public boolean collectionsApiEnabled = true;
    public boolean bankingApiEnabled = true;
    public boolean museumApiEnabled = true;

    public final Map<String, SkillData> skills = new LinkedHashMap<>();
    public final Map<String, SlayerData> slayers = new LinkedHashMap<>();
    public final Map<String, Double> stats = new LinkedHashMap<>();

    public final DungeonData dungeons = new DungeonData();
    public final MiningData mining = new MiningData();
    public final CrimsonData crimson = new CrimsonData();
    public final RiftData rift = new RiftData();
    public final GardenData garden = new GardenData();
    public final MuseumData museum = new MuseumData();
    public final BingoData bingo = new BingoData();
    public final BestiaryData bestiary = new BestiaryData();
    public final ExtraStatsData extra = new ExtraStatsData();

    public final List<PetData> pets = new ArrayList<>();
    public final Map<String, List<CollectionEntry>> collections = new LinkedHashMap<>();
    public final Map<String, List<PvItem>> inventories = new LinkedHashMap<>();

    public SkyBlockProfile(String profileId, String cuteName, String gameMode, boolean current, String sourceApi) {
        this.profileId = profileId != null ? profileId : "";
        this.cuteName = cuteName != null ? cuteName : "Unknown";
        this.gameMode = gameMode != null ? gameMode : "normal";
        this.current = current;
        this.sourceApi = sourceApi != null ? sourceApi : "unknown";
    }

    public List<PvItem> getInventory(String key) {
        return inventories.getOrDefault(key, Collections.emptyList());
    }

    public record SkillData(
            String key,
            String displayName,
            int level,
            int maxLevel,
            float progress,
            double totalXp,
            double xpInLevel,
            double xpForNext,
            boolean maxed
    ) {}

    public record SlayerData(
            String key,
            String displayName,
            int level,
            int maxLevel,
            double xp,
            double xpForNext,
            int[] tierKills
    ) {}

    public static final class DungeonData {
        public boolean unlocked;
        public int cataLevel;
        public float cataProgress;
        public double cataXp;
        public int secretsFound;
        public String selectedClass = "None";
        public final Map<String, SkillData> classes = new LinkedHashMap<>();
        public final Map<String, FloorData> normalFloors = new LinkedHashMap<>();
        public final Map<String, FloorData> masterFloors = new LinkedHashMap<>();
        public final Map<String, Integer> essence = new LinkedHashMap<>();
    }

    public record FloorData(
            String id,
            String name,
            int completions,
            int bestScore,
            String fastestS,
            String fastestSPlus
    ) {}

    public record PetData(
            String type,
            String displayName,
            String rarity,
            int rarityColorRgb,
            int level,
            int maxLevel,
            float progress,
            double xp,
            boolean active,
            String heldItem,
            int candyUsed,
            PvItem icon
    ) {}

    public record CollectionEntry(
            String id,
            String name,
            String category,
            int tier,
            int maxTier,
            long amount,
            long nextTierAmount,
            boolean maxed,
            PvItem icon
    ) {}

    public static final class MiningData {
        public int hotmTier;
        public double hotmXp;
        public float hotmProgress;
        public long mithrilPowder;
        public long mithrilPowderTotal;
        public long gemstonePowder;
        public long gemstonePowderTotal;
        public long glacitePowder;
        public long glacitePowderTotal;
        public int commissionsMilestone;
        public int commissionsTotal;
        public int nucleusRuns;
        public int tokensSpent;
        public int tokensTotal;
        public String selectedAbility = "None";
        public final Map<String, Integer> perks = new LinkedHashMap<>();
        public final Map<String, String> crystals = new LinkedHashMap<>();
    }

    public static final class CrimsonData {
        public String faction = "None";
        public int mageReputation;
        public int barbarianReputation;
        public int dojoPoints;
        public String dojoRank = "None";
        public final Map<String, Integer> kuudraTiers = new LinkedHashMap<>();
        public int trophyTotalCaught;
        public String trophyRank = "None";
        public final List<TrophyFishEntry> trophyFish = new ArrayList<>();
    }

    public record TrophyFishEntry(
            String id,
            String name,
            int bronze,
            int silver,
            int gold,
            int diamond,
            int total
    ) {}

    public static final class RiftData {
        public long motes;
        public long lifetimeMotes;
        public int timecharms;
        public int enigmaSouls;
        public int visits;
        public final List<String> unlockedCharms = new ArrayList<>();
    }

    public static final class GardenData {
        public int level;
        public double xp;
        public float progress;
        public int visitorsServed;
        public int uniqueVisitors;
        public int unlockedPlots;
        public long copper;
        public final Map<String, Integer> cropMilestones = new LinkedHashMap<>();
    }

    public static final class MuseumData {
        public boolean enabled;
        public double totalValue;
        public double appraisalValue;
        public int donatedWeapons;
        public int donatedArmor;
        public int donatedRarities;
        public int donatedSpecial;
        public final List<PvItem> showcasedItems = new ArrayList<>();
    }

    public static final class BingoData {
        public boolean isBingoProfile;
        public int completedGoals;
        public int points;
        public final List<BingoGoal> goals = new ArrayList<>();
    }

    public record BingoGoal(String id, String name, String lore, boolean completed) {}

    public static final class BestiaryData {
        public int level;
        public int maxLevel;
        public int familiesUnlocked;
        public int familiesMaxed;
        public final Map<String, Integer> topMobs = new LinkedHashMap<>();
    }

    public static final class ExtraStatsData {
        public long totalKills;
        public long totalDeaths;
        public int highestCritDamage;
        public int auctionsCreated;
        public int auctionsWon;
        public long goldEarnedAuctions;
        public long goldSpentAuctions;
        public int magicalPower;
        public String selectedPower = "None";
        public int jacobGold;
        public int jacobSilver;
        public int jacobBronze;
        public int uniqueMinions;
        public int minionSlots;
        public long soulflow;
    }
}
