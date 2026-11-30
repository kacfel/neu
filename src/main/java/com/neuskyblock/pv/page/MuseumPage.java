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

public final class MuseumPage extends GuiProfileViewerPage {
    public MuseumPage(GuiProfileViewer viewer) {
        super(viewer);
    }

    @Override
    public void render(GuiGraphicsExtractor g, Font font, ProfileBundle bundle, SkyBlockProfile profile,
                       int guiLeft, int guiTop, int mouseX, int mouseY) {
        if (!profile.museumApiEnabled) {
            PvDraw.centeredText(g, font, LegacyTextParser.parse("§cMuseum API is disabled for this player!"),
                    guiLeft + 215, guiTop + 98, 0xFFFF5555, true);
            return;
        }
        SkyBlockProfile.MuseumData m = profile.museum;
        PvDraw.text(g, font, LegacyTextParser.parse("§6§lMuseum Overview"), guiLeft + 24, guiTop + 24, 0xFFFFFFFF, true);
        PvDraw.text(g, font, LegacyTextParser.parse("§7Value: §6" + StatsCalculator.formatShort(m.totalValue)), guiLeft + 24, guiTop + 44, 0xFFFFFFFF, true);
        PvDraw.text(g, font, LegacyTextParser.parse("§7Weapons: §e" + m.donatedWeapons), guiLeft + 24, guiTop + 64, 0xFFFFFFFF, true);
        PvDraw.text(g, font, LegacyTextParser.parse("§7Armor Sets: §e" + m.donatedArmor), guiLeft + 24, guiTop + 78, 0xFFFFFFFF, true);
        PvDraw.text(g, font, LegacyTextParser.parse("§7Rarities: §e" + m.donatedRarities), guiLeft + 24, guiTop + 92, 0xFFFFFFFF, true);
        PvDraw.text(g, font, LegacyTextParser.parse("§7Special: §e" + m.donatedSpecial), guiLeft + 24, guiTop + 106, 0xFFFFFFFF, true);
    }
}
