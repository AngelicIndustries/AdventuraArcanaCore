package industries.angelic.adventuraarcanacore.mixins.late.nei;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.resources.I18n;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import codechicken.nei.FormattedTextField;
import codechicken.nei.ItemQuantityField;
import codechicken.nei.NEIClientUtils;
import codechicken.nei.TextField;
import industries.angelic.adventuraarcanacore.compat.nei.ItemPanelLayout;

@Mixin(value = TextField.class, remap = false)
public abstract class MixinQuantityHint {

    @Shadow
    protected GuiTextField field;

    @Inject(method = "setDimensionsAndColor", at = @At("RETURN"), require = 1)
    private void aac$quantityHint(CallbackInfo ci) {
        if (!((Object) this instanceof ItemQuantityField) || !(field instanceof FormattedTextField quantity)) return;
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        int width = field.getWidth();
        String hint = NEIClientUtils.translate("itempanel.quantity.default");
        if (font.getStringWidth(hint) > width) hint = I18n.format("adventuraarcanacore.nei.stack");
        if (font.getStringWidth(hint) > width) hint = width >= font.getStringWidth("1x") ? "1x" : "";
        quantity.setPlaceholder(hint);
        quantity.setDisabledTextColour(ItemPanelLayout.HINT_COLOR);
    }
}
