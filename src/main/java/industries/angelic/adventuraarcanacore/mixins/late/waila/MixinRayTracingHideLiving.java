package industries.angelic.adventuraarcanacore.mixins.late.waila;

import java.lang.ref.WeakReference;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityDragonPart;
import net.minecraft.util.MovingObjectPosition;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Vintage Damage Indicators shows the mob under the crosshair, so WAILA leaves living entities to it: with one under
 * the crosshair WAILA has no target, as when looking at nothing. The same goes for the parts of a multipart mob
 * (Colossoteus, Naga, the Aether's dragons), which WAILA would show as "unknown". Other entities (item frames,
 * minecarts, boats) keep their box. Client only.
 */
@Pseudo
@Mixin(targets = "mcp.mobius.waila.overlay.RayTracing", remap = false)
public abstract class MixinRayTracingHideLiving {

    /** The last non-living entity looked up, so the world isn't searched for its owner again every tick. */
    private static WeakReference<Entity> adventuraarcanacore$lastEntity = new WeakReference<>(null);
    private static boolean adventuraarcanacore$lastIsPart;

    @Shadow(remap = false)
    public abstract void clear();

    @Inject(method = "fire", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void adventuraarcanacore$skipLiving(CallbackInfo ci) {
        MovingObjectPosition hit = Minecraft.getMinecraft().objectMouseOver;
        if (hit != null && hit.typeOfHit == MovingObjectPosition.MovingObjectType.ENTITY
            && adventuraarcanacore$isLivingOrPart(hit.entityHit)) {
            clear();
            ci.cancel();
        }
    }

    private static boolean adventuraarcanacore$isLivingOrPart(Entity entity) {
        if (entity == null) {
            return false;
        }
        if (entity instanceof EntityLivingBase) {
            return true;
        }
        if (entity instanceof EntityDragonPart) {
            return ((EntityDragonPart) entity).entityDragonObj instanceof EntityLivingBase;
        }
        if (adventuraarcanacore$lastEntity.get() != entity) {
            adventuraarcanacore$lastEntity = new WeakReference<>(entity);
            adventuraarcanacore$lastIsPart = adventuraarcanacore$isPartOfLiving(entity);
        }
        return adventuraarcanacore$lastIsPart;
    }

    /** Parts of their own class (Twilight Forest's, the Aether's) are only known by their owner's getParts. */
    private static boolean adventuraarcanacore$isPartOfLiving(Entity entity) {
        if (entity.worldObj == null) {
            return false;
        }
        for (Object loaded : entity.worldObj.loadedEntityList) {
            if (!(loaded instanceof EntityLivingBase)) {
                continue;
            }
            Entity[] parts = ((Entity) loaded).getParts();
            if (parts == null) {
                continue;
            }
            for (Entity part : parts) {
                if (part == entity) {
                    return true;
                }
            }
        }
        return false;
    }
}
