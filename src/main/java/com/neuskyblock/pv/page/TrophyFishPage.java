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

public final class TrophyFishPage extends GuiProfileViewerPage {
    public TrophyFishPage(GuiProfileViewer viewer) {
        super(viewer);
    }

    @Override
    public void render(GuiGraphicsExtractor g, Font font, ProfileBundle bundle, SkyBlockProfile profile,
                       int guiLeft, int guiTop, int mouseX, int mouseY) {
        SkyBlockProfile.CrimsonData c = profile.crimson;
        PvDraw.text(g, font, LegacyTextParser.parse("§3§lTrophy Fishing"), guiLeft + 22, guiTop + 22, 0xFFFFFFFF, true);
        PvDraw.text(g, font, LegacyTextParser.parse("§7Rank: §b" + c.trophyRank), guiLeft + 22, guiTop + 38, 0xFFFFFFFF, true);
        PvDraw.text(g, font, LegacyTextParser.parse("§7Total Caught: §e" + StatsCalculator.formatCommas(c.trophyTotalCaught)), guiLeft + 22, guiTop + 52, 0xFFFFFFFF, true);

        int idx = 0;
        for (SkyBlockProfile.TrophyFishEntry f : c.trophyFish) {
            if (idx >= 18) break;
            int col = idx / 9;
            int row = idx % 9;
            int x = guiLeft + 166 + col * 126;
            int y = guiTop + 22 + row * 18;
            String tiers = (f.bronze() > 0 ? "§8B " : "§0B ")
                    + (f.silver() > 0 ? "§7S " : "§0S ")
                    + (f.gold() > 0 ? "§6G " : "§0G ")
                    + (f.diamond() > 0 ? "§bD" : "§0D");
            PvDraw.alignedPair(g, font, LegacyTextParser.parse("§f" + f.name()), LegacyTextParser.parse(tiers), x, y, 118, 0xFFFFFFFF);
            idx++;
        }
    }
}
