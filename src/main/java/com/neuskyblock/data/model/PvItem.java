package com.neuskyblock.data.model;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public record PvItem(
        ItemStack stack,
        Component displayName,
        List<Component> tooltipLines,
        String skyblockId,
        String rarity,
        int rarityColorRgb,
        int count,
        String overlayText
) {
    public boolean isEmpty() {
        return stack == null || stack.isEmpty();
    }

    public static PvItem empty() {
        return new PvItem(ItemStack.EMPTY, Component.empty(), List.of(), "", "COMMON", 0xFFFFFF, 0, "");
    }
}
