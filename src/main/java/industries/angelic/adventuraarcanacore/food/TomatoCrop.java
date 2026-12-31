package industries.angelic.adventuraarcanacore.food;

import net.minecraft.block.Block;
import net.minecraft.item.Item;

import industries.angelic.adventuraarcanacore.mixins.early.minecraft.AccessorCropSeeds;
import industries.angelic.adventuraarcanacore.mixins.late.harvestcraft.AccessorPamSeedFood;

/** Plant Mega Pack grows the plant. HarvestCraft supplies both the fruit and the seeds. */
public final class TomatoCrop {

    private static Block plant;

    private TomatoCrop() {}

    public static void register() {
        Block tomato = PamFood.block("plantmegapack", "cropTomato");
        if (tomato == null) return;
        Item seeds = PamFood.seed("tomato");
        Item fruit = PamFood.produce("tomato");
        if (!(seeds instanceof AccessorCropSeeds) || !(fruit instanceof AccessorPamSeedFood)) return;
        // Keep each item's own planting rules, including HarvestCraft's option to plant the fruit.
        ((AccessorCropSeeds) seeds).adventuraarcanacore$setSeedCrop(tomato);
        ((AccessorPamSeedFood) fruit).adventuraarcanacore$setFoodCrop(tomato);
        plant = tomato;
    }

    public static Block plant() {
        return plant;
    }

    /** Same maturity distribution as other wild crops, with PMP's five growth stages. */
    public static int wildStage(double roll) {
        return roll < 0.55D ? 4 : roll < 0.7D ? 3 : roll < 0.85D ? 2 : roll < 0.93D ? 1 : 0;
    }
}
