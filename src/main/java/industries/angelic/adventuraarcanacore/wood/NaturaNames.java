package industries.angelic.adventuraarcanacore.wood;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

import cpw.mods.fml.common.registry.GameRegistry;

public final class NaturaNames {

    // Natura uses the same metadata as its planks, including the three transferred wood families.
    private static final String[] SPECIES = { "eucalyptus", "sakura", "ghostwood", "redwood", "bloodwood", "hopseed",
        "maple", "silverbell", "amaranth", "tigerwood", "willow", "shadowwood", "fusewood" };
    private static Item stick, shelf;

    private NaturaNames() {}

    static void install() {
        stick = GameRegistry.findItem("Natura", "natura.stick");
        shelf = GameRegistry.findItem("Natura", "Natura.bookshelf");
        for (WoodCatalog.Entry wood : WoodCatalog.entries()) {
            if (wood.plank() == null) continue;
            for (int i = 0; i < SPECIES.length; i++) {
                if (!wood.key()
                    .equals(SPECIES[i])) continue;
                if (stick != null) WoodTab.add(wood, new ItemStack(stick, 1, i));
                if (shelf != null) WoodTab.add(wood, new ItemStack(shelf, 1, i));
            }
        }
    }

    public static String display(ItemStack stack) {
        Item item = stack.getItem();
        if (item == null || item != stick && item != shelf) return null;
        int meta = stack.getItemDamage();
        if (meta < 0 || meta >= SPECIES.length || stack.hasDisplayName()) return null;
        String type = item == stick ? "item.adventuraarcanacore.wood_stick.name"
            : "tile.adventuraarcanacore.wood_bookshelf.name";
        return StatCollector.translateToLocalFormatted(
            type,
            StatCollector.translateToLocal("adventuraarcanacore.wood." + SPECIES[meta]));
    }
}
