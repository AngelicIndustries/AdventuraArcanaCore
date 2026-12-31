package industries.angelic.adventuraarcanacore.mixins.late.projectzulu;

import net.minecraft.entity.passive.EntitySheep;
import net.minecraftforge.event.entity.living.LivingDropsEvent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import cpw.mods.fml.common.registry.GameRegistry;

@Pseudo
@Mixin(targets = "com.stek101.projectzulu.common.mobs.ChangeVanillaDrops", remap = false)
public abstract class MixinSheepMutton {

    // Keep Zulu's items registered for old worlds. Its handler adds raw mutton even to burning sheep.
    @Inject(method = "onEvent", at = @At("HEAD"), cancellable = true, require = 1)
    private void adventuraarcanacore$skipExtraMutton(LivingDropsEvent event, CallbackInfo ci) {
        if (event.entityLiving instanceof EntitySheep && GameRegistry.findItem("etfuturum", "mutton_raw") != null
            && GameRegistry.findItem("etfuturum", "mutton_cooked") != null) ci.cancel();
    }
}
