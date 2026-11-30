package com.neuskyblock.data.decode;

import com.google.common.collect.ImmutableMultimap;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.ResolvableProfile;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

public final class SkullFactory {
    private SkullFactory() {}

    public static ItemStack fromBase64(String base64Texture, Component name, List<Component> lore) {
        ItemStack stack = new ItemStack(Items.PLAYER_HEAD);
        if (base64Texture != null && !base64Texture.isBlank()) {
            UUID deterministicUuid = UUID.nameUUIDFromBytes(base64Texture.getBytes(StandardCharsets.UTF_8));
            PropertyMap propertyMap = new PropertyMap(
                    ImmutableMultimap.of("textures", new Property("textures", base64Texture))
            );
            GameProfile profile = new GameProfile(deterministicUuid, "pv_head", propertyMap);
            stack.set(DataComponents.PROFILE, ResolvableProfile.createResolved(profile));
        }
        if (name != null) {
            stack.set(DataComponents.CUSTOM_NAME, name);
        }
        if (lore != null && !lore.isEmpty()) {
            stack.set(DataComponents.LORE, new ItemLore(lore));
        }
        return stack;
    }

    public static ItemStack fromTextureUrl(String url, Component name, List<Component> lore) {
        if (url == null || url.isBlank()) {
            return fromBase64(null, name, lore);
        }
        String fullUrl = url.startsWith("http") ? url : "https://textures.minecraft.net/texture/" + url;
        String json = "{\"textures\":{\"SKIN\":{\"url\":\"" + fullUrl + "\"}}}";
        String base64 = Base64.getEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8));
        return fromBase64(base64, name, lore);
    }
}
