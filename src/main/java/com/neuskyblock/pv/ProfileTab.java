package com.neuskyblock.pv;

import com.neuskyblock.pv.page.*;
import com.neuskyblock.pv.render.PvTextures;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.function.Function;

public enum ProfileTab {
    BASIC("§9Skills", Items.PAPER, PvTextures.BASIC, BasicPage::new),
    DUNGEON("§eDungeoneering", Items.DEAD_BUSH, PvTextures.DUNGEON, DungeonPage::new),
    EXTRA("§7Profile Stats", Items.BOOK, PvTextures.EXTRA, ExtraPage::new),
    INVENTORIES("§bStorage", Items.ENDER_CHEST, PvTextures.INVS, InventoriesPage::new),
    COLLECTIONS("§6Collections", Items.PAINTING, PvTextures.COLS, CollectionsPage::new),
    PETS("§aPets", Items.BONE, PvTextures.PETS, PetsPage::new),
    MINING("§5Heart of the Mountain", Items.IRON_PICKAXE, PvTextures.MINING, MiningPage::new),
    BINGO("§eBingo", Items.FILLED_MAP, PvTextures.BINGO_TAB, BingoPage::new),
    TROPHY_FISH("§3Trophy Fish", Items.FISHING_ROD, PvTextures.TROPHY_FISH, TrophyFishPage::new),
    BESTIARY("§cBestiary", Items.IRON_SWORD, PvTextures.BESTIARY, BestiaryPage::new),
    CRIMSON_ISLE("§4Crimson Isle", Items.NETHERRACK, PvTextures.CRIMSON_ISLE, CrimsonIslePage::new),
    MUSEUM("§6Museum", Items.LEATHER_CHESTPLATE, PvTextures.MUSEUM, MuseumPage::new),
    RIFT("§5Rift", Items.ENDER_EYE, PvTextures.RIFT, RiftPage::new),
    GARDEN("§2Garden", Items.GRASS_BLOCK, PvTextures.GARDEN, GardenPage::new);

    public final String title;
    public final Item iconItem;
    public final Identifier backgroundTexture;
    private final Function<GuiProfileViewer, GuiProfileViewerPage> factory;

    ProfileTab(String title, Item iconItem, Identifier backgroundTexture, Function<GuiProfileViewer, GuiProfileViewerPage> factory) {
        this.title = title;
        this.iconItem = iconItem;
        this.backgroundTexture = backgroundTexture;
        this.factory = factory;
    }

    public ItemStack createIcon() {
        return new ItemStack(iconItem);
    }

    public GuiProfileViewerPage createPage(GuiProfileViewer viewer) {
        return factory.apply(viewer);
    }
}
