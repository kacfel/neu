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

public final class ExtraPage extends GuiProfileViewerPage {
    public ExtraPage(GuiProfileViewer viewer) {
        super(viewer);
    }

    @Override
    public void render(GuiGraphicsExtractor g, Font font, ProfileBundle bundle, SkyBlockProfile profile,
                       int guiLeft, int guiTop, int mouseX, int mouseY) {
        SkyBlockProfile.ExtraStatsData ex = profile.extra;

        drawCard(g, font, guiLeft + 22, guiTop + 22, "§6Economy", new String[]{
                "§7Purse: §6" + StatsCalculator.formatShort(profile.purse),
                "§7Bank: §6" + StatsCalculator.formatShort(profile.bank),
                "§7Networth: §e" + StatsCalculator.formatShort(profile.networth),
                "§7Unsoulbound: §e" + StatsCalculator.formatShort(profile.unsoulboundNetworth)
        });

        drawCard(g, font, guiLeft + 124, guiTop + 22, "§dAccessories", new String[]{
                "§7Magical Power: §d" + StatsCalculator.formatCommas(ex.magicalPower),
                "§7Power Stone: §e" + ex.selectedPower,
                "§7Soulflow: §3" + StatsCalculator.formatShort(ex.soulflow),
                "§7Fairy Souls: §d" + profile.fairySouls + "/" + profile.fairySoulsMax
        });

        drawCard(g, font, guiLeft + 226, guiTop + 22, "§cCombat Misc", new String[]{
                "§7Total Kills: §a" + StatsCalculator.formatCommas(ex.totalKills),
                "§7Total Deaths: §c" + StatsCalculator.formatCommas(ex.totalDeaths),
                "§7Senither Wt: §b" + StatsCalculator.formatCommas(profile.senitherWeight),
                "§7Lily Wt: §b" + StatsCalculator.formatCommas(profile.lilyWeight)
        });

        drawCard(g, font, guiLeft + 328, guiTop + 22, "§eAuctions & Minions", new String[]{
                "§7AH Created: §f" + ex.auctionsCreated,
                "§7AH Won: §f" + ex.auctionsWon,
                "§7Unique Minions: §a" + ex.uniqueMinions,
                "§7Minion Slots: §e" + ex.minionSlots
        });
    }

    private void drawCard(GuiGraphicsExtractor g, Font font, int x, int y, String title, String[] lines) {
        PvDraw.text(g, font, LegacyTextParser.parse(title), x, y, 0xFFFFFFFF, true);
        int ly = y + 16;
        for (String line : lines) {
            PvDraw.text(g, font, LegacyTextParser.parse(line), x, ly, 0xFFFFFFFF, true);
            ly += 14;
        }
    }
}
