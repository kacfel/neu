package com.neuskyblock.pv.page;

import com.neuskyblock.data.decode.LegacyTextParser;
import com.neuskyblock.data.model.ProfileBundle;
import com.neuskyblock.data.model.PvItem;
import com.neuskyblock.data.model.SkyBlockProfile;
import com.neuskyblock.data.model.StatsCalculator;
import com.neuskyblock.pv.GuiProfileViewer;
import com.neuskyblock.pv.GuiProfileViewerPage;
import com.neuskyblock.pv.render.PvDraw;
import com.neuskyblock.pv.render.PvPlayerPreview;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class BasicPage extends GuiProfileViewerPage {
    private static final Map<String, Item> SKILL_ORDER = new LinkedHashMap<>();

    static {
        SKILL_ORDER.put("taming", Items.SPAWNER);
        SKILL_ORDER.put("mining", Items.STONE_PICKAXE);
        SKILL_ORDER.put("foraging", Items.OAK_SAPLING);
        SKILL_ORDER.put("enchanting", Items.ENCHANTING_TABLE);
        SKILL_ORDER.put("carpentry", Items.CRAFTING_TABLE);
        SKILL_ORDER.put("farming", Items.GOLDEN_HOE);
        SKILL_ORDER.put("combat", Items.STONE_SWORD);
        SKILL_ORDER.put("fishing", Items.FISHING_ROD);
        SKILL_ORDER.put("alchemy", Items.BREWING_STAND);
        SKILL_ORDER.put("runecrafting", Items.MAGMA_CREAM);
        SKILL_ORDER.put("social", Items.EMERALD);
    }

    private final PvPlayerPreview playerPreview = new PvPlayerPreview();

    public BasicPage(GuiProfileViewer viewer) {
        super(viewer);
    }

    @Override
    public void render(GuiGraphicsExtractor g, Font font, ProfileBundle bundle, SkyBlockProfile profile,
                       int guiLeft, int guiTop, int mouseX, int mouseY) {
        // Player Name & Networth above player showcase
        PvDraw.centeredText(g, font, LegacyTextParser.parse("§b" + bundle.username()),
                guiLeft + 63, guiTop + 14, 0xFFFFFFFF, true);
        String nwLine = profile.networth > 0
                ? "§6NW: §e" + StatsCalculator.formatShort(profile.networth)
                : "§7Profile: §e" + profile.cuteName;
        PvDraw.centeredText(g, font, LegacyTextParser.parse(nwLine),
                guiLeft + 63, guiTop + 30, 0xFFFFFFFF, true);

        // Left column: 81x108 player showcase (matches NEU BasicPage coords guiLeft+23, guiTop+44)
        PvItem hoveredEquip = playerPreview.render(g, font, bundle, profile, guiLeft + 23, guiTop + 44, 81, 108, mouseX, mouseY);
        if (hoveredEquip != null && !hoveredEquip.tooltipLines().isEmpty()) {
            viewer.setTooltip("equip:" + hoveredEquip.skyblockId() + hoveredEquip.displayName().getString(), hoveredEquip.tooltipLines());
        }

        // Bottom-left quick economy & Fairy Souls
        PvDraw.centeredText(g, font, LegacyTextParser.parse("§7Purse: §6" + StatsCalculator.formatShort(profile.purse)),
                guiLeft + 63, guiTop + 158, 0xFFFFFFFF, true);
        PvDraw.centeredText(g, font, LegacyTextParser.parse("§7Bank: §6" + (profile.bankingApiEnabled ? StatsCalculator.formatShort(profile.bank) : "§cOFF")),
                guiLeft + 63, guiTop + 170, 0xFFFFFFFF, true);
        PvDraw.centeredText(g, font, LegacyTextParser.parse("§dSouls: §f" + profile.fairySouls + "/" + profile.fairySoulsMax),
                guiLeft + 63, guiTop + 182, 0xFFFFFFFF, true);

        // Center column: SkyBlock Level & Combat Stats (guiLeft + 128..216)
        int centerMid = guiLeft + 172;
        String lvlColor = StatsCalculator.skyblockLevelColorCode(profile.skyblockLevel);
        PvDraw.centeredText(g, font, LegacyTextParser.parse("§7SkyBlock Level"), centerMid, guiTop + 20, 0xFFAAAAAA, true);
        PvDraw.centeredText(g, font, LegacyTextParser.parse(lvlColor + "§l" + (int) profile.skyblockLevel), centerMid, guiTop + 33, 0xFFFFFFFF, true);
        PvDraw.progressBar(g, guiLeft + 132, guiTop + 46, 80, (float) profile.skyblockLevelProgress, false);
        PvDraw.centeredText(g, font, LegacyTextParser.parse("§e" + (int) (profile.skyblockLevelProgress * 100) + "/100 XP"),
                centerMid, guiTop + 54, 0xFFFFFF55, true);

        // Key stats block in center box
        int statY = guiTop + 70;
        drawStatLine(g, font, "§c❤ Health", profile.stats.getOrDefault("health", 0.0), guiLeft + 130, statY, 84);
        drawStatLine(g, font, "§a❈ Defense", profile.stats.getOrDefault("defense", 0.0), guiLeft + 130, statY + 11, 84);
        drawStatLine(g, font, "§c❁ Strength", profile.stats.getOrDefault("strength", 0.0), guiLeft + 130, statY + 22, 84);
        drawStatLine(g, font, "§9☣ Crit Ch.", profile.stats.getOrDefault("crit_chance", 0.0), guiLeft + 130, statY + 33, 84);
        drawStatLine(g, font, "§9☠ Crit Dmg", profile.stats.getOrDefault("crit_damage", 0.0), guiLeft + 130, statY + 44, 84);
        drawStatLine(g, font, "§b✎ Intel", profile.stats.getOrDefault("intelligence", 0.0), guiLeft + 130, statY + 55, 84);
        drawStatLine(g, font, "§b✯ Magic F.", profile.stats.getOrDefault("magic_find", 0.0), guiLeft + 130, statY + 66, 84);
        drawStatLine(g, font, "§f✦ Speed", profile.stats.getOrDefault("speed", 0.0), guiLeft + 130, statY + 77, 84);

        // Skill Average + Weight footer in center
        PvDraw.centeredText(g, font, LegacyTextParser.parse(String.format(java.util.Locale.ROOT, "§7Skill Avg: §e%.1f", profile.skillAverage)),
                centerMid, guiTop + 165, 0xFFFFFFFF, true);
        if (profile.senitherWeight > 0) {
            PvDraw.centeredText(g, font, LegacyTextParser.parse("§7Weight: §a" + StatsCalculator.formatCommas(profile.senitherWeight)),
                    centerMid, guiTop + 178, 0xFFFFFFFF, true);
        }

        // Right panel: 2-column NEU skill bars (x = guiLeft + 237 + 86*col, y = guiTop + 20 + 21*row)
        if (!profile.skillsApiEnabled) {
            PvDraw.centeredText(g, font, LegacyTextParser.parse("§cSkills API is disabled!"),
                    guiLeft + 322, guiTop + 96, 0xFFFF5555, true);
            return;
        }

        int pos = 0;
        for (Map.Entry<String, Item> entry : SKILL_ORDER.entrySet()) {
            String key = entry.getKey();
            SkyBlockProfile.SkillData skill = profile.skills.get(key);
            int level = skill != null ? skill.level() : 0;
            int max = skill != null ? skill.maxLevel() : 50;
            float prog = skill != null ? skill.progress() : 0.0f;
            boolean maxed = skill != null && skill.maxed();

            int col = pos / 8;
            int row = pos % 8;
            int x = guiLeft + 237 + 86 * col;
            int y = guiTop + 20 + 21 * row;
            if (pos >= 10) {
                // Place remaining skills cleanly in col 1
                col = 1;
                row = pos - 8;
                x = guiLeft + 237 + 86 * col;
                y = guiTop + 20 + 21 * row;
            }

            String label = Character.toUpperCase(key.charAt(0)) + key.substring(1);
            PvDraw.alignedPair(g, font,
                    LegacyTextParser.parse("§7" + label),
                    LegacyTextParser.parse((maxed ? "§6" : "§f") + level),
                    x, y, 80, 0xFFFFFFFF);
            PvDraw.progressBar(g, x, y + 10, 80, prog, maxed);

            if (mouseX >= x && mouseX <= x + 80 && mouseY >= y && mouseY <= y + 17) {
                List<Component> tip = new ArrayList<>();
                tip.add(LegacyTextParser.parse("§e" + label + " §f" + level + "/" + max));
                if (skill != null) {
                    tip.add(LegacyTextParser.parse("§7Total XP: §5" + StatsCalculator.formatCommas(skill.totalXp())));
                    if (maxed) {
                        tip.add(LegacyTextParser.parse("§6MAXED!"));
                    } else {
                        tip.add(LegacyTextParser.parse("§7Progress: §d" + StatsCalculator.formatShort(skill.xpInLevel())
                                + " / " + StatsCalculator.formatShort(skill.xpForNext())
                                + String.format(java.util.Locale.ROOT, " §8(%.1f%%)", prog * 100.0f)));
                    }
                }
                viewer.setTooltip("skill:" + key, tip);
            }
            pos++;
        }

        // Slayers compact summary below column 2 of skills
        int slayerStartY = guiTop + 90;
        PvDraw.text(g, font, LegacyTextParser.parse("§4§lSlayers"), guiLeft + 323, slayerStartY, 0xFFFF5555, true);
        int sy = slayerStartY + 12;
        String[] slayerKeys = {"zombie", "spider", "wolf", "enderman", "blaze", "vampire"};
        for (String sk : slayerKeys) {
            SkyBlockProfile.SlayerData sl = profile.slayers.get(sk);
            int slLvl = sl != null ? sl.level() : 0;
            String sName = Character.toUpperCase(sk.charAt(0)) + sk.substring(1);
            PvDraw.alignedPair(g, font,
                    LegacyTextParser.parse("§7" + sName),
                    LegacyTextParser.parse("§cLv " + slLvl),
                    guiLeft + 323, sy, 80, 0xFFFFFFFF);
            if (sl != null && mouseX >= guiLeft + 323 && mouseX <= guiLeft + 403 && mouseY >= sy && mouseY <= sy + 10) {
                List<Component> tip = new ArrayList<>();
                tip.add(LegacyTextParser.parse("§c" + sName + " Slayer §fLv " + sl.level()));
                tip.add(LegacyTextParser.parse("§7XP: §5" + StatsCalculator.formatCommas(sl.xp())));
                for (int t = 0; t < sl.tierKills().length; t++) {
                    if (sl.tierKills()[t] > 0) {
                        tip.add(LegacyTextParser.parse("§7T" + (t + 1) + " Kills: §e" + StatsCalculator.formatCommas(sl.tierKills()[t])));
                    }
                }
                viewer.setTooltip("slayer:" + sk, tip);
            }
            sy += 12;
        }
    }

    private void drawStatLine(GuiGraphicsExtractor g, Font font, String label, double value, int x, int y, int width) {
        PvDraw.alignedPair(g, font,
                LegacyTextParser.parse(label),
                LegacyTextParser.parse("§f" + StatsCalculator.formatShort(value)),
                x, y, width, 0xFFFFFFFF);
    }
}
