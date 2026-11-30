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

import java.util.Map;

public final class CrimsonIslePage extends GuiProfileViewerPage {
    public CrimsonIslePage(GuiProfileViewer viewer) {
        super(viewer);
    }

    @Override
    public void render(GuiGraphicsExtractor g, Font font, ProfileBundle bundle, SkyBlockProfile profile,
                       int guiLeft, int guiTop, int mouseX, int mouseY) {
        SkyBlockProfile.CrimsonData c = profile.crimson;

        PvDraw.text(g, font, LegacyTextParser.parse("§4§lFactions & Reputation"), guiLeft + 22, guiTop + 24, 0xFFFFFFFF, true);
        PvDraw.text(g, font, LegacyTextParser.parse("§7Selected: §e" + c.faction), guiLeft + 22, guiTop + 42, 0xFFFFFFFF, true);
        PvDraw.text(g, font, LegacyTextParser.parse("§5Mage Rep: §f" + StatsCalculator.formatCommas(c.mageReputation)), guiLeft + 22, guiTop + 58, 0xFFFFFFFF, true);
        PvDraw.text(g, font, LegacyTextParser.parse("§cBarbarian Rep: §f" + StatsCalculator.formatCommas(c.barbarianReputation)), guiLeft + 22, guiTop + 74, 0xFFFFFFFF, true);

        PvDraw.text(g, font, LegacyTextParser.parse("§6§lKuudra Completions"), guiLeft + 156, guiTop + 24, 0xFFFFFFFF, true);
        int ky = guiTop + 42;
        if (c.kuudraTiers.isEmpty()) {
            PvDraw.text(g, font, LegacyTextParser.parse("§7No Kuudra runs."), guiLeft + 156, ky, 0xFFAAAAAA, true);
        } else {
            for (Map.Entry<String, Integer> e : c.kuudraTiers.entrySet()) {
                PvDraw.alignedPair(g, font, LegacyTextParser.parse("§7" + e.getKey()),
                        LegacyTextParser.parse("§a" + StatsCalculator.formatCommas(e.getValue())),
                        guiLeft + 156, ky, 110, 0xFFFFFFFF);
                ky += 16;
            }
        }

        PvDraw.text(g, font, LegacyTextParser.parse("§e§lDojo & Trophy Fishing"), guiLeft + 294, guiTop + 24, 0xFFFFFFFF, true);
        PvDraw.text(g, font, LegacyTextParser.parse("§7Dojo Points: §e" + StatsCalculator.formatCommas(c.dojoPoints)), guiLeft + 294, guiTop + 42, 0xFFFFFFFF, true);
        PvDraw.text(g, font, LegacyTextParser.parse("§7Dojo Belt: §6" + c.dojoRank), guiLeft + 294, guiTop + 58, 0xFFFFFFFF, true);
        PvDraw.text(g, font, LegacyTextParser.parse("§7Trophy Rank: §3" + c.trophyRank), guiLeft + 294, guiTop + 124, 0xFFFFFFFF, true);
        PvDraw.text(g, font, LegacyTextParser.parse("§7Total Caught: §b" + StatsCalculator.formatCommas(c.trophyTotalCaught)), guiLeft + 294, guiTop + 140, 0xFFFFFFFF, true);
    }
}
