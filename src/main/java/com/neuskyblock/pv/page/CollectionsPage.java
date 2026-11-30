package com.neuskyblock.pv.page;

import com.neuskyblock.data.decode.LegacyTextParser;
import com.neuskyblock.data.model.ProfileBundle;
import com.neuskyblock.data.model.SkyBlockProfile;
import com.neuskyblock.pv.GuiProfileViewer;
import com.neuskyblock.pv.GuiProfileViewerPage;
import com.neuskyblock.pv.render.PvDraw;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.ArrayList;
import java.util.List;

public final class CollectionsPage extends GuiProfileViewerPage {
    private int selectedCatIdx = 0;

    public CollectionsPage(GuiProfileViewer viewer) {
        super(viewer);
    }

    @Override
    public void render(GuiGraphicsExtractor g, Font font, ProfileBundle bundle, SkyBlockProfile profile,
                       int guiLeft, int guiTop, int mouseX, int mouseY) {
        if (!profile.collectionsApiEnabled) {
            PvDraw.centeredText(g, font, LegacyTextParser.parse("§cCollections API is disabled!"),
                    guiLeft + 215, guiTop + 98, 0xFFFF5555, true);
            return;
        }
        List<String> categories = new ArrayList<>(profile.collections.keySet());
        if (categories.isEmpty()) {
            PvDraw.centeredText(g, font, LegacyTextParser.parse("§7No collection data available."),
                    guiLeft + 215, guiTop + 98, 0xFFAAAAAA, true);
            return;
        }

        selectedCatIdx = Math.clamp(selectedCatIdx, 0, categories.size() - 1);

        // Left category list
        for (int i = 0; i < Math.min(categories.size(), 8); i++) {
            String cat = categories.get(i);
            int by = guiTop + 14 + i * 22;
            boolean sel = i == selectedCatIdx;
            boolean hov = mouseX >= guiLeft + 8 && mouseX < guiLeft + 86 && mouseY >= by && mouseY < by + 18;
            g.fill(guiLeft + 8, by, guiLeft + 86, by + 18, sel ? 0xFF4B6B9A : (hov ? 0xFF3E3E4E : 0xFF282830));
            PvDraw.text(g, font, LegacyTextParser.parse((sel ? "§e" : "§7") + cat), guiLeft + 12, by + 5, 0xFFFFFFFF, true);
        }

        String activeCat = categories.get(selectedCatIdx);
        List<SkyBlockProfile.CollectionEntry> entries = profile.collections.getOrDefault(activeCat, List.of());
        PvDraw.text(g, font, LegacyTextParser.parse("§6§l" + activeCat + " Collections §7(" + entries.size() + ")"),
                guiLeft + 104, guiTop + 12, 0xFFFFFFFF, true);

        // Grid of collection slots (10 columns)
        int startX = guiLeft + 104;
        int startY = guiTop + 34;
        for (int i = 0; i < Math.min(entries.size(), 50); i++) {
            SkyBlockProfile.CollectionEntry col = entries.get(i);
            int c = i % 10;
            int r = i / 10;
            int sx = startX + c * 31;
            int sy = startY + r * 32;
            boolean hov = mouseX >= sx && mouseX < sx + 20 && mouseY >= sy && mouseY < sy + 20;
            PvDraw.slotBackground(g, sx, sy, col.maxed() ? 0xFFAA00 : 0x55FF55, hov);
            PvDraw.itemWithOverlay(g, font, col.icon().stack(), sx + 1, sy + 1, String.valueOf(col.tier()));
            PvDraw.centeredText(g, font, LegacyTextParser.parse((col.maxed() ? "§6" : "§f") + col.tier() + "/" + col.maxTier()),
                    sx + 9, sy + 20, 0xFFFFFFFF, false);
            if (hov) {
                viewer.setTooltip("col:" + col.id(), col.icon().tooltipLines());
            }
        }
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY, int button, int guiLeft, int guiTop) {
        for (int i = 0; i < 8; i++) {
            int by = guiTop + 14 + i * 22;
            if (mouseX >= guiLeft + 8 && mouseX < guiLeft + 86 && mouseY >= by && mouseY < by + 18) {
                selectedCatIdx = i;
                return true;
            }
        }
        return false;
    }

    @Override
    public void resetCache() {
        selectedCatIdx = 0;
    }
}
