package com.neuskyblock.data.model;

import java.util.Locale;

public final class StatsCalculator {
    private static final double[] SKILL_XP_TABLE = {
            0, 50, 175, 375, 675, 1175, 1925, 2925, 4425, 6425,
            9925, 14925, 22425, 32425, 47425, 67425, 97425, 147425, 222425, 322425,
            522425, 822425, 1222425, 1722425, 2322425, 3022425, 3822425, 4722425, 5722425, 6822425,
            8022425, 9322425, 10722425, 12222425, 13822425, 15522425, 17322425, 19222425, 21222425, 23322425,
            25522425, 27822425, 30222425, 32722425, 35322425, 38072425, 40972425, 44072425, 47472425, 51172425,
            55172425, 59472425, 64072425, 68972425, 74172425, 79672425, 85472425, 91572425, 97972425, 104672425,
            111672425
    };

    private static final double[] CATA_XP_TABLE = {
            0, 50, 125, 235, 395, 625, 955, 1425, 2095, 3045,
            4385, 6275, 8940, 12700, 17960, 25340, 35640, 50040, 70040, 97640,
            135640, 188140, 259640, 356640, 488640, 668640, 911640, 1239640, 1684640, 2284640,
            3084640, 4149640, 5559640, 7459640, 9959640, 13259640, 17559640, 23159640, 30359640, 39559640,
            51559640, 66559640, 85559640, 109559640, 139559640, 177559640, 225559640, 285559640, 360559640, 453559640,
            569809640
    };

    private static final double[] SLAYER_XP_DEFAULT = {
            0, 5, 15, 200, 1000, 5000, 20000, 100000, 400000, 1000000
    };

    private StatsCalculator() {}

    public static SkyBlockProfile.SkillData computeSkill(String key, String displayName, double totalXp, int cap) {
        int effectiveCap = Math.min(cap, SKILL_XP_TABLE.length - 1);
        return fromCumulativeTable(key, displayName, totalXp, SKILL_XP_TABLE, effectiveCap);
    }

    public static SkyBlockProfile.SkillData computeCata(String key, String displayName, double totalXp) {
        return fromCumulativeTable(key, displayName, totalXp, CATA_XP_TABLE, 50);
    }

    public static SkyBlockProfile.SlayerData computeSlayer(String key, String displayName, double totalXp, int[] kills) {
        int level = 0;
        for (int i = 1; i < SLAYER_XP_DEFAULT.length; i++) {
            if (totalXp >= SLAYER_XP_DEFAULT[i]) {
                level = i;
            } else {
                break;
            }
        }
        double next = level + 1 < SLAYER_XP_DEFAULT.length ? SLAYER_XP_DEFAULT[level + 1] : SLAYER_XP_DEFAULT[SLAYER_XP_DEFAULT.length - 1];
        return new SkyBlockProfile.SlayerData(key, displayName, level, 9, totalXp, next, kills != null ? kills : new int[5]);
    }

    private static SkyBlockProfile.SkillData fromCumulativeTable(String key, String displayName, double xp, double[] table, int cap) {
        double safeXp = Math.max(0.0, xp);
        int level = 0;
        for (int i = 1; i <= cap; i++) {
            if (safeXp >= table[i]) {
                level = i;
            } else {
                break;
            }
        }
        boolean maxed = level >= cap;
        double xpInLevel = maxed ? (safeXp - table[cap]) : (safeXp - table[level]);
        double xpForNext = maxed ? 0.0 : (table[level + 1] - table[level]);
        float progress = maxed ? 1.0f : (xpForNext > 0 ? (float) Math.clamp(xpInLevel / xpForNext, 0.0, 1.0) : 0.0f);
        return new SkyBlockProfile.SkillData(key, displayName, level, cap, progress, safeXp, xpInLevel, xpForNext, maxed);
    }

    public static String formatShort(double value) {
        double abs = Math.abs(value);
        String sign = value < 0 ? "-" : "";
        if (abs >= 1_000_000_000_000.0) return String.format(Locale.ROOT, "%s%.2fT", sign, abs / 1_000_000_000_000.0);
        if (abs >= 1_000_000_000.0) return String.format(Locale.ROOT, "%s%.2fB", sign, abs / 1_000_000_000.0);
        if (abs >= 1_000_000.0) return String.format(Locale.ROOT, "%s%.2fM", sign, abs / 1_000_000.0);
        if (abs >= 1_000.0) return String.format(Locale.ROOT, "%s%.1fK", sign, abs / 1_000.0);
        return String.format(Locale.ROOT, "%s%,.0f", sign, abs);
    }

    public static String formatCommas(double value) {
        return String.format(Locale.ROOT, "%,.0f", value);
    }

    public static int rarityColor(String rarity) {
        if (rarity == null) return 0xFFFFFF;
        return switch (rarity.toUpperCase(Locale.ROOT)) {
            case "UNCOMMON" -> 0x55FF55;
            case "RARE" -> 0x5555FF;
            case "EPIC" -> 0xAA00AA;
            case "LEGENDARY" -> 0xFFAA00;
            case "MYTHIC" -> 0xFF55FF;
            case "DIVINE" -> 0x55FFFF;
            case "SPECIAL", "VERY_SPECIAL", "VERY SPECIAL" -> 0xFF5555;
            case "SUPREME" -> 0x55FFFF;
            default -> 0xFFFFFF;
        };
    }

    public static String skyblockLevelColorCode(double level) {
        if (level >= 480) return "§4";
        if (level >= 440) return "§c";
        if (level >= 400) return "§6";
        if (level >= 360) return "§d";
        if (level >= 320) return "§5";
        if (level >= 280) return "§9";
        if (level >= 240) return "§b";
        if (level >= 200) return "§3";
        if (level >= 160) return "§2";
        if (level >= 120) return "§a";
        if (level >= 80) return "§e";
        if (level >= 40) return "§f";
        return "§7";
    }
}
