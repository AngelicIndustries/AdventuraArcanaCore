package industries.angelic.adventuraarcanacore.mixins.early.minecraft;

import net.minecraft.client.renderer.entity.RenderWolf;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.util.ResourceLocation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import industries.angelic.adventuraarcanacore.compat.wildmobs.ArcticWolves;

/** Draws an arctic wolf in Wild Mobs' arctic coat, tame, wild or angry. */
@Mixin(RenderWolf.class)
public abstract class MixinRenderWolfArcticCoat {

    @Inject(
        method = "getEntityTexture(Lnet/minecraft/entity/passive/EntityWolf;)Lnet/minecraft/util/ResourceLocation;",
        at = @At("HEAD"),
        cancellable = true,
        require = 1)
    private void adventuraarcanacore$arcticCoat(EntityWolf wolf, CallbackInfoReturnable<ResourceLocation> cir) {
        if (ArcticWolves.TEXTURE_PRESENT && wolf instanceof ArcticWolves.Coat coat
            && coat.adventuraarcanacore$isArctic()) cir.setReturnValue(ArcticWolves.TEXTURE);
    }
}
