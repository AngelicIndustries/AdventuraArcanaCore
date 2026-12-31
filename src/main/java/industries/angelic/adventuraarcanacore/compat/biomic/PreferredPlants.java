package industries.angelic.adventuraarcanacore.compat.biomic;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;

/** Translate the blocks written by generators. These metadata values can differ from the harvested items. */
final class PreferredPlants {

    private PreferredPlants() {}

    static void register() {
        // SaltyMod drops plain alliums after harvesting the onion. Never turn the spent flowers back into bulbs.
        replace("minecraft:red_flower", 2, "saltymod:salt_flower_d", 4);
        replace("BiomesOPlenty:flowers2", 8, "etfuturum:rose", 0);
        replace("etfuturum:lily_of_the_valley", 0, "BiomesOPlenty:flowers2", 1);
        replace("plantmegapack:forestLilyoftheValley", 0, "BiomesOPlenty:flowers2", 1);
        replace("plantmegapack:flowerViolet", 0, "BiomesOPlenty:flowers", 8);
        replace("plantmegapack:flowerDandelion", 0, "minecraft:yellow_flower", 0);
        replace("plantmegapack:shrubLavender", 0, "BiomesOPlenty:flowers2", 3);
        replace("biomic:ru_flowers", 3, "plantmegapack:flowerLupine", 6);
        replace("BiomesOPlenty:flowers", 0, "biomic:clover", 0);
        replace("plantmegapack:groundcoverClover", 0, "biomic:clover", 0);
        // Biomic's flowerbeds pack facing and quantity into all four bits. PMP uses a single flower.
        for (int meta = 0; meta < 16; meta++) {
            replace("plantmegapack:cropWildRice", meta, "BiomesOPlenty:plants", 6);
            replace("biomic:ru_decor_clover", meta, "biomic:clover", meta);
            replace("biomic:ru_decor_purple_coneflower", meta, "plantmegapack:flowerPurpleConeflower", 0);
            replace("plantmegapack:vineSpanishMoss", meta, "biomic:spanish_moss", 1);
        }

        // BoP's cattail item is 7, but its generator writes a bottom and top separately.
        replace("BiomesOPlenty:plants", 10, "biomic:ru_decor_cattail", 0);
        replace("BiomesOPlenty:plants", 9, "biomic:ru_decor_cattail", 8);
        replace("BiomesOPlenty:foliage", 0, "biomic:ru_decor_duckweed", 0);
        // Kelp bottom, middle, tip and single. The last coral (15) is the unique glowing one.
        for (int meta = 8; meta <= 11; meta++) replace("BiomesOPlenty:coral1", meta, "biomic:kelp", meta < 10 ? 0 : 1);
        for (int meta = 12; meta <= 14; meta++) replace("BiomesOPlenty:coral1", meta, "biomic:port_coral", meta - 12);
    }

    private static void replace(String source, int metadata, String target, int targetMetadata) {
        Block from = Block.getBlockFromName(source);
        Block to = Block.getBlockFromName(target);
        if (from != null && from != Blocks.air && to != null && to != Blocks.air)
            GeneratedBlocks.register(from, metadata, to, targetMetadata);
    }
}
