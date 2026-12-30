package industries.angelic.adventuraarcanacore.mixins.late.nei;

import net.minecraft.client.Minecraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import com.llamalad7.mixinextras.sugar.Local;

import codechicken.nei.LayoutStyleMinecraft;
import codechicken.nei.NEIClientUtils;

@Mixin(value = LayoutStyleMinecraft.class, remap = false)
public abstract class MixinSubsetText {

    // SubsetWidget still uses the full tag name for its tooltip and search expression.
    @ModifyVariable(method = "drawSubsetTag", at = @At("HEAD"), argsOnly = true, require = 1)
    private String aac$fitTag(String label, @Local(argsOnly = true, ordinal = 2) int width) {
        return label == null ? null : NEIClientUtils.cropText(Minecraft.getMinecraft().fontRenderer, label, width - 4);
    }
}
