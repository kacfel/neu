package com.neuskyblock.data.decode;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.neuskyblock.data.model.PvItem;
import com.neuskyblock.data.model.StatsCalculator;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.component.ItemLore;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Locale;

public final class ItemDecoder {
    private ItemDecoder() {}

    public static List<PvItem> decodeSkyCryptItemList(JsonElement element) {
        List<PvItem> result = new ArrayList<>();
        if (element == null || !element.isJsonArray()) {
            return result;
        }
        for (JsonElement entry : element.getAsJsonArray()) {
            if (entry == null || !entry.isJsonObject()) {
                result.add(PvItem.empty());
                continue;
            }
            result.add(decodeSkyCryptItem(entry.getAsJsonObject()));
        }
        return result;
    }

    public static PvItem decodeSkyCryptItem(JsonObject obj) {
        if (obj == null || obj.entrySet().isEmpty()) {
            return PvItem.empty();
        }
        int id = getInt(obj, "id", 0);
        int damage = getInt(obj, "Damage", 0);
        int count = Math.max(1, getInt(obj, "Count", getInt(obj, "count", 1)));
        String displayNameRaw = getString(obj, "display_name", "");
        String rarity = getString(obj, "rarity", "COMMON").toUpperCase(Locale.ROOT);
        String texturePath = getString(obj, "texture_path", "");

        JsonObject tag = obj.has("tag") && obj.get("tag").isJsonObject() ? obj.getAsJsonObject("tag") : null;
        JsonObject display = tag != null && tag.has("display") && tag.get("display").isJsonObject()
                ? tag.getAsJsonObject("display") : null;
        JsonObject extra = tag != null && tag.has("ExtraAttributes") && tag.get("ExtraAttributes").isJsonObject()
                ? tag.getAsJsonObject("ExtraAttributes") : null;

        if (displayNameRaw.isEmpty() && display != null) {
            displayNameRaw = getString(display, "Name", "");
        }
        if (id == 0 && displayNameRaw.isEmpty()) {
            return PvItem.empty();
        }

        String skyblockId = extra != null ? getString(extra, "id", "") : "";
        List<String> loreStrings = new ArrayList<>();
        if (display != null && display.has("Lore") && display.get("Lore").isJsonArray()) {
            for (JsonElement line : display.getAsJsonArray("Lore")) {
                if (line.isJsonPrimitive()) loreStrings.add(line.getAsString());
            }
        } else if (obj.has("lore") && obj.get("lore").isJsonArray()) {
            for (JsonElement line : obj.getAsJsonArray("lore")) {
                if (line.isJsonPrimitive()) loreStrings.add(line.getAsString());
            }
        }

        if ("COMMON".equals(rarity) && !loreStrings.isEmpty()) {
            rarity = detectRarityFromLore(loreStrings);
        }

        Component displayName = LegacyTextParser.parse(displayNameRaw.isEmpty() ? skyblockId : displayNameRaw);
        List<Component> loreComponents = LegacyTextParser.parseLines(loreStrings);
        List<Component> tooltip = new ArrayList<>(loreComponents.size() + 1);
        tooltip.add(displayName);
        tooltip.addAll(loreComponents);

        String skullBase64 = extractSkullBase64FromJson(tag);
        ItemStack stack;
        if (skullBase64 != null && !skullBase64.isBlank()) {
            stack = SkullFactory.fromBase64(skullBase64, displayName, loreComponents);
        } else if (id == 397 && damage == 3 && !texturePath.isBlank()) {
            String hash = extractHashFromTexturePath(texturePath);
            stack = SkullFactory.fromTextureUrl(hash, displayName, loreComponents);
        } else {
            Item item = LegacyItemMapper.resolve(id, damage);
            stack = new ItemStack(item, Math.min(count, 64));
            stack.set(DataComponents.CUSTOM_NAME, displayName);
            if (!loreComponents.isEmpty()) {
                stack.set(DataComponents.LORE, new ItemLore(loreComponents));
            }
        }

        if (display != null && display.has("color") && display.get("color").isJsonPrimitive()) {
            int rgb = display.get("color").getAsInt();
            stack.set(DataComponents.DYED_COLOR, new DyedItemColor(rgb));
        }

        boolean glint = (tag != null && tag.has("ench"))
                || (extra != null && extra.has("enchantments"));
        if (glint) {
            stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        }

        String overlay = count > 1 ? String.valueOf(count) : "";
        return new PvItem(stack, displayName, tooltip, skyblockId, rarity, StatsCalculator.rarityColor(rarity), count, overlay);
    }

