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

public final class GardenPage extends GuiProfileViewerPage {
    public GardenPage(GuiProfileViewer viewer) {
        super(viewer);
    }

    @Override
    public void render(GuiGraphicsExtractor g, Font font, ProfileBundle bundle, SkyBlockProfile profile,
                       int guiLeft, int guiTop, int mouseX, int mouseY) {
        SkyBlockProfile.GardenData gd = profile.garden;
        PvDraw.text(g, font, LegacyTextParser.parse("§2§lGarden Level " + gd.level), guiLeft + 30, guiTop + 20, 0xFFFFFFFF, true);
        PvDraw.progressBar(g, guiLeft + 30, guiTop + 34, 130, gd.progress, gd.level >= 15);
        PvDraw.text(g, font, LegacyTextParser.parse("§7Copper: §c" + StatsCalculator.formatCommas(gd.copper)), guiLeft + 30, guiTop + 50, 0xFFFFFFFF, true);
        PvDraw.text(g, font, LegacyTextParser.parse("§7Visitors Served: §a" + StatsCalculator.formatCommas(gd.visitorsServed)), guiLeft + 30, guiTop + 64, 0xFFFFFFFF, true);
        PvDraw.text(g, font, LegacyTextParser.parse("§7Unique Visitors: §e" + gd.uniqueVisitors), guiLeft + 30, guiTop + 78, 0xFFFFFFFF, true);
        PvDraw.text(g, font, LegacyTextParser.parse("§7Unlocked Plots: §b" + gd.unlockedPlots + "/24"), guiLeft + 30, guiTop + 114, 0xFFFFFFFF, true);

        PvDraw.text(g, font, LegacyTextParser.parse("§6§lCrop Milestones"), guiLeft + 195, guiTop + 20, 0xFFFFFFFF, true);
        int cy = guiTop + 36;
        for (Map.Entry<String, Integer> e : gd.cropMilestones.entrySet()) {
            if (cy > guiTop + 180) break;
            PvDraw.alignedPair(g, font, LegacyTextParser.parse("§7" + e.getKey()),
                    LegacyTextParser.parse("§aLv " + e.getValue()), guiLeft + 195, cy, 110, 0xFFFFFFFF);
            cy += 14;
        }
    }
}
