package industries.angelic.adventuraarcanacore.mixins.late.projectzulu;

import net.minecraft.client.gui.GuiScreen;

import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.adventuraarcanacore.compat.PolledListInput;

@Pseudo
@Mixin(targets = "com.stek101.projectzulu.common.dungeon.GuiLimitedMobSpawner", remap = false)
public abstract class MixinSpawnerListScreen extends GuiScreen implements PolledListInput {

    @Unique
    private int aac$notches;

    @Override
    public void handleMouseInput() {
        super.handleMouseInput();
        aac$notches += Integer.signum(Mouse.getEventDWheel());
    }

    @Override
    public int adventuraarcanacore$takeWheel() {
        int count = aac$notches;
        aac$notches = 0;
        return count;
    }

    @Inject(method = { "drawScreen", "func_73863_a" }, at = @At("RETURN"), require = 1)
    private void aac$discardIfHidden(CallbackInfo ci) {
        aac$notches = 0;
    }
}
