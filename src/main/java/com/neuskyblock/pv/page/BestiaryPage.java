package com.neuskyblock.pv.page;

import com.neuskyblock.data.decode.LegacyTextParser;
import com.neuskyblock.data.model.ProfileBundle;
import com.neuskyblock.data.model.SkyBlockProfile;
import com.neuskyblock.pv.GuiProfileViewer;
import com.neuskyblock.pv.GuiProfileViewerPage;
import com.neuskyblock.pv.render.PvDraw;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class BestiaryPage extends GuiProfileViewerPage {
    public BestiaryPage(GuiProfileViewer viewer) {
        super(viewer);
    }

    @Override
    public void render(GuiGraphicsExtractor g, Font font, ProfileBundle bundle, SkyBlockProfile profile,
                       int guiLeft, int guiTop, int mouseX, int mouseY) {
        SkyBlockProfile.BestiaryData b = profile.bestiary;
        PvDraw.text(g, font, LegacyTextParser.parse("§c§lBestiary Milestone"), guiLeft + 24, guiTop + 16, 0xFFFFFFFF, true);
        PvDraw.text(g, font, LegacyTextParser.parse("§7Milestone: §e" + b.level + " §8/ " + b.maxLevel), guiLeft + 24, guiTop + 48, 0xFFFFFFFF, true);
        PvDraw.text(g, font, LegacyTextParser.parse("§7Families Unlocked: §a" + b.familiesUnlocked), guiLeft + 24, guiTop + 66, 0xFFFFFFFF, true);
        PvDraw.text(g, font, LegacyTextParser.parse("§7Families Maxed: §6" + b.familiesMaxed), guiLeft + 24, guiTop + 84, 0xFFFFFFFF, true);
    }
}
