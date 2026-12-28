package industries.angelic.adventuraarcanacore.compat.nei;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import codechicken.nei.api.API;
import codechicken.nei.api.IConfigureNEI;
import industries.angelic.adventuraarcanacore.Tags;
import industries.angelic.adventuraarcanacore.compat.projectzulu.ZuluPotions;
import industries.angelic.adventuraarcanacore.core.PatchSwitches;

public final class NEIZuluPotionsConfig implements IConfigureNEI {

    @Override
    public void loadConfig() {
        if (!PatchSwitches.enabled("projectZuluUniquePotions")) return;
        // NEI can fall back to probing damage values when an item lists no subtypes.
        Item copies = ZuluPotions.vanillaCopies();
        if (copies != null) API.hideItem(new ItemStack(copies, 1, OreDictionary.WILDCARD_VALUE));
    }

    @Override
    public String getName() {
        return "Adventura Arcana Core Project Zulu potions";
    }

    @Override
    public String getVersion() {
        return Tags.VERSION;
    }
}