    public static List<PvItem> decodeBase64NbtInventory(String base64) {
        List<PvItem> items = new ArrayList<>();
        if (base64 == null || base64.isBlank()) {
            return items;
        }
        try {
            byte[] decoded = Base64.getDecoder().decode(base64);
            CompoundTag root = NbtIo.readCompressed(new ByteArrayInputStream(decoded), NbtAccounter.unlimitedHeap());
            ListTag list = root.getListOrEmpty("i");
            for (int i = 0; i < list.size(); i++) {
                CompoundTag itemTag = list.getCompoundOrEmpty(i);
                if (itemTag.isEmpty() || !itemTag.contains("id")) {
                    items.add(PvItem.empty());
                    continue;
                }
                int id = itemTag.getShortOr("id", (short) 0);
                int damage = itemTag.getShortOr("Damage", (short) 0);
                int count = Math.max(1, itemTag.getByteOr("Count", (byte) 1));
                CompoundTag tag = itemTag.getCompoundOrEmpty("tag");
                CompoundTag display = tag.getCompoundOrEmpty("display");
                CompoundTag extra = tag.getCompoundOrEmpty("ExtraAttributes");

                String nameRaw = display.getStringOr("Name", "");
                String sbId = extra.getStringOr("id", "");
                List<String> loreStrings = new ArrayList<>();
                ListTag loreTag = display.getListOrEmpty("Lore");
                for (int l = 0; l < loreTag.size(); l++) {
                    loreStrings.add(loreTag.getStringOr(l, ""));
                }

                String rarity = detectRarityFromLore(loreStrings);
                Component displayName = LegacyTextParser.parse(nameRaw.isEmpty() ? sbId : nameRaw);
                List<Component> loreComponents = LegacyTextParser.parseLines(loreStrings);
                List<Component> tooltip = new ArrayList<>(loreComponents.size() + 1);
                tooltip.add(displayName);
                tooltip.addAll(loreComponents);

                String skullBase64 = extractSkullBase64FromNbt(tag);
                ItemStack stack;
                if (skullBase64 != null && !skullBase64.isBlank()) {
                    stack = SkullFactory.fromBase64(skullBase64, displayName, loreComponents);
                } else {
                    Item item = LegacyItemMapper.resolve(id, damage);
                    stack = new ItemStack(item, Math.min(count, 64));
                    stack.set(DataComponents.CUSTOM_NAME, displayName);
                    if (!loreComponents.isEmpty()) {
                        stack.set(DataComponents.LORE, new ItemLore(loreComponents));
                    }
                }

                if (display.contains("color")) {
                    stack.set(DataComponents.DYED_COLOR, new DyedItemColor(display.getIntOr("color", 0xA06540)));
                }
                if (tag.contains("ench") || extra.contains("enchantments")) {
                    stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
                }

                String overlay = count > 1 ? String.valueOf(count) : "";
                items.add(new PvItem(stack, displayName, tooltip, sbId, rarity, StatsCalculator.rarityColor(rarity), count, overlay));
            }
        } catch (Exception ignored) {
            return items;
        }
        return items;
    }

    private static String extractSkullBase64FromJson(JsonObject tag) {
        if (tag == null || !tag.has("SkullOwner") || !tag.get("SkullOwner").isJsonObject()) return null;
        JsonObject owner = tag.getAsJsonObject("SkullOwner");
        if (!owner.has("Properties") || !owner.get("Properties").isJsonObject()) return null;
        JsonObject props = owner.getAsJsonObject("Properties");
        if (!props.has("textures") || !props.get("textures").isJsonArray()) return null;
        JsonArray textures = props.getAsJsonArray("textures");
        if (textures.isEmpty() || !textures.get(0).isJsonObject()) return null;
        return getString(textures.get(0).getAsJsonObject(), "Value", null);
    }

    private static String extractSkullBase64FromNbt(CompoundTag tag) {
        if (!tag.contains("SkullOwner")) return null;
        CompoundTag owner = tag.getCompoundOrEmpty("SkullOwner");
        CompoundTag props = owner.getCompoundOrEmpty("Properties");
        ListTag textures = props.getListOrEmpty("textures");
        if (textures.isEmpty()) return null;
        return textures.getCompoundOrEmpty(0).getStringOr("Value", "");
    }

    private static String extractHashFromTexturePath(String texturePath) {
        int idx = texturePath.lastIndexOf('/');
        return idx >= 0 && idx + 1 < texturePath.length() ? texturePath.substring(idx + 1) : texturePath;
    }

    private static String detectRarityFromLore(List<String> lore) {
        for (int i = lore.size() - 1; i >= 0; i--) {
            String clean = LegacyTextParser.strip(lore.get(i)).toUpperCase(Locale.ROOT);
            if (clean.contains("VERY SPECIAL")) return "VERY_SPECIAL";
            if (clean.contains("DIVINE")) return "DIVINE";
            if (clean.contains("MYTHIC")) return "MYTHIC";
            if (clean.contains("LEGENDARY")) return "LEGENDARY";
            if (clean.contains("EPIC")) return "EPIC";
            if (clean.contains("RARE")) return "RARE";
            if (clean.contains("UNCOMMON")) return "UNCOMMON";
            if (clean.contains("SPECIAL")) return "SPECIAL";
            if (clean.contains("COMMON")) return "COMMON";
        }
        return "COMMON";
    }

    private static int getInt(JsonObject obj, String key, int def) {
        if (obj.has(key) && obj.get(key).isJsonPrimitive()) {
            try { return obj.get(key).getAsInt(); } catch (Exception ignored) {}
        }
        return def;
    }

    private static String getString(JsonObject obj, String key, String def) {
        if (obj.has(key) && obj.get(key).isJsonPrimitive()) {
            return obj.get(key).getAsString();
        }
        return def;
    }
}
