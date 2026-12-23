package industries.angelic.adventuraarcanacore.mixins.early.gaiablossom;

import net.minecraft.client.renderer.entity.RenderWolf;

import org.spongepowered.asm.mixin.Mixin;

/** Selects the client renderer for EarlyMixinPlugin once GaiaTweaks has added its callbacks. */
@Mixin(RenderWolf.class)
public abstract class MixinGaiaWolfSkin {
}
