package industries.angelic.adventuraarcanacore.food;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import cpw.mods.fml.common.registry.GameRegistry;

/** Keep raw, cooked and salted calamari distinct. Pam's fish dishes use the list tags. */
public final class PamMeats {

    // HarvestCraft can register its fish table before SaltyMod registers its items.
    private static ItemStack fishingCatch;

    private PamMeats() {}

    public static ItemStack fishing(ItemStack stack) {
        if (stack == null
            || !"harvestcraft:calamarirawItem".equals(Item.itemRegistry.getNameForObject(stack.getItem())))
            return stack;
        Item item = GameRegistry.findItem("saltymod", "calamari");
        if (item != null) return new ItemStack(item, stack.stackSize, 0);
        fishingCatch = stack;
        return stack;
    }

    public static void register() {
        Item calamari = GameRegistry.findItem("saltymod", "calamari");
        if (fishingCatch != null) {
            if (calamari != null) {
                fishingCatch.func_150996_a(calamari);
                fishingCatch.setItemDamage(0);
            }
            fishingCatch = null;
        }
        if (calamari == null) return;
        registerFish("listAllfishraw", calamari, 0);
        registerFish("listAllfishcooked", calamari, 1);
    }

    private static void registerFish(String tag, Item item, int meta) {
        ItemStack stack = new ItemStack(item, 1, meta);
        for (ItemStack existing : OreDictionary.getOres(tag)) {
            if (OreDictionary.itemMatches(existing, stack, false)) return;
        }
        OreDictionary.registerOre(tag, stack);
    }

    public static ItemStack trap(ItemStack original) {
        if (original == null || original.getItem() != GameRegistry.findItem("harvestcraft", "muttonrawItem"))
            return original;
        Item item = GameRegistry.findItem("etfuturum", "mutton_raw");
        return item == null ? original : new ItemStack(item, original.stackSize, 0);
    }
}
