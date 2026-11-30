package com.neuskyblock.pv.render;

import com.neuskyblock.NeuPvClient;
import net.minecraft.resources.Identifier;

public final class PvTextures {
    public static final Identifier BG = tex("pv_bg.png");
    public static final Identifier ELEMENTS = tex("pv_elements.png");
    public static final Identifier DROPDOWN = tex("pv_dropdown.png");

    public static final Identifier BASIC = tex("pv_basic.png");
    public static final Identifier DUNGEON = tex("pv_dung.png");
    public static final Identifier EXTRA = tex("pv_extra.png");
    public static final Identifier INVS = tex("pv_invs.png");
    public static final Identifier INVENTORIES_ATLAS = tex("pv_inventories.png");
    public static final Identifier COLS = tex("pv_cols.png");
    public static final Identifier PETS = tex("pv_pets.png");
    public static final Identifier MINING = tex("pv_mining.png");
    public static final Identifier MINING_HOTM = tex("pv_mining_hotm.png");
    public static final Identifier BINGO_TAB = tex("pv_bingo_tab.png");
    public static final Identifier TROPHY_FISH = tex("pv_trophy_fish_tab.png");
    public static final Identifier BESTIARY = tex("pv_bestiary_tab.png");
    public static final Identifier CRIMSON_ISLE = tex("pv_crimson_isle_page.png");
    public static final Identifier MUSEUM = tex("pv_museum.png");
    public static final Identifier RIFT = tex("pv_rift.png");
    public static final Identifier GARDEN = tex("pv_garden.png");

    public static final Identifier ICON_IRONMAN = tex("pv_ironman.png");
    public static final Identifier ICON_BINGO = tex("pv_bingo.png");
    public static final Identifier ICON_STRANDED = tex("pv_stranded.png");
    public static final Identifier ICON_UNKNOWN = tex("pv_unknown.png");

    private PvTextures() {}

    private static Identifier tex(String filename) {
        return Identifier.fromNamespaceAndPath(NeuPvClient.MOD_ID, "textures/gui/pv/" + filename);
    }

    public static Identifier gameModeIcon(String gameMode) {
        if (gameMode == null) return ICON_UNKNOWN;
        return switch (gameMode.toLowerCase(java.util.Locale.ROOT)) {
            case "ironman" -> ICON_IRONMAN;
            case "bingo" -> ICON_BINGO;
            case "island", "stranded" -> ICON_STRANDED;
            default -> ICON_UNKNOWN;
        };
    }
}
