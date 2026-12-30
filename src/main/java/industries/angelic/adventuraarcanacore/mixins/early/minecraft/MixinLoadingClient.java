package industries.angelic.adventuraarcanacore.mixins.early.minecraft;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import industries.angelic.adventuraarcanacore.compat.fluxloading.LoadingAudio;
import industries.angelic.adventuraarcanacore.compat.fluxloading.LoadingPause;

@Mixin(Minecraft.class)
public abstract class MixinLoadingClient {

    // Join packets can start sounds before the first in-world client tick.
    @Inject(
        method = "loadWorld(Lnet/minecraft/client/multiplayer/WorldClient;Ljava/lang/String;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/audio/SoundHandler;stopSounds()V",
            shift = At.Shift.AFTER),
        require = 1)
    private void adventuraarcanacore$quietWorld(WorldClient world, String message, CallbackInfo ci) {
        if (world != null && LoadingPause.holdingWorld()) LoadingAudio.volume(0);
    }

    @Inject(method = "runTick", at = @At("HEAD"), require = 1)
    private void adventuraarcanacore$discardInput(CallbackInfo ci) {
        if (!LoadingPause.active()) return;
        Minecraft mc = (Minecraft) (Object) this;
        if (mc.theWorld == null) return;
        if (mc.currentScreen == null || mc.currentScreen.allowUserInput) {
            LoadingPause.discardInput();
        }
    }

    // Keep PlayerControllerMP pumping terrain packets until the fade starts. Do not set the real
    // pause flag, which would tell IntegratedServer to save the world during login.
    @ModifyExpressionValue(
        method = { "runTick", "runGameLoop" },
        at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;isGamePaused:Z", opcode = Opcodes.GETFIELD),
        require = 1)
    private boolean adventuraarcanacore$pauseSimulation(boolean paused) {
        return paused || (LoadingPause.fading() && LoadingPause.privateWorld());
    }

    @Inject(method = "runGameLoop", at = @At("RETURN"), require = 1)
    private void adventuraarcanacore$checkOverlay(CallbackInfo ci) {
        LoadingPause.checkOverlay((Minecraft) (Object) this);
    }
}
