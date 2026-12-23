package industries.angelic.adventuraarcanacore.mixins.late.adventurebackpack;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.darkona.adventurebackpack.inventory.SlotTool", remap = false)
public abstract class MixinBackpackTools {

    // Manual placement, shift-click and both sides of sneak-scrolling share this check.
    @Inject(method = "isValidTool", at = @At("HEAD"), cancellable = true, require = 1)
    private static void adventuraarcanacore$toolSlot(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (stack == null || stack.getMaxStackSize() != 1) return;
        String id = Item.itemRegistry.getNameForObject(stack.getItem());
        if (id == null) return;
        switch (id) {
            case "uraltezauber:ring_hammer":
                // Adventure Backpack matches "hammer" anywhere in the unlocalized name.
                cir.setReturnValue(false);
                break;
            case "BiomesOPlenty:scytheWood":
            case "BiomesOPlenty:scytheStone":
            case "BiomesOPlenty:scytheIron":
            case "BiomesOPlenty:scytheGold":
            case "BiomesOPlenty:scytheDiamond":
            case "BiomesOPlenty:scytheMud":
            case "BiomesOPlenty:scytheAmethyst":
            case "Natura:natura.kama.ghostwood":
            case "Natura:natura.kama.bloodwood":
            case "Natura:natura.kama.darkwood":
            case "Natura:natura.kama.fusewood":
            case "Natura:natura.kama.netherquartz":
            case "Natura:natura.flintandblaze":
            case "netherlicious:FlintAndSteelFoxfire":
            case "netherlicious:FlintAndSteelShadow":
            case "netherlicious:FlintAndSteelSoul":
            case "aether_legacy:zanite_and_cinerarium":
            case "aether_legacy:zanite_and_cyro":
            case "adventuraarcanacore:zanite_and_ambrosium":
            case "RealisticTorches:Matchbox":
            case "etfuturum:coopers_mallet":
            case "wildmobsmod:bug_net":
            case "TwilightForest:item.oreMagnet":
            case "TwilightForest:item.crumbleHorn":
            case "TwilightForest:item.lampOfCinders":
            case "TwilightForest:item.moonwormQueen":
            case "TwilightForest:item.peacockFan":
                cir.setReturnValue(true);
                break;
        }
    }
}
