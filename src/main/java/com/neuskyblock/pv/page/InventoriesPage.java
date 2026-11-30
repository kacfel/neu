package com.neuskyblock.pv.page;

import com.neuskyblock.data.decode.LegacyTextParser;
import com.neuskyblock.data.model.ProfileBundle;
import com.neuskyblock.data.model.PvItem;
import com.neuskyblock.data.model.SkyBlockProfile;
import com.neuskyblock.pv.GuiProfileViewer;
import com.neuskyblock.pv.GuiProfileViewerPage;
import com.neuskyblock.pv.render.PvDraw;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

public final class InventoriesPage extends GuiProfileViewerPage {
    private record InvCategory(String key, String label, Item icon) {}

    private static final List<InvCategory> CATEGORIES = List.of(
            new InvCategory("inventory", "Inventory", Items.CHEST),
            new InvCategory("armor", "Armor", Items.DIAMOND_CHESTPLATE),
            new InvCategory("equipment", "Equipment", Items.NETHER_STAR),
            new InvCategory("enderchest", "Ender Chest", Items.ENDER_CHEST),
            new InvCategory("storage", "Backpacks", Items.SHULKER_BOX),
            new InvCategory("wardrobe", "Wardrobe", Items.LEATHER_CHESTPLATE),
            new InvCategory("accessories", "Accessory Bag", Items.EMERALD),
            new InvCategory("potion_bag", "Potion Bag", Items.POTION),
            new InvCategory("fishing_bag", "Fishing Bag", Items.FISHING_ROD),
            new InvCategory("quiver", "Quiver", Items.ARROW),
            new InvCategory("personal_vault", "Personal Vault", Items.IRON_BLOCK)
    );

    private static final int PAGE_SIZE = 45;
    private int selectedCategoryIdx = 0;
    private int currentPage = 0;

    public InventoriesPage(GuiProfileViewer viewer) {
        super(viewer);
    }

    @Override
    public void render(GuiGraphicsExtractor g, Font font, ProfileBundle bundle, SkyBlockProfile profile,
                       int guiLeft, int guiTop, int mouseX, int mouseY) {
        // Left selector buttons (grid of category icons)
        PvDraw.text(g, font, LegacyTextParser.parse("§b§lContainers"), guiLeft + 16, guiTop + 14, 0xFFFFFFFF, true);
        for (int i = 0; i < CATEGORIES.size(); i++) {
            InvCategory cat = CATEGORIES.get(i);
            int col = i % 3;
            int row = i / 3;
            int bx = guiLeft + 18 + col * 24;
            int by = guiTop + 30 + row * 24;
            boolean active = i == selectedCategoryIdx;
            boolean hov = mouseX >= bx && mouseX < bx + 20 && mouseY >= by && mouseY < by + 20;
            g.fill(bx, by, bx + 20, by + 20, active ? 0xFF4B6B9A : (hov ? 0xFF454555 : 0xFF2B2B33));
            PvDraw.itemWithOverlay(g, font, new ItemStack(cat.icon()), bx + 2, by + 2, "");
            if (hov) {
                viewer.setTooltip("invcat:" + cat.key(), List.of(LegacyTextParser.parse("§e" + cat.label())));
            }
        }

        if (!profile.inventoryApiEnabled) {
            PvDraw.centeredText(g, font, LegacyTextParser.parse("§cInventory API is disabled for this player!"),
                    guiLeft + 290, guiTop + 96, 0xFFFF5555, true);
            return;
        }

        InvCategory selected = CATEGORIES.get(selectedCategoryIdx);
        List<PvItem> items = profile.getInventory(selected.key());
        int totalPages = Math.max(1, (int) Math.ceil(items.size() / (double) PAGE_SIZE));
        currentPage = Math.clamp(currentPage, 0, totalPages - 1);

        // Header + pagination controls
        PvDraw.text(g, font, LegacyTextParser.parse("§e" + selected.label() + " §7(" + items.size() + " slots)"),
                guiLeft + 145, guiTop + 14, 0xFFFFFFFF, true);

        if (totalPages > 1) {
            String pageStr = "§7Page §f" + (currentPage + 1) + "/" + totalPages;
            PvDraw.text(g, font, LegacyTextParser.parse(pageStr), guiLeft + 336, guiTop + 14, 0xFFFFFFFF, true);
            drawArrowButton(g, font, "◀", guiLeft + 318, guiTop + 12, mouseX, mouseY);
            drawArrowButton(g, font, "▶", guiLeft + 398, guiTop + 12, mouseX, mouseY);
        }

        if (items.isEmpty()) {
            PvDraw.centeredText(g, font, LegacyTextParser.parse("§7Container is empty or unavailable from API."),
                    guiLeft + 280, guiTop + 98, 0xFFAAAAAA, true);
            return;
        }

        // 9x5 slot grid (18x18 px each)
        int gridX = guiLeft + 228;
        int gridY = guiTop + 36;
        int start = currentPage * PAGE_SIZE;
        int end = Math.min(items.size(), start + PAGE_SIZE);

        for (int idx = start; idx < end; idx++) {
            int local = idx - start;
            int col = local % 9;
            int row = local / 9;
            int sx = gridX + col * 19;
            int sy = gridY + row * 19;

            PvItem item = items.get(idx);
            boolean hov = mouseX >= sx && mouseX < sx + 18 && mouseY >= sy && mouseY < sy + 18;
            PvDraw.slotBackground(g, sx, sy, item.rarityColorRgb(), hov);
            if (!item.isEmpty()) {
                PvDraw.itemWithOverlay(g, font, item.stack(), sx + 1, sy + 1, item.overlayText());
                if (hov && !item.tooltipLines().isEmpty()) {
                    viewer.setTooltip("invitem:" + selected.key() + ":" + idx, item.tooltipLines());
                }
            }
        }
    }

    private void drawArrowButton(GuiGraphicsExtractor g, Font font, String symbol, int x, int y, int mx, int my) {
        boolean hov = mx >= x && mx < x + 14 && my >= y && my < y + 12;
        g.fill(x, y, x + 14, y + 12, hov ? 0xFF555566 : 0xFF303038);
        PvDraw.centeredText(g, font, symbol, x + 7, y + 2, 0xFFFFFFFF, true);
    }

    @Override
    public boolean mouseClicked(int mouseX, int mouseY, int button, int guiLeft, int guiTop) {
        for (int i = 0; i < CATEGORIES.size(); i++) {
            int col = i % 3;
            int row = i / 3;
            int bx = guiLeft + 18 + col * 24;
            int by = guiTop + 30 + row * 24;
            if (mouseX >= bx && mouseX < bx + 20 && mouseY >= by && mouseY < by + 20) {
                selectedCategoryIdx = i;
                currentPage = 0;
                return true;
            }
        }
        // Prev / Next page buttons
        if (mouseX >= guiLeft + 318 && mouseX < guiLeft + 332 && mouseY >= guiTop + 12 && mouseY < guiTop + 24) {
            currentPage = Math.max(0, currentPage - 1);
            return true;
        }
        if (mouseX >= guiLeft + 398 && mouseX < guiLeft + 412 && mouseY >= guiTop + 12 && mouseY < guiTop + 24) {
            currentPage++;
            return true;
        }
        return false;
    }

    @Override
    public void resetCache() {
        currentPage = 0;
    }
}
