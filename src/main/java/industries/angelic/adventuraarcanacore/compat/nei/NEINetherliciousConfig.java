package industries.angelic.adventuraarcanacore.compat.nei;

import net.minecraft.item.ItemStack;

import codechicken.nei.api.API;
import codechicken.nei.api.IConfigureNEI;
import industries.angelic.adventuraarcanacore.Tags;
import industries.angelic.adventuraarcanacore.compat.netherlicious.NetherliciousDuplicates;
import industries.angelic.adventuraarcanacore.unify.PreferredStacks;
import industries.angelic.adventuraarcanacore.wood.WoodFamilies;

/** Hide duplicate wood products and Netherlicious copies of Et Futurum blocks and items. */
public final class NEINetherliciousConfig implements IConfigureNEI {

    @Override
    public void loadConfig() {
        for (ItemStack stack : PreferredStacks.hidden()) API.hideItem(stack);
        for (ItemStack stack : WoodFamilies.hidden()) API.hideItem(stack);
        for (ItemStack stack : NetherliciousDuplicates.duplicates()) API.hideItem(stack);
    }

    @Override
    public String getName() {
        return "Adventura Arcana Core duplicate products";
    }

    @Override
    public String getVersion() {
        return Tags.VERSION;
    }
}
