package industries.angelic.adventuraarcanacore.mixins.late.catalogue;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.EnumChatFormatting;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.adventuraarcanacore.compat.catalogue.CatalogueBadge;
import industries.angelic.adventuraarcanacore.compat.catalogue.LicenseIcons;

@Pseudo
@Mixin(targets = "com.cleanroommc.catalogue.client.screen.CatalogueModListScreen", remap = false)
public abstract class MixinCatalogueLicense extends GuiScreen {

    @Shadow
    private void setActiveTooltip(String content) {
        throw new AssertionError();
    }

    @Inject(method = "drawStringWithLabel", at = @At("HEAD"), cancellable = true, require = 1)
    private void aac$licenseRow(String key, String text, int x, int y, int width, int mouseX, int mouseY,
        EnumChatFormatting label, EnumChatFormatting content, CallbackInfo ci) {
        if ("catalogue.gui.licenses".equals(key) && LicenseIcons.hasBadge(text)
            && CatalogueBadge
                .draw(fontRendererObj, key, text, x, y, width, mouseX, mouseY, label, content, this::setActiveTooltip))
            ci.cancel();
    }
}
