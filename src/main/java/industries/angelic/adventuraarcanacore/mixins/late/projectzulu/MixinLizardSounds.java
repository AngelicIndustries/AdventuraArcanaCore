package industries.angelic.adventuraarcanacore.mixins.late.projectzulu;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityLiving;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import industries.angelic.adventuraarcanacore.AdventuraArcanaCore;

/**
 * Project Zulu's lizard sounded wrong: its own harsh hurt sound, the player's hurt sound when it died and the iron
 * golem's clanking steps. It hisses when hurt and dying, chirps now and then, and steps with the sound of the block
 * under it, as other mobs do, so Past Footsteps' lizard profile takes its steps over.
 */
@Pseudo
@Mixin(targets = "com.stek101.projectzulu.common.mobs.entity.EntityLizard", remap = false)
public abstract class MixinLizardSounds extends EntityLiving {

    private MixinLizardSounds(World world) {
        super(world);
    }

    @Inject(
        method = { "getHurtSound", "func_70621_aR" },
        at = @At("HEAD"),
        cancellable = true,
        remap = false,
        require = 1)
    private void adventuraarcanacore$hurt(CallbackInfoReturnable<String> cir) {
        cir.setReturnValue(AdventuraArcanaCore.MODID + ":mob.lizard.hurt");
    }

    @Override
    protected String getDeathSound() {
        return AdventuraArcanaCore.MODID + ":mob.lizard.death";
    }

    @Override
    protected String getLivingSound() {
        return AdventuraArcanaCore.MODID + ":mob.lizard.idle";
    }

    /** A chirp now and then, not every few seconds as vanilla's mobs call. */
    @Override
    public int getTalkInterval() {
        return 240;
    }

    @Inject(method = "func_145780_a", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void adventuraarcanacore$blockSteps(int x, int y, int z, Block block, CallbackInfo ci) {
        ci.cancel();
        Block.SoundType sound = block.stepSound;
        if (worldObj.getBlock(x, y + 1, z) == Blocks.snow_layer) sound = Blocks.snow_layer.stepSound;
        if (!block.getMaterial()
            .isLiquid()) playSound(sound.getStepResourcePath(), sound.getVolume() * 0.15F, sound.getPitch());
    }
}
