package industries.angelic.adventuraarcanacore.mixins.late.harvestcraft;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import cpw.mods.fml.common.registry.GameRegistry;

@Pseudo
@Mixin(targets = "com.pam.harvestcraft.OvenRecipes", remap = false)
public abstract class MixinPamOven {

    @Shadow
    public abstract void addSmeltingRecipe(ItemStack raw, ItemStack cooked, float xp);

    @Inject(method = "<init>", at = @At("RETURN"), require = 1)
    private void adventuraarcanacore$meats(CallbackInfo ci) {
        Item raw = GameRegistry.findItem("etfuturum", "mutton_raw");
        Item cooked = GameRegistry.findItem("etfuturum", "mutton_cooked");
        if (raw != null && cooked != null) addSmeltingRecipe(new ItemStack(raw), new ItemStack(cooked), 0.1F);
        Item squid = GameRegistry.findItem("saltymod", "calamari");
        if (squid != null) addSmeltingRecipe(new ItemStack(squid, 1, 0), new ItemStack(squid, 1, 1), 0.1F);
    }
}
