package com.neuskyblock.pv.page;

import com.neuskyblock.data.decode.LegacyTextParser;
import com.neuskyblock.pv.GuiProfileViewer;
import com.neuskyblock.pv.ProfileTab;
import com.neuskyblock.pv.render.PvDraw;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class ErrorFallbackPage {
    private ErrorFallbackPage() {}

    public static void renderCrash(GuiGraphicsExtractor g, Font font, ProfileTab tab, Throwable error, int guiLeft, int guiTop) {
        int cx = guiLeft + GuiProfileViewer.SIZE_X / 2;
        PvDraw.centeredText(g, font, LegacyTextParser.parse("§cTab failed to render: §f" + tab.name()), cx, guiTop + 74, 0xFFFF5555, true);
        String msg = error.getClass().getSimpleName() + ": " + (error.getMessage() != null ? error.getMessage() : "");
        if (msg.length() > 64) msg = msg.substring(0, 64) + "…";
        PvDraw.centeredText(g, font, LegacyTextParser.parse("§7" + msg), cx, guiTop + 92, 0xFFCCCCCC, true);
        PvDraw.centeredText(g, font, LegacyTextParser.parse("§eSwitch to another tab at the top to continue."), cx, guiTop + 110, 0xFFFFFF55, true);
    }
}
