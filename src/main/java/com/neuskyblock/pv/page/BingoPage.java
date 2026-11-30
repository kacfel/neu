package com.neuskyblock.pv.page;

import com.neuskyblock.data.decode.LegacyTextParser;
import com.neuskyblock.data.model.ProfileBundle;
import com.neuskyblock.data.model.SkyBlockProfile;
import com.neuskyblock.pv.GuiProfileViewer;
import com.neuskyblock.pv.GuiProfileViewerPage;
import com.neuskyblock.pv.render.PvDraw;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class BingoPage extends GuiProfileViewerPage {
    public BingoPage(GuiProfileViewer viewer) {
        super(viewer);
    }

    @Override
    public void render(GuiGraphicsExtractor g, Font font, ProfileBundle bundle, SkyBlockProfile profile,
                       int guiLeft, int guiTop, int mouseX, int mouseY) {
        boolean isBingo = "bingo".equalsIgnoreCase(profile.gameMode);
        PvDraw.text(g, font, LegacyTextParser.parse("§e§lBingo Card"), guiLeft + 24, guiTop + 22, 0xFFFFFFFF, true);
        if (!isBingo) {
            PvDraw.text(g, font, LegacyTextParser.parse("§7Selected profile is not a Bingo profile."), guiLeft + 24, guiTop + 42, 0xFFAAAAAA, true);
            return;
        }
        PvDraw.text(g, font, LegacyTextParser.parse("§aCompleted: §f" + profile.bingo.completedGoals + "/20"), guiLeft + 24, guiTop + 42, 0xFFFFFFFF, true);
        PvDraw.text(g, font, LegacyTextParser.parse("§6Points: §f" + profile.bingo.points), guiLeft + 24, guiTop + 58, 0xFFFFFFFF, true);
    }
}
