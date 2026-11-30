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

public final class MiningPage extends GuiProfileViewerPage {
    public MiningPage(GuiProfileViewer viewer) {
        super(viewer);
    }

    @Override
    public void render(GuiGraphicsExtractor g, Font font, ProfileBundle bundle, SkyBlockProfile profile,
                       int guiLeft, int guiTop, int mouseX, int mouseY) {
        SkyBlockProfile.MiningData m = profile.mining;

        // Left summary panel
        PvDraw.text(g, font, LegacyTextParser.parse("§5§lHeart of the Mountain"), guiLeft + 20, guiTop + 18, 0xFFFFFFFF, true);
        PvDraw.alignedPair(g, font, LegacyTextParser.parse("§7HotM Tier"), LegacyTextParser.parse("§d" + m.hotmTier),
                guiLeft + 20, guiTop + 32, 114, 0xFFFFFFFF);
        PvDraw.progressBar(g, guiLeft + 20, guiTop + 43, 114, m.hotmProgress, m.hotmTier >= 10);

        PvDraw.text(g, font, LegacyTextParser.parse("§2Mithril Powder"), guiLeft + 20, guiTop + 60, 0xFFFFFFFF, true);
        PvDraw.text(g, font, LegacyTextParser.parse("§a" + StatsCalculator.formatShort(m.mithrilPowder) + " §8/ " + StatsCalculator.formatShort(m.mithrilPowderTotal)),
                guiLeft + 20, guiTop + 70, 0xFFFFFFFF, true);

        PvDraw.text(g, font, LegacyTextParser.parse("§dGemstone Powder"), guiLeft + 20, guiTop + 86, 0xFFFFFFFF, true);
        PvDraw.text(g, font, LegacyTextParser.parse("§d" + StatsCalculator.formatShort(m.gemstonePowder) + " §8/ " + StatsCalculator.formatShort(m.gemstonePowderTotal)),
                guiLeft + 20, guiTop + 96, 0xFFFFFFFF, true);

        PvDraw.text(g, font, LegacyTextParser.parse("§bGlacite Powder"), guiLeft + 20, guiTop + 112, 0xFFFFFFFF, true);
        PvDraw.text(g, font, LegacyTextParser.parse("§b" + StatsCalculator.formatShort(m.glacitePowder) + " §8/ " + StatsCalculator.formatShort(m.glacitePowderTotal)),
                guiLeft + 20, guiTop + 122, 0xFFFFFFFF, true);

        PvDraw.alignedPair(g, font, LegacyTextParser.parse("§7Commissions"), LegacyTextParser.parse("§e" + StatsCalculator.formatCommas(m.commissionsTotal)),
                guiLeft + 20, guiTop + 142, 114, 0xFFFFFFFF);
        PvDraw.alignedPair(g, font, LegacyTextParser.parse("§7Nucleus Runs"), LegacyTextParser.parse("§6" + StatsCalculator.formatCommas(m.nucleusRuns)),
                guiLeft + 20, guiTop + 154, 114, 0xFFFFFFFF);
        PvDraw.alignedPair(g, font, LegacyTextParser.parse("§7Tokens"), LegacyTextParser.parse("§5" + m.tokensSpent + "/" + m.tokensTotal),
                guiLeft + 20, guiTop + 166, 114, 0xFFFFFFFF);

        // Right panel: Active HotM Perks
        PvDraw.text(g, font, LegacyTextParser.parse("§5§lUnlocked HotM Perks §7(" + m.perks.size() + ")"),
                guiLeft + 160, guiTop + 18, 0xFFFFFFFF, true);

        int idx = 0;
        for (Map.Entry<String, Integer> e : m.perks.entrySet()) {
            if (idx >= 24) break;
            int col = idx / 12;
            int row = idx % 12;
            int px = guiLeft + 160 + col * 128;
            int py = guiTop + 34 + row * 13;
            String name = e.getKey().length() > 16 ? e.getKey().substring(0, 16) + "…" : e.getKey();
            PvDraw.alignedPair(g, font, LegacyTextParser.parse("§7" + name), LegacyTextParser.parse("§aLv " + e.getValue()),
                    px, py, 120, 0xFFFFFFFF);
            idx++;
        }
    }
}
