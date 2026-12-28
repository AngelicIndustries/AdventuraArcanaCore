package industries.angelic.adventuraarcanacore.compat.projectzulu;

import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

/** The original Project Zulu sub-IDs and metadata still identify bottles in existing saves. */
public final class ZuluBrews {

    private static final int FAMILY = 15, STRONG = 0x40, LONG = 0x100, SPLASH = 0x4000;
    private static final int BUBBLING = 0, INCENDIARY = 1, SLOWFALL = 2, CURSE = 4, FATIGUE = 8, BLINDNESS = 11;

    private static final String[] NAMES = { "bubbling", "incendiary", "slowfall", "cleansing", "curse", "thorns",
        "leaping", "haste", "fatigue", "resistance", "waterBreathing", "blindness" };

    private ZuluBrews() {}

    static boolean standard(int damage) {
        int family = damage & FAMILY;
        int variant = damage & ~(FAMILY | SPLASH);
        if (family == BUBBLING) return damage == 0;
        if (family >= NAMES.length) return false;
        if (family == INCENDIARY) return (damage & SPLASH) != 0 && (variant == 0 || variant == STRONG);
        return variant == 0 || variant == LONG || variant == STRONG && family != BLINDNESS;
    }

    public static boolean listed(ItemStack stack) {
        return stack.getItem() == ZuluPotions.custom() && standard(stack.getItemDamage())
            && !ZuluPotions.duplicate(stack);
    }

    // Vanilla 1.7.10 duration tiers, including PotionHelper's rounding for splash bottles.
    static int ticks(int damage) {
        int family = damage & FAMILY;
        if (family == INCENDIARY) return 1;
        int ticks = (damage & LONG) != 0 ? 9600 : 3600;
        if (family == SLOWFALL || family == FATIGUE) ticks /= 2;
        if (family == CURSE || family == BLINDNESS) ticks /= 4;
        if ((damage & STRONG) != 0) ticks /= 2;
        return (damage & SPLASH) != 0 ? (int) Math.round(ticks * 0.75 + 0.5) : ticks;
    }

    public static int duration(Item item, int damage, int original) {
        if (item != ZuluPotions.custom() || !standard(damage)
            || ZuluPotions.duplicateCustom(damage, ZuluPotions.hasLeaping())) return original;
        return ticks(damage);
    }

    // Zulu flags even Slowfall and Thorns as bad effects. Only color harmful bottles red.
    public static boolean harmful(int damage) {
        int family = damage & FAMILY;
        return family == INCENDIARY || family == CURSE || family == FATIGUE || family == BLINDNESS;
    }

    public static String name(ItemStack stack) {
        int damage = stack.getItemDamage();
        String prefix = (damage & SPLASH) != 0 ? StatCollector.translateToLocal("potion.prefix.grenade")
            .trim() + " " : "";
        return prefix + StatCollector.translateToLocal("adventuraarcanacore.potion." + NAMES[damage & FAMILY]);
    }

    static int upgrade(int damage, int modifier) {
        if (!standard(damage) || (damage & FAMILY) == BUBBLING || (damage & modifier) != 0) return -1;
        int result = modifier == SPLASH ? damage | SPLASH : (damage & ~(LONG | STRONG)) | modifier;
        return standard(result) ? result : -1;
    }

    public static ItemStack result(ItemStack original, ItemStack ingredient, ItemStack input) {
        if (input.getItem() == ZuluPotions.custom() && !ZuluPotions.duplicate(input)) {
            Item item = ingredient.getItem();
            int modifier = item == Items.redstone ? LONG
                : item == Items.glowstone_dust ? STRONG : item == Items.gunpowder ? SPLASH : 0;
            if (modifier != 0) {
                int damage = upgrade(input.getItemDamage(), modifier);
                return damage < 0 ? null : new ItemStack(input.getItem(), 1, damage);
            }
        }
        if (original == null || ZuluPotions.duplicate(original)) return null;
        if (original.getItem() != ZuluPotions.custom()) return original;
        // Fire Resistance can be drinkable, but Incendiary only ignites targets on splash impact.
        if ((original.getItemDamage() & FAMILY) == INCENDIARY)
            original.setItemDamage(original.getItemDamage() | SPLASH);
        return standard(original.getItemDamage()) ? original : null;
    }
}
