package industries.angelic.adventuraarcanacore.mixins.early.gaiablossom;

import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Pseudo
@Mixin(targets = "henrykado.gaiablossom.client.event.AchievementKeyHandler", remap = false)
public abstract class MixinGaiaAchievementKey {

    @ModifyConstant(method = "<init>", constant = @Constant(intValue = Keyboard.KEY_L), require = 1, allow = 1)
    private int adventuraarcanacore$unbindAchievements(int key) {
        return Keyboard.KEY_NONE;
    }
}
