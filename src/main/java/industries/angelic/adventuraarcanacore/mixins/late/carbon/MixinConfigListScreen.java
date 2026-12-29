package industries.angelic.adventuraarcanacore.mixins.late.carbon;

import java.lang.reflect.Constructor;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import carbonconfiglib.api.ConfigType;
import carbonconfiglib.gui.api.IModConfig;
import carbonconfiglib.gui.api.IModConfigs;
import carbonconfiglib.gui.api.background.BackgroundTexture.BackgroundHolder;
import carbonconfiglib.gui.base.helpers.Align;
import carbonconfiglib.gui.base.widgets.CarbonBaseButton;
import carbonconfiglib.gui.base.widgets.CarbonButton;
import carbonconfiglib.gui.screens.ConfigListScreen;
import industries.angelic.adventuraarcanacore.compat.config.CarbonTools;
import industries.angelic.adventuraarcanacore.compat.config.ExpressionButton;
import industries.angelic.adventuraarcanacore.compat.config.OriginalSettings;
import industries.angelic.adventuraarcanacore.core.PatchSwitches;

@Mixin(value = ConfigListScreen.class, remap = false)
public abstract class MixinConfigListScreen {

    @Shadow
    BackgroundHolder holder;

    @Unique
    private Constructor<? extends GuiScreen> aac$original;

    @Unique
    private String aac$mod;

    @Inject(
        method = "<init>(Lnet/minecraft/client/gui/GuiScreen;Lcarbonconfiglib/gui/api/background/BackgroundTexture$BackgroundHolder;Ljava/util/List;)V",
        at = @At("RETURN"))
    private void aac$findOriginal(GuiScreen parent, BackgroundHolder background, List<IModConfigs> mods,
        CallbackInfo ci) {
        if (mods.size() != 1) return;
        List<IModConfig> files = mods.get(0)
            .getConfigInstances(ConfigType.SHARED);
        if (files.isEmpty()) return;
        aac$mod = files.get(0)
            .getModId();
        aac$original = OriginalSettings.find(mods.get(0));
    }

    // Share the footer with Back. Carbon handles focus, resizing and button rendering for both.
    @Redirect(
        method = { "initGui", "func_73866_w_" },
        at = @At(
            value = "INVOKE",
            target = "Lcarbonconfiglib/gui/screens/ConfigListScreen;button(IIIILcarbonconfiglib/gui/base/helpers/Align;Lcarbonconfiglib/gui/base/helpers/Align;Lnet/minecraft/util/IChatComponent;Ljava/util/function/Consumer;)Lcarbonconfiglib/gui/base/widgets/CarbonButton;"),
        require = 1)
    private CarbonButton aac$footer(ConfigListScreen screen, int x, int y, int width, int height, Align horizontal,
        Align vertical, IChatComponent label, Consumer<CarbonBaseButton> back) {
        if (PatchSwitches.enabled("carbonOriginalSettings")) {
            if (aac$original != null) CarbonTools.forgeButton(screen, aac$original);
            else {
                Runnable fallback = OriginalSettings.gtnhFallback(aac$mod, screen);
                if (fallback != null) CarbonTools.forgeButton(screen, fallback);
            }
        }
        Map<String, Runnable> actions = CarbonTools.actions(aac$mod, screen, aac$original, holder);
        if (actions.isEmpty()) return screen.button(x, y, width, height, horizontal, vertical, label, back);
        int count = actions.size() + 1;
        int size = Math.min(width, (Math.min(360, screen.width - 12) - (count - 1) * 4) / count);
        int left = -(count * (size + 4) - 4) / 2;
        for (Map.Entry<String, Runnable> entry : actions.entrySet()) {
            IChatComponent title = new ChatComponentTranslation(entry.getKey());
            Runnable open = entry.getValue();
            CarbonButton tool;
            if ("salamander".equals(aac$mod) && "salamander.config.expressioneditor".equals(entry.getKey())
                && PatchSwitches.enabled("carbonExpressionFace")) {
                tool = screen.addWidget(
                    new ExpressionButton(
                        horizontal.alignStart(left, screen.width, 0),
                        vertical.alignStart(y, screen.height, 0),
                        size,
                        height,
                        title,
                        open));
            } else {
                tool = screen.button(left, y, size, height, horizontal, vertical, title, button -> open.run());
            }
            tool.setActive(CarbonTools.isEnabled(aac$mod, entry.getKey()));
            left += size + 4;
        }
        return screen.button(left, y, size, height, horizontal, vertical, label, back);
    }
}
