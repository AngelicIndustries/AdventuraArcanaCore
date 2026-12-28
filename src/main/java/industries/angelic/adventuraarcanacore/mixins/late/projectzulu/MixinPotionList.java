package industries.angelic.adventuraarcanacore.mixins.late.projectzulu;

import java.util.List;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.adventuraarcanacore.compat.projectzulu.ZuluBrews;

@Pseudo
@Mixin(targets = "com.stek101.projectzulu.common.potion.ItemPZPotion", remap = false)
public abstract class MixinPotionList {

    @Inject(method = { "getSubItems", "func_150895_a" }, at = @At("RETURN"), require = 1)
    private void adventuraarcanacore$uniqueBottles(Item item, CreativeTabs tab, List<ItemStack> entries,
        CallbackInfo ci) {
        entries.removeIf(stack -> stack != null && stack.getItem() == item && !ZuluBrews.listed(stack));
    }

    @Inject(method = { "addInformation", "func_77624_a" }, at = @At("HEAD"), cancellable = true, require = 1)
    private void adventuraarcanacore$tooltip(ItemStack stack, EntityPlayer player, List<String> lines, boolean advanced,
        CallbackInfo ci) {
        if (!ZuluBrews.listed(stack) || stack.getItemDamage() == 0) return;
        for (PotionEffect effect : ((ItemPotion) stack.getItem()).getEffects(stack)) {
            String key = switch (effect.getEffectName()) {
                case "potion.slowfall" -> "adventuraarcanacore.effect.slowfall";
                case "potion.thorn" -> "adventuraarcanacore.effect.thorns";
                default -> effect.getEffectName();
            };
            String label = StatCollector.translateToLocal(key)
                .trim();
            if (effect.getAmplifier() > 0)
                label += " " + StatCollector.translateToLocal("potion.potency." + effect.getAmplifier())
                    .trim();
            if (effect.getDuration() > 20) label += " (" + Potion.getDurationString(effect) + ")";
            lines.add(
                (ZuluBrews.harmful(stack.getItemDamage()) ? EnumChatFormatting.RED : EnumChatFormatting.GRAY) + label);
        }
        ci.cancel();
    }
}
