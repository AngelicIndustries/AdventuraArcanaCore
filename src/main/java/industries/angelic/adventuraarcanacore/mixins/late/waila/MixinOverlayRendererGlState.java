package industries.angelic.adventuraarcanacore.mixins.late.waila;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Chromatic Tooltips Compat overwrites WAILA's doRenderOverlay to draw the box in its own style and drops the
 * glPushAttrib/glPopAttrib WAILA wraps it in. The block's icon then leaves blend and alpha test as RenderItem does:
 * both off after a flat icon (plants, doors). HUD handlers that run after WAILA's and rely on vanilla's state, like
 * Better Sleeping's sleep bar, draw their transparent pixels black. Saves and restores what WAILA does. Client only.
 */
@Pseudo
@Mixin(targets = "mcp.mobius.waila.overlay.OverlayRenderer", remap = false)
public abstract class MixinOverlayRendererGlState {

    @Inject(method = "doRenderOverlay", at = @At("HEAD"), remap = false, require = 1)
    private static void adventuraarcanacore$saveState(CallbackInfo ci) {
        // WAILA's own mask: color, lighting, the enable flags, and the blend and alpha functions
        GL11.glPushAttrib(GL11.GL_CURRENT_BIT | GL11.GL_LIGHTING_BIT | GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT);
    }

    @Inject(method = "doRenderOverlay", at = @At("RETURN"), remap = false, require = 1)
    private static void adventuraarcanacore$restoreState(CallbackInfo ci) {
        GL11.glPopAttrib();
    }
}
