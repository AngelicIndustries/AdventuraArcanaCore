package industries.angelic.adventuraarcanacore.mixins.late.angelica;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;

import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import industries.angelic.adventuraarcanacore.compat.AngelicaDrag;
import me.flashyreese.mods.reeses_sodium_options.client.gui.frame.components.ScrollBarComponent;
import me.jellysquid.mods.sodium.client.util.Dim2i;

@Mixin(value = ScrollBarComponent.class, remap = false)
public abstract class MixinVideoScrollbar implements AngelicaDrag {

    @Shadow
    @Final
    private ScrollBarComponent.Mode mode;
    @Shadow
    @Final
    private int viewPortLength;
    @Shadow
    @Final
    private int maxScrollBarOffset;
    @Shadow
    private Dim2i scrollThumb;
    @Shadow
    private boolean isDragging;
    @Shadow
    private int offset;

    @Shadow
    public abstract void setOffset(int value);

    @Unique
    private int aac$start;
    @Unique
    private int aac$pointer;
    @Unique
    private double aac$ratio;

    @Inject(method = "mouseClicked", at = @At("RETURN"))
    private void aac$grab(double x, double y, int button, CallbackInfoReturnable<Boolean> cir) {
        AngelicaDrag.Host host = AngelicaDrag.screen();
        if (host == null || button != 0 || !isDragging || !cir.getReturnValueZ()) return;
        boolean vertical = mode == ScrollBarComponent.Mode.VERTICAL;
        // updateThumbPosition insets the drawn thumb by two on each side.
        int travel = viewPortLength - (vertical ? scrollThumb.getHeight() : scrollThumb.getWidth()) - 4;
        if (travel <= 0) return;
        Minecraft mc = Minecraft.getMinecraft();
        int scale = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight).getScaleFactor();
        aac$ratio = (double) maxScrollBarOffset / (scale * travel);
        aac$pointer = vertical ? -Mouse.getEventY() : Mouse.getEventX();
        aac$start = offset;
        isDragging = false;
        host.adventuraarcanacore$grab(this);
        setOffset(offset); // Stop wheel animation before the first movement.
    }

    @Override
    public void adventuraarcanacore$move(int x, int y) {
        int pointer = mode == ScrollBarComponent.Mode.VERTICAL ? -y : x;
        int next = aac$start + (int) Math.round((pointer - aac$pointer) * aac$ratio);
        next = Math.max(0, Math.min(maxScrollBarOffset, next));
        if (next != offset) setOffset(next);
    }
}
