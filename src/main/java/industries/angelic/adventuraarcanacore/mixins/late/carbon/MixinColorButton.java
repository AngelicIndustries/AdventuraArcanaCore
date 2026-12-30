package industries.angelic.adventuraarcanacore.mixins.late.carbon;

import net.minecraft.client.gui.Gui;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import carbonconfiglib.gui.api.node.IValueNode;
import carbonconfiglib.gui.base.widgets.CarbonButton;
import carbonconfiglib.gui.base.widgets.CarbonEditBox;
import carbonconfiglib.gui.nodes.StringElement;
import carbonconfiglib.gui.nodes.base.ValueElement;
import industries.angelic.adventuraarcanacore.compat.config.CarbonColors;
import industries.angelic.adventuraarcanacore.compat.config.ColorFormat;

@Mixin(value = StringElement.class, remap = false)
public abstract class MixinColorButton extends ValueElement {

    @Shadow
    CarbonEditBox text;
    @Unique
    private CarbonButton aac$picker;

    @Unique
    private ColorFormat aac$format;

    private MixinColorButton(IValueNode node) {
        super(node);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void aac$addPicker(IValueNode node, CallbackInfo ci) {
        aac$format = CarbonColors.format(node);
        if (aac$format != null) {
            aac$picker = addChild(
                new CarbonButton(
                    0,
                    0,
                    20,
                    20,
                    new ChatComponentText(""),
                    button -> CarbonColors.edit(text, aac$format, () -> setBulkEdit(true))));
            aac$picker.withTooltip(new ChatComponentTranslation("angellib.picker.pick"));
        }
    }

    @Inject(method = "setRightComponentsVisible", at = @At("TAIL"))
    private void aac$visibility(boolean visible, CallbackInfo ci) {
        if (!visible && aac$picker != null) aac$picker.visible = false;
    }

    @ModifyArg(
        method = "renderRightPart",
        at = @At(value = "INVOKE", target = "Lcarbonconfiglib/gui/base/widgets/CarbonEditBox;setWidth(I)V"),
        index = 0)
    private int aac$spaceForPicker(int width) {
        if (aac$picker == null) return width;
        aac$picker.visible = text.getVisible() && aac$format.canPick(
            text.getState()
                .getValue());
        return aac$picker.visible ? width - 23 : width;
    }

    @Inject(method = "renderRightPart", at = @At("TAIL"))
    private void aac$drawPicker(int x, int y, int width, int rowWidth, int height, int mx, int my, boolean hovered,
        float partial, CallbackInfo ci) {
        if (aac$picker == null || !aac$picker.visible) return;
        int left = x + width - height;
        aac$picker.setX(left);
        aac$picker.setY(y);
        aac$picker.setWidth(height);
        aac$picker.setHeight(height);
        aac$picker.render(mx, my, partial);
        boolean over = aac$picker.isMouseOver(mx, my);
        Gui.drawRect(left - 1, y - 1, left + height + 1, y + height + 1, over ? 0xFFFFFFFF : 0xFFA0A0A0);
        Gui.drawRect(left, y, left + height, y + height, CarbonColors.color(text, aac$format) | 0xFF000000);
    }
}
