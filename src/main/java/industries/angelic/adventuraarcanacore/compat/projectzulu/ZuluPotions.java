package industries.angelic.adventuraarcanacore.compat.projectzulu;

import java.util.List;

import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

import cpw.mods.fml.common.registry.GameRegistry;

/** Project Zulu 1.4b4 stores the family in the low four bits, below tier, power, duration and splash. */
public final class ZuluPotions {

    private static final int FIRE_RESISTANCE = 6, NIGHT_VISION = 7;
    private static final int JUMP = 6, WATER_BREATHING = 10;
    private static final int SPLASH = 0x4000;

    private ZuluPotions() {}

    public static Item vanillaCopies() {
        return GameRegistry.findItem("ProjectZulu|Core", "PZVanillaPotion");
    }

    static Item custom() {
        return GameRegistry.findItem("ProjectZulu|Core", "PZCustomPotion");
    }

    public static boolean duplicate(ItemStack stack) {
        if (stack == null || stack.getItem() == null) return false;
        if (stack.getItem() == vanillaCopies()) return true;
        return stack.getItem() == custom() && duplicateCustom(stack.getItemDamage(), hasLeaping());
    }

    static boolean duplicateCustom(int damage, boolean leaping) {
        int family = damage & 15;
        return family == WATER_BREATHING || family == JUMP && leaping;
    }

    // Et Futurum adds Leaping to the vanilla bottle when rabbit feet are enabled.
    static boolean hasLeaping() {
        List<PotionEffect> effects = Items.potionitem.getEffects(8203);
        return effects != null && effects.size() == 1
            && effects.get(0)
                .getPotionID() == Potion.jump.id;
    }

    /**
     * Give Zulu's recipe lookup a temporary base bottle. The actual stack stays vanilla until a successful
     * conversion to Blindness, Incendiary or Slow Fall. Never interpret vanilla damage as Zulu upgrades.
     */
    public static ItemStack brewingInput(ItemStack stack) {
        if (stack == null || stack.getItem() != Items.potionitem || stack.hasTagCompound()) return stack;
        List<PotionEffect> effects = Items.potionitem.getEffects(stack);
        if (effects == null || effects.size() != 1) return stack;
        int effect = effects.get(0)
            .getPotionID();
        int splash = stack.getItemDamage() & SPLASH;
        if (effect == Potion.nightVision.id) return base(stack, vanillaCopies(), NIGHT_VISION | splash);
        if (effect == Potion.fireResistance.id) return base(stack, vanillaCopies(), FIRE_RESISTANCE | splash);
        if (effect == Potion.jump.id && hasLeaping()) return base(stack, custom(), JUMP | splash);
        return stack;
    }

    private static ItemStack base(ItemStack original, Item item, int damage) {
        return item == null ? original : new ItemStack(item, 1, damage);
    }
}
