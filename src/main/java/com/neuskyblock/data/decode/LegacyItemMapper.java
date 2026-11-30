package com.neuskyblock.data.decode;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public final class LegacyItemMapper {
    private static final Map<Integer, Item> ID_MAP = new HashMap<>();

    static {
        ID_MAP.put(1, Items.STONE);
        ID_MAP.put(2, Items.GRASS_BLOCK);
        ID_MAP.put(3, Items.DIRT);
        ID_MAP.put(4, Items.COBBLESTONE);
        ID_MAP.put(5, Items.OAK_PLANKS);
        ID_MAP.put(6, Items.OAK_SAPLING);
        ID_MAP.put(7, Items.BEDROCK);
        ID_MAP.put(12, Items.SAND);
        ID_MAP.put(13, Items.GRAVEL);
        ID_MAP.put(14, Items.GOLD_ORE);
        ID_MAP.put(15, Items.IRON_ORE);
        ID_MAP.put(16, Items.COAL_ORE);
        ID_MAP.put(17, Items.OAK_LOG);
        ID_MAP.put(19, Items.SPONGE);
        ID_MAP.put(20, Items.GLASS);
        ID_MAP.put(21, Items.LAPIS_ORE);
        ID_MAP.put(22, Items.LAPIS_BLOCK);
        ID_MAP.put(32, Items.DEAD_BUSH);
        ID_MAP.put(35, Items.WHITE_WOOL);
        ID_MAP.put(37, Items.DANDELION);
        ID_MAP.put(38, Items.POPPY);
        ID_MAP.put(39, Items.BROWN_MUSHROOM);
        ID_MAP.put(40, Items.RED_MUSHROOM);
        ID_MAP.put(41, Items.GOLD_BLOCK);
        ID_MAP.put(42, Items.IRON_BLOCK);
        ID_MAP.put(46, Items.TNT);
        ID_MAP.put(47, Items.BOOKSHELF);
        ID_MAP.put(49, Items.OBSIDIAN);
        ID_MAP.put(50, Items.TORCH);
        ID_MAP.put(54, Items.CHEST);
        ID_MAP.put(56, Items.DIAMOND_ORE);
        ID_MAP.put(57, Items.DIAMOND_BLOCK);
        ID_MAP.put(58, Items.CRAFTING_TABLE);
        ID_MAP.put(61, Items.FURNACE);
        ID_MAP.put(73, Items.REDSTONE_ORE);
        ID_MAP.put(79, Items.ICE);
        ID_MAP.put(80, Items.SNOW_BLOCK);
        ID_MAP.put(81, Items.CACTUS);
        ID_MAP.put(82, Items.CLAY);
        ID_MAP.put(86, Items.PUMPKIN);
        ID_MAP.put(87, Items.NETHERRACK);
        ID_MAP.put(88, Items.SOUL_SAND);
        ID_MAP.put(89, Items.GLOWSTONE);
        ID_MAP.put(95, Items.WHITE_STAINED_GLASS);
        ID_MAP.put(103, Items.MELON);
        ID_MAP.put(116, Items.ENCHANTING_TABLE);
        ID_MAP.put(121, Items.END_STONE);
        ID_MAP.put(122, Items.DRAGON_EGG);
        ID_MAP.put(129, Items.EMERALD_ORE);
        ID_MAP.put(130, Items.ENDER_CHEST);
        ID_MAP.put(133, Items.EMERALD_BLOCK);
        ID_MAP.put(138, Items.BEACON);
        ID_MAP.put(145, Items.ANVIL);
        ID_MAP.put(152, Items.REDSTONE_BLOCK);
        ID_MAP.put(153, Items.NETHER_QUARTZ_ORE);
        ID_MAP.put(155, Items.QUARTZ_BLOCK);
        ID_MAP.put(160, Items.GRAY_STAINED_GLASS_PANE);
        ID_MAP.put(165, Items.SLIME_BLOCK);
        ID_MAP.put(166, Items.BARRIER);
        ID_MAP.put(168, Items.PRISMARINE);
        ID_MAP.put(169, Items.SEA_LANTERN);
        ID_MAP.put(170, Items.HAY_BLOCK);
        ID_MAP.put(173, Items.COAL_BLOCK);
        ID_MAP.put(174, Items.PACKED_ICE);
        ID_MAP.put(256, Items.IRON_SHOVEL);
        ID_MAP.put(257, Items.IRON_PICKAXE);
        ID_MAP.put(258, Items.IRON_AXE);
        ID_MAP.put(259, Items.FLINT_AND_STEEL);
        ID_MAP.put(260, Items.APPLE);
        ID_MAP.put(261, Items.BOW);
        ID_MAP.put(262, Items.ARROW);
        ID_MAP.put(263, Items.COAL);
        ID_MAP.put(264, Items.DIAMOND);
        ID_MAP.put(265, Items.IRON_INGOT);
        ID_MAP.put(266, Items.GOLD_INGOT);
        ID_MAP.put(267, Items.IRON_SWORD);
        ID_MAP.put(268, Items.WOODEN_SWORD);
        ID_MAP.put(269, Items.WOODEN_SHOVEL);
        ID_MAP.put(270, Items.WOODEN_PICKAXE);
        ID_MAP.put(271, Items.WOODEN_AXE);
        ID_MAP.put(272, Items.STONE_SWORD);
        ID_MAP.put(273, Items.STONE_SHOVEL);
        ID_MAP.put(274, Items.STONE_PICKAXE);
        ID_MAP.put(275, Items.STONE_AXE);
        ID_MAP.put(276, Items.DIAMOND_SWORD);
        ID_MAP.put(277, Items.DIAMOND_SHOVEL);
        ID_MAP.put(278, Items.DIAMOND_PICKAXE);
        ID_MAP.put(279, Items.DIAMOND_AXE);
        ID_MAP.put(280, Items.STICK);
        ID_MAP.put(283, Items.GOLDEN_SWORD);
        ID_MAP.put(284, Items.GOLDEN_SHOVEL);
        ID_MAP.put(285, Items.GOLDEN_PICKAXE);
        ID_MAP.put(286, Items.GOLDEN_AXE);
        ID_MAP.put(287, Items.STRING);
        ID_MAP.put(288, Items.FEATHER);
        ID_MAP.put(289, Items.GUNPOWDER);
        ID_MAP.put(290, Items.WOODEN_HOE);
        ID_MAP.put(291, Items.STONE_HOE);
        ID_MAP.put(292, Items.IRON_HOE);
        ID_MAP.put(293, Items.DIAMOND_HOE);
        ID_MAP.put(294, Items.GOLDEN_HOE);
        ID_MAP.put(295, Items.WHEAT_SEEDS);
        ID_MAP.put(296, Items.WHEAT);
        ID_MAP.put(297, Items.BREAD);
        ID_MAP.put(298, Items.LEATHER_HELMET);
        ID_MAP.put(299, Items.LEATHER_CHESTPLATE);
        ID_MAP.put(300, Items.LEATHER_LEGGINGS);
        ID_MAP.put(301, Items.LEATHER_BOOTS);
        ID_MAP.put(302, Items.CHAINMAIL_HELMET);
        ID_MAP.put(303, Items.CHAINMAIL_CHESTPLATE);
        ID_MAP.put(304, Items.CHAINMAIL_LEGGINGS);
        ID_MAP.put(305, Items.CHAINMAIL_BOOTS);
        ID_MAP.put(306, Items.IRON_HELMET);
        ID_MAP.put(307, Items.IRON_CHESTPLATE);
        ID_MAP.put(308, Items.IRON_LEGGINGS);
        ID_MAP.put(309, Items.IRON_BOOTS);
        ID_MAP.put(310, Items.DIAMOND_HELMET);
        ID_MAP.put(311, Items.DIAMOND_CHESTPLATE);
        ID_MAP.put(312, Items.DIAMOND_LEGGINGS);
        ID_MAP.put(313, Items.DIAMOND_BOOTS);
        ID_MAP.put(314, Items.GOLDEN_HELMET);
        ID_MAP.put(315, Items.GOLDEN_CHESTPLATE);
        ID_MAP.put(316, Items.GOLDEN_LEGGINGS);
        ID_MAP.put(317, Items.GOLDEN_BOOTS);
        ID_MAP.put(318, Items.FLINT);
        ID_MAP.put(319, Items.PORKCHOP);
        ID_MAP.put(321, Items.PAINTING);
        ID_MAP.put(322, Items.GOLDEN_APPLE);
        ID_MAP.put(325, Items.BUCKET);
        ID_MAP.put(326, Items.WATER_BUCKET);
        ID_MAP.put(327, Items.LAVA_BUCKET);
        ID_MAP.put(331, Items.REDSTONE);
        ID_MAP.put(332, Items.SNOWBALL);
        ID_MAP.put(334, Items.LEATHER);
        ID_MAP.put(336, Items.BRICK);
        ID_MAP.put(337, Items.CLAY_BALL);
        ID_MAP.put(338, Items.SUGAR_CANE);
        ID_MAP.put(339, Items.PAPER);
        ID_MAP.put(340, Items.BOOK);
        ID_MAP.put(341, Items.SLIME_BALL);
        ID_MAP.put(344, Items.EGG);
        ID_MAP.put(345, Items.COMPASS);
        ID_MAP.put(346, Items.FISHING_ROD);
        ID_MAP.put(347, Items.CLOCK);
        ID_MAP.put(348, Items.GLOWSTONE_DUST);
        ID_MAP.put(349, Items.COD);
        ID_MAP.put(351, Items.INK_SAC);
        ID_MAP.put(352, Items.BONE);
        ID_MAP.put(353, Items.SUGAR);
        ID_MAP.put(354, Items.CAKE);
        ID_MAP.put(358, Items.FILLED_MAP);
        ID_MAP.put(359, Items.SHEARS);
        ID_MAP.put(360, Items.MELON_SLICE);
        ID_MAP.put(363, Items.BEEF);
        ID_MAP.put(365, Items.CHICKEN);
        ID_MAP.put(367, Items.ROTTEN_FLESH);
        ID_MAP.put(368, Items.ENDER_PEARL);
        ID_MAP.put(369, Items.BLAZE_ROD);
        ID_MAP.put(370, Items.GHAST_TEAR);
        ID_MAP.put(371, Items.GOLD_NUGGET);
        ID_MAP.put(372, Items.NETHER_WART);
        ID_MAP.put(373, Items.POTION);
        ID_MAP.put(374, Items.GLASS_BOTTLE);
        ID_MAP.put(375, Items.SPIDER_EYE);
        ID_MAP.put(376, Items.FERMENTED_SPIDER_EYE);
        ID_MAP.put(377, Items.BLAZE_POWDER);
        ID_MAP.put(378, Items.MAGMA_CREAM);
        ID_MAP.put(379, Items.BREWING_STAND);
        ID_MAP.put(381, Items.ENDER_EYE);
        ID_MAP.put(384, Items.EXPERIENCE_BOTTLE);
        ID_MAP.put(385, Items.FIRE_CHARGE);
        ID_MAP.put(388, Items.EMERALD);
        ID_MAP.put(391, Items.CARROT);
        ID_MAP.put(392, Items.POTATO);
        ID_MAP.put(395, Items.MAP);
        ID_MAP.put(396, Items.GOLDEN_CARROT);
        ID_MAP.put(397, Items.PLAYER_HEAD);
        ID_MAP.put(399, Items.NETHER_STAR);
        ID_MAP.put(402, Items.FIREWORK_STAR);
        ID_MAP.put(403, Items.ENCHANTED_BOOK);
        ID_MAP.put(406, Items.QUARTZ);
        ID_MAP.put(409, Items.PRISMARINE_SHARD);
        ID_MAP.put(410, Items.PRISMARINE_CRYSTALS);
        ID_MAP.put(411, Items.RABBIT);
        ID_MAP.put(414, Items.RABBIT_FOOT);
        ID_MAP.put(415, Items.RABBIT_HIDE);
        ID_MAP.put(417, Items.IRON_HORSE_ARMOR);
        ID_MAP.put(418, Items.GOLDEN_HORSE_ARMOR);
        ID_MAP.put(419, Items.DIAMOND_HORSE_ARMOR);
        ID_MAP.put(420, Items.LEAD);
        ID_MAP.put(421, Items.NAME_TAG);
        ID_MAP.put(423, Items.MUTTON);
        ID_MAP.put(425, Items.WHITE_BANNER);
    }

    private LegacyItemMapper() {}

    public static Item resolve(int legacyId, int damage) {
        if (legacyId == 351) {
            return switch (damage) {
                case 1 -> Items.RED_DYE;
                case 2 -> Items.GREEN_DYE;
                case 3 -> Items.COCOA_BEANS;
                case 4 -> Items.LAPIS_LAZULI;
                case 5 -> Items.PURPLE_DYE;
                case 6 -> Items.CYAN_DYE;
                case 7 -> Items.LIGHT_GRAY_DYE;
                case 8 -> Items.GRAY_DYE;
                case 9 -> Items.PINK_DYE;
                case 10 -> Items.LIME_DYE;
                case 11 -> Items.YELLOW_DYE;
                case 12 -> Items.LIGHT_BLUE_DYE;
                case 13 -> Items.MAGENTA_DYE;
                case 14 -> Items.ORANGE_DYE;
                case 15 -> Items.BONE_MEAL;
                default -> Items.INK_SAC;
            };
        }
        if (legacyId == 349) {
            return switch (damage) {
                case 1 -> Items.SALMON;
                case 2 -> Items.TROPICAL_FISH;
                case 3 -> Items.PUFFERFISH;
                default -> Items.COD;
            };
        }
        if (legacyId == 397) {
            return switch (damage) {
                case 0 -> Items.SKELETON_SKULL;
                case 1 -> Items.WITHER_SKELETON_SKULL;
                case 2 -> Items.ZOMBIE_HEAD;
                case 4 -> Items.CREEPER_HEAD;
                default -> Items.PLAYER_HEAD;
            };
        }
        return ID_MAP.getOrDefault(legacyId, Items.PAPER);
    }

    public static Item resolveByName(String mcId) {
        if (mcId == null || mcId.isBlank()) {
            return Items.PAPER;
        }
        String normalized = mcId.toLowerCase(Locale.ROOT).replace("minecraft:", "");
        Item item = BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace(normalized));
        return item == Items.AIR ? Items.PAPER : item;
    }
}
