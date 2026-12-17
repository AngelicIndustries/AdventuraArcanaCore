package industries.angelic.adventuraarcanacore.mixins.late.projectzulu;

import net.minecraft.entity.EntityLiving;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import industries.angelic.adventuraarcanacore.compat.projectzulu.PharaohWizard;
import industries.angelic.adventuraarcanacore.compat.uraltezauber.PharaohSpells;

/**
 * Project Zulu's mummy pharaoh held an ankh, raised mummies by hand and called ghast fireballs down from the sky. With
 * Uralte Zauber it is an evil wizard instead: it holds a pyromancer's wand and casts Firebolt, Summon Mummy, Life Drain
 * and Wither from it, through its stages, and still teleports as it did.
 */
@Pseudo
@Mixin(targets = "com.stek101.projectzulu.common.mobs.entity.EntityMummyPharaoh", remap = false)
public abstract class MixinMummyPharaohWizard {

    @Shadow(remap = false)
    int mummySpawned;

    @Unique
    private ItemStack adventuraarcanacore$wand;

    @Unique
    private final int[] adventuraarcanacore$spells = new int[PharaohSpells.STATE];

    @Inject(
        method = { "getHeldItem", "func_70694_bm" },
        at = @At("HEAD"),
        cancellable = true,
        remap = false,
        require = 1)
    private void adventuraarcanacore$holdWand(CallbackInfoReturnable<ItemStack> cir) {
        if (!PharaohWizard.ENABLED) return;
        if (adventuraarcanacore$wand == null) adventuraarcanacore$wand = PharaohSpells.wand();
        if (adventuraarcanacore$wand != null) cir.setReturnValue(adventuraarcanacore$wand);
    }

    @Inject(method = { "onLivingUpdate", "func_70636_d" }, at = @At("TAIL"), remap = false, require = 1)
    private void adventuraarcanacore$castSpells(CallbackInfo ci) {
        EntityLiving self = (EntityLiving) (Object) this;
        if (!PharaohWizard.ENABLED || self.worldObj.isRemote || !self.isEntityAlive()) return;
        PharaohSpells.tick(self, adventuraarcanacore$spells);
    }

    @Inject(method = "shootFireballAtTarget", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void adventuraarcanacore$wither(CallbackInfo ci) {
        if (!PharaohWizard.ENABLED) return;
        PharaohSpells.wither((EntityLiving) (Object) this);
        ci.cancel();
    }

    @Inject(method = "spawnMummy", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void adventuraarcanacore$summonMummies(CallbackInfo ci) {
        if (!PharaohWizard.ENABLED) return;
        int raised = PharaohSpells.summon((EntityLiving) (Object) this);
        if (raised < 0) return;
        mummySpawned += raised;
        ci.cancel();
    }
}
