package com.neuskyblock.pv.render;

import com.neuskyblock.data.decode.SkullFactory;
import com.neuskyblock.data.model.ProfileBundle;
import com.neuskyblock.data.model.PvItem;
import com.neuskyblock.data.model.SkyBlockProfile;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Renders the player showcase box inside BasicPage (x=guiLeft+23, y=guiTop+44, w=81, h=108):
 * player skin head (via ResolvableProfile) + equipped armor & held weapon slots with hover tooltips.
 */
public final class PvPlayerPreview {
    private ItemStack cachedHead = ItemStack.EMPTY;
    private String cachedKey = "";

    public PvItem render(
            GuiGraphicsExtractor g,
            Font font,
            ProfileBundle bundle,
            SkyBlockProfile profile,
            int boxX,
            int boxY,
            int boxW,
            int boxH,
            int mouseX,
            int mouseY
    ) {
        // Subtle gradient backdrop inside the 81x108 player viewport (matches NEU Panorama frame)
        g.fill(boxX + 1, boxY + 1, boxX + boxW - 1, boxY + boxH / 2, 0xFF1F2B38);
        g.fill(boxX + 1, boxY + boxH / 2, boxX + boxW - 1, boxY + boxH - 1, 0xFF141B24);

        String key = bundle.uuid() + ":" + bundle.skinTextureBase64();
        if (!key.equals(cachedKey)) {
            cachedKey = key;
            cachedHead = SkullFactory.fromBase64(bundle.skinTextureBase64(), Component.literal(bundle.username()), List.of());
        }

        PvItem hoveredItem = null;

        // Player skull emblem at top-center of showcase
        int headX = boxX + (boxW - 16) / 2;
        int headY = boxY + 8;
        PvDraw.slotBackground(g, headX - 1, headY - 1, 0x55FFFF, false);
        PvDraw.itemWithOverlay(g, font, cachedHead, headX, headY, "");

        // Equipped Armor column (left) & Equipment column (right) inside showcase
        List<PvItem> armor = profile.getInventory("armor");
        List<PvItem> equipment = profile.getInventory("equipment");

        int leftColX = boxX + 8;
        int rightColX = boxX + boxW - 26;
        int startY = boxY + 30;

        for (int i = 0; i < 4; i++) {
            int sy = startY + i * 19;
            PvItem armorPiece = i < armor.size() ? armor.get(armor.size() - 1 - i) : PvItem.empty();
            boolean hovLeft = mouseX >= leftColX && mouseX < leftColX + 18 && mouseY >= sy && mouseY < sy + 18;
            PvDraw.slotBackground(g, leftColX, sy, armorPiece.rarityColorRgb(), hovLeft);
            if (!armorPiece.isEmpty()) {
                PvDraw.itemWithOverlay(g, font, armorPiece.stack(), leftColX + 1, sy + 1, "");
                if (hovLeft) hoveredItem = armorPiece;
            }

            PvItem eqPiece = i < equipment.size() ? equipment.get(i) : PvItem.empty();
            boolean hovRight = mouseX >= rightColX && mouseX < rightColX + 18 && mouseY >= sy && mouseY < sy + 18;
            PvDraw.slotBackground(g, rightColX, sy, eqPiece.rarityColorRgb(), hovRight);
            if (!eqPiece.isEmpty()) {
                PvDraw.itemWithOverlay(g, font, eqPiece.stack(), rightColX + 1, sy + 1, "");
                if (hovRight) hoveredItem = eqPiece;
            }
        }

        // Primary hotbar weapon in center
        List<PvItem> inv = profile.getInventory("inventory");
        PvItem mainHand = !inv.isEmpty() ? inv.getFirst() : PvItem.empty();
        int weaponX = boxX + (boxW - 18) / 2;
        int weaponY = boxY + 58;
        boolean hovWeapon = mouseX >= weaponX && mouseX < weaponX + 18 && mouseY >= weaponY && mouseY < weaponY + 18;
        PvDraw.slotBackground(g, weaponX, weaponY, mainHand.rarityColorRgb(), hovWeapon);
        if (!mainHand.isEmpty()) {
            PvDraw.itemWithOverlay(g, font, mainHand.stack(), weaponX + 1, weaponY + 1, "");
            if (hovWeapon) hoveredItem = mainHand;
        }

        return hoveredItem;
    }
}
