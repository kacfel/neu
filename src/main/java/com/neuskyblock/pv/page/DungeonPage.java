package com.neuskyblock.pv.page;

import com.neuskyblock.data.decode.LegacyTextParser;
import com.neuskyblock.data.model.ProfileBundle;
import com.neuskyblock.data.model.SkyBlockProfile;
import com.neuskyblock.data.model.StatsCalculator;
import com.neuskyblock.pv.GuiProfileViewer;
import com.neuskyblock.pv.GuiProfileViewerPage;
import com.neuskyblock.pv.render.PvDraw;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Map;

public final class DungeonPage extends GuiProfileViewerPage {
    private boolean masterMode = false;

    public DungeonPage(GuiProfileViewer viewer) {
        super(viewer);
    }

    @Override
    public void render(GuiGraphicsExtractor g, Font font, ProfileBundle bundle, SkyBlockProfile profile,
                       int guiLeft, int guiTop, int mouseX, int mouseY) {
        SkyBlockProfile.DungeonData d = profile.dungeons;

        // Left box: Catacombs overview & Normal/Master toggle
        PvDraw.text(g, font, LegacyTextParser.parse("§4§lCatacombs"), guiLeft + 23, guiTop + 20, 0xFFFFFFFF, true);
        PvDraw.alignedPair(g, font,
                LegacyTextParser.parse("§7Cata Level"),
                LegacyTextParser.parse("§e" + d.cataLevel),
                guiLeft + 23, guiTop + 34, 110, 0xFFFFFFFF);
        PvDraw.progressBar(g, guiLeft + 23, guiTop + 45, 110, d.cataProgress, d.cataLevel >= 50);

        // Mode toggle button
        int btnX = guiLeft + 23;
        int btnY = guiTop + 56;
        boolean hovToggle = mouseX >= btnX && mouseX < btnX + 110 && mouseY >= btnY && mouseY < btnY + 14;
        g.fill(btnX, btnY, btnX + 110, btnY + 14, hovToggle ? 0xFF4A4A5A : 0xFF2B2B35);
        PvDraw.centeredText(g, font, LegacyTextParser.parse(masterMode ? "§cMode: Master Mode" : "§aMode: Normal Floors"),
                btnX + 55, btnY + 3, 0xFFFFFFFF, true);

        PvDraw.alignedPair(g, font, LegacyTextParser.parse("§7Selected Class"), LegacyTextParser.parse("§b" + d.selectedClass),
                guiLeft + 23, guiTop + 82, 110, 0xFFFFFFFF);
        PvDraw.alignedPair(g, font, LegacyTextParser.parse("§7Total XP"), LegacyTextParser.parse("§5" + StatsCalculator.formatShort(d.cataXp)),
                guiLeft + 23, guiTop + 96, 110, 0xFFFFFFFF);
        PvDraw.alignedPair(g, font, LegacyTextParser.parse("§7Secrets Found"), LegacyTextParser.parse("§e" + StatsCalculator.formatCommas(d.secretsFound)),
                guiLeft + 23, guiTop + 110, 110, 0xFFFFFFFF);

        // Middle box: Dungeon Classes
        PvDraw.text(g, font, LegacyTextParser.parse("§6§lDungeon Classes"), guiLeft + 161, guiTop + 20, 0xFFFFFFFF, true);
        String[] classOrder = {"healer", "mage", "berserk", "archer", "tank"};
        int cy = guiTop + 36;
        for (String cls : classOrder) {
            SkyBlockProfile.SkillData cd = d.classes.get(cls);
            int lvl = cd != null ? cd.level() : 0;
            float prog = cd != null ? cd.progress() : 0.0f;
            String label = Character.toUpperCase(cls.charAt(0)) + cls.substring(1);
            PvDraw.alignedPair(g, font, LegacyTextParser.parse("§7" + label), LegacyTextParser.parse("§f" + lvl),
                    guiLeft + 161, cy, 112, 0xFFFFFFFF);
            PvDraw.progressBar(g, guiLeft + 161, cy + 10, 112, prog, lvl >= 50);
            if (cd != null && mouseX >= guiLeft + 161 && mouseX <= guiLeft + 273 && mouseY >= cy && mouseY <= cy + 18) {
                viewer.setTooltip("dclass:" + cls, List.of(
                        LegacyTextParser.parse("§e" + label + " §fLv " + lvl),
                        LegacyTextParser.parse("§7XP: §5" + StatsCalculator.formatCommas(cd.totalXp()))
                ));
            }
            cy += 26;
        }

        // Right box: Floors table (F1-F7 or M1-M7)
        Map<String, SkyBlockProfile.FloorData> floors = masterMode ? d.masterFloors : d.normalFloors;
        PvDraw.text(g, font, LegacyTextParser.parse(masterMode ? "§c§lMaster Floors" : "§e§lCatacombs Floors"),
                guiLeft + 298, guiTop + 20, 0xFFFFFFFF, true);

        if (floors.isEmpty()) {
            PvDraw.text(g, font, LegacyTextParser.parse("§7No completions recorded."), guiLeft + 298, guiTop + 42, 0xFFAAAAAA, true);
            return;
        }

        int fy = guiTop + 36;
        for (SkyBlockProfile.FloorData floor : floors.values()) {
            if (fy > guiTop + 182) break;
            PvDraw.alignedPair(g, font,
                    LegacyTextParser.parse("§7" + floor.id() + " §8(S+ " + floor.fastestSPlus() + ")"),
                    LegacyTextParser.parse("§a" + StatsCalculator.formatCommas(floor.completions())),
                    guiLeft + 298, fy, 112, 0xFFFFFFFF);
            if (mouseX >= guiLeft + 298 && mouseX <= guiLeft + 410 && mouseY >= fy && mouseY <= fy + 14) {
                viewer.setTooltip("floor:" + floor.id(), List.of(
                        LegacyTextParser.parse("§6" + floor.name() + " (" + floor.id() + ")"),
                        LegacyTextParser.parse("§7Completions: §a" + StatsCalculator.formatCommas(floor.completions())),
                        LegacyTextParser.parse("§7Best Score: §e" + floor.bestScore()),
                        LegacyTextParser.parse("§7Fastest S: §b" + floor.fastestS()),
                        LegacyTextParser.parse("§7Fastest S+: §d" + floor.fastestSPlus())
                ));
            }
            fy += 18;
        }
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY, int button, int guiLeft, int guiTop) {
        int btnX = guiLeft + 23;
        int btnY = guiTop + 56;
        if (mouseX >= btnX && mouseX < btnX + 110 && mouseY >= btnY && mouseY < btnY + 14) {
            masterMode = !masterMode;
            return true;
        }
        return false;
    }
}
