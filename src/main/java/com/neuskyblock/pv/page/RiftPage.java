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

public final class RiftPage extends GuiProfileViewerPage {
    public RiftPage(GuiProfileViewer viewer) {
        super(viewer);
    }

    @Override
    public void render(GuiGraphicsExtractor g, Font font, ProfileBundle bundle, SkyBlockProfile profile,
                       int guiLeft, int guiTop, int mouseX, int mouseY) {
        SkyBlockProfile.RiftData r = profile.rift;
        PvDraw.text(g, font, LegacyTextParser.parse("§5§lThe Rift Dimension"), guiLeft + 115, guiTop + 24, 0xFFFFFFFF, true);
        PvDraw.text(g, font, LegacyTextParser.parse("§7Motes Purse: §d" + StatsCalculator.formatCommas(r.motes)), guiLeft + 115, guiTop + 46, 0xFFFFFFFF, true);
        PvDraw.text(g, font, LegacyTextParser.parse("§7Lifetime Motes: §5" + StatsCalculator.formatCommas(r.lifetimeMotes)), guiLeft + 115, guiTop + 62, 0xFFFFFFFF, true);
        PvDraw.text(g, font, LegacyTextParser.parse("§7Timecharms: §e" + r.timecharms + "/8"), guiLeft + 115, guiTop + 78, 0xFFFFFFFF, true);
        PvDraw.text(g, font, LegacyTextParser.parse("§7Enigma Souls: §d" + r.enigmaSouls), guiLeft + 115, guiTop + 94, 0xFFFFFFFF, true);
        PvDraw.text(g, font, LegacyTextParser.parse("§7Visits: §f" + StatsCalculator.formatCommas(r.visits)), guiLeft + 115, guiTop + 110, 0xFFFFFFFF, true);
    }
}
