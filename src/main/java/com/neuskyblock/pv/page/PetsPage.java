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

import java.util.List;

public final class PetsPage extends GuiProfileViewerPage {
    private static final int PER_PAGE = 35;
    private int page = 0;
    private int selectedPetIdx = 0;

    public PetsPage(GuiProfileViewer viewer) {
        super(viewer);
    }

    @Override
    public void render(GuiGraphicsExtractor g, Font font, ProfileBundle bundle, SkyBlockProfile profile,
                       int guiLeft, int guiTop, int mouseX, int mouseY) {
        List<SkyBlockProfile.PetData> pets = profile.pets;
        PvDraw.centeredText(g, font, LegacyTextParser.parse("§5§lPets §7(" + pets.size() + ")"),
                guiLeft + 100, guiTop + 12, 0xFFFFFFFF, true);

        if (pets.isEmpty()) {
            PvDraw.centeredText(g, font, LegacyTextParser.parse("§7No pets found on this profile."),
                    guiLeft + 100, guiTop + 98, 0xFFAAAAAA, true);
            return;
        }

        int totalPages = Math.max(1, (int) Math.ceil(pets.size() / (double) PER_PAGE));
        page = Math.clamp(page, 0, totalPages - 1);
        selectedPetIdx = Math.clamp(selectedPetIdx, 0, pets.size() - 1);

        if (totalPages > 1) {
            PvDraw.text(g, font, "§7◀", guiLeft + 20, guiTop + 12, 0xFFFFFFFF, true);
            PvDraw.text(g, font, "§7▶", guiLeft + 174, guiTop + 12, 0xFFFFFFFF, true);
        }

        // Left 7x5 grid of pets
        int start = page * PER_PAGE;
        int end = Math.min(pets.size(), start + PER_PAGE);
        for (int i = start; i < end; i++) {
            int local = i - start;
            int col = local % 7;
            int row = local / 7;
            int sx = guiLeft + 24 + col * 22;
            int sy = guiTop + 32 + row * 28;
            SkyBlockProfile.PetData pet = pets.get(i);
            boolean hov = mouseX >= sx && mouseX < sx + 20 && mouseY >= sy && mouseY < sy + 20;
            boolean sel = i == selectedPetIdx;
            PvDraw.slotBackground(g, sx, sy, pet.rarityColorRgb(), hov || sel);
            PvDraw.itemWithOverlay(g, font, pet.icon().stack(), sx + 1, sy + 1, String.valueOf(pet.level()));
            if (hov) {
                viewer.setTooltip("pet:" + i, pet.icon().tooltipLines());
            }
        }

        // Center showcase + Right detail card for selected pet
        SkyBlockProfile.PetData sel = pets.get(selectedPetIdx);
        PvDraw.itemWithOverlay(g, font, sel.icon().stack(), guiLeft + 244, guiTop + 88, "");
        PvDraw.centeredText(g, font, LegacyTextParser.parse(sel.active() ? "§aACTIVE PET" : "§7Selected Pet"),
                guiLeft + 252, guiTop + 114, 0xFFFFFFFF, true);

        int dx = guiLeft + 319;
        PvDraw.text(g, font, sel.icon().displayName(), dx, guiTop + 26, 0xFFFFFFFF, true);
        PvDraw.text(g, font, LegacyTextParser.parse("§7Level: §e" + sel.level() + "/" + sel.maxLevel()), dx, guiTop + 42, 0xFFFFFFFF, true);
        PvDraw.progressBar(g, dx, guiTop + 53, 95, sel.progress(), sel.level() >= sel.maxLevel());

        PvDraw.text(g, font, LegacyTextParser.parse("§7Total XP: §5" + StatsCalculator.formatShort(sel.xp())), dx, guiTop + 68, 0xFFFFFFFF, true);
        PvDraw.text(g, font, LegacyTextParser.parse("§7Rarity: §6" + sel.rarity()), dx, guiTop + 82, 0xFFFFFFFF, true);
        PvDraw.text(g, font, LegacyTextParser.parse("§7Candy: §a" + sel.candyUsed() + "/10"), dx, guiTop + 96, 0xFFFFFFFF, true);
        String held = sel.heldItem() == null || sel.heldItem().isBlank() ? "None" : sel.heldItem().replace('_', ' ');
        PvDraw.text(g, font, LegacyTextParser.parse("§7Item:"), dx, guiTop + 112, 0xFFAAAAAA, true);
        PvDraw.text(g, font, LegacyTextParser.parse("§e" + (held.length() > 16 ? held.substring(0, 16) + "…" : held)),
                dx, guiTop + 123, 0xFFFFFF55, true);
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY, int button, int guiLeft, int guiTop) {
        if (mouseY >= guiTop + 8 && mouseY <= guiTop + 24) {
            if (mouseX >= guiLeft + 14 && mouseX <= guiLeft + 32) {
                page = Math.max(0, page - 1);
                return true;
            }
            if (mouseX >= guiLeft + 168 && mouseX <= guiLeft + 186) {
                page++;
                return true;
            }
        }
        int start = page * PER_PAGE;
        for (int local = 0; local < PER_PAGE; local++) {
            int col = local % 7;
            int row = local / 7;
            int sx = guiLeft + 24 + col * 22;
            int sy = guiTop + 32 + row * 28;
            if (mouseX >= sx && mouseX < sx + 20 && mouseY >= sy && mouseY < sy + 20) {
                selectedPetIdx = start + local;
                return true;
            }
        }
        return false;
    }

    @Override
    public void resetCache() {
        page = 0;
        selectedPetIdx = 0;
    }
}
