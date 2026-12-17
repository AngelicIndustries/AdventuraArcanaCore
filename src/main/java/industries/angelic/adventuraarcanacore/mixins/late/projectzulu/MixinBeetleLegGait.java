package industries.angelic.adventuraarcanacore.mixins.late.projectzulu;

import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Project Zulu's beetles swung their legs by a few degrees at the pace of a large mob, so they slid along with their
 * legs still. They now walk as insects do, in a tripod gait: the front and rear leg of one side step with the middle
 * leg of the other, quickly and visibly at a beetle's slow walking speed.
 */
@Pseudo
@Mixin(
    targets = { "com.stek101.projectzulu.common.mobs.models.ModelBeetleAS",
        "com.stek101.projectzulu.common.mobs.models.ModelBeetleBS" },
    remap = false)
public abstract class MixinBeetleLegGait {

    /** Leg pairs from the rear: odd legs on one side, even on the other. */
    @Shadow(remap = false)
    ModelRenderer leg1, leg2, leg3, leg4, leg5, leg6;

    /** How many times faster than a vanilla mob's limb swing the legs cycle. */
    private static final float PACE = 4.0F;
    private static final float SWING = 0.5F, LIFT = 0.4F;

    @Inject(method = { "setRotationAngles", "func_78087_a" }, at = @At("TAIL"), remap = false, require = 1)
    private void adventuraarcanacore$tripodGait(float limbSwing, float limbSwingAmount, float age, float yaw,
        float pitch, float scale, Entity entity, CallbackInfo ci) {
        // Their limb swing barely grows at a beetle's pace, so a slow walk counts as a full stride
        float amount = Math.min(1, limbSwingAmount * 3);
        float phase = limbSwing * 0.6662F * PACE;
        // Rear left, middle right and front left step together, then the other three
        step(leg1, phase, amount, -1, 0.7853982F, -0.7853982F);
        step(leg4, phase, amount, 1, -0.3926991F, 0.7853982F * 0.74F);
        step(leg5, phase, amount, -1, -0.3926991F, -0.7853982F * 0.74F);
        float other = phase + (float) Math.PI;
        step(leg2, other, amount, 1, -0.7853982F, 0.7853982F);
        step(leg3, other, amount, -1, 0.3926991F, -0.7853982F * 0.74F);
        step(leg6, other, amount, 1, 0.3926991F, 0.7853982F * 0.74F);
    }

    /**
     * One leg's swing, from Project Zulu's resting angles: it sweeps back along the ground, then rises while it swings
     * forward again. {@code side} is -1 for the legs whose resting roll is negative.
     */
    private static void step(ModelRenderer leg, float phase, float amount, int side, float restYaw, float restRoll) {
        float sweep = MathHelper.sin(phase);
        float rise = Math.max(0, MathHelper.cos(phase));
        leg.rotateAngleY = restYaw + side * SWING * sweep * amount;
        leg.rotateAngleZ = restRoll - side * LIFT * rise * amount;
    }
}
