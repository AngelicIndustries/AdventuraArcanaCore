package industries.angelic.adventuraarcanacore.mixins.late.carbon;

import java.util.Arrays;

import net.minecraftforge.common.config.Configuration;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.adventuraarcanacore.compat.config.ConfigChanges;

// The native screens write these fields back on close, including fields the player never touched.
@Pseudo
@Mixin(targets = "mods.battlegear2.utils.BattlegearConfig", remap = false)
public abstract class MixinBattlegearSettings {

    @Shadow
    public static String[] disabledRenderers;
    @Shadow
    public static boolean forceHUD;
    @Shadow
    public static boolean arrowForceRendered;
    @Shadow
    public static boolean enableSkeletonQuiver;
    @Shadow
    public static int[] quiverBarOffset;
    @Shadow
    public static int[] shieldBarOffset;
    @Shadow
    public static int[] battleBarOffset;
    @Shadow
    public static float[] equippedShieldOffset;

    @Shadow
    public static void refreshConfig() {
        throw new AssertionError();
    }

    @Inject(method = "getConfig", at = @At("RETURN"))
    private static void aac$bindHud(Configuration config, CallbackInfo ci) {
        String[] axes = { "horizontal", "vertical" };
        for (int i = 0; i < axes.length; i++) {
            String suffix = " relative " + axes[i] + " position";
            aac$offset(config, "Quiver hotbar" + suffix, quiverBarOffset, i);
            aac$offset(config, "Shield bar" + suffix, shieldBarOffset, i);
            aac$offset(config, "Offhand hotbar" + suffix, battleBarOffset, i);
            aac$offset(config, "Mainhand hotbar" + suffix, battleBarOffset, i + 2);
        }
        String shield = "Equipped shield in 1st person ";
        ConfigChanges.bind(
            config,
            "rendering",
            shield + "relative size",
            () -> equippedShieldOffset[0] = config.getCategory("rendering")
                .get(shield + "relative size")
                .getInt() / -100F);
        for (int i = 0; i < axes.length; i++) {
            String key = shield + axes[i] + " position offset";
            int index = 2 - i;
            ConfigChanges.bind(
                config,
                "rendering",
                key,
                () -> equippedShieldOffset[index] = config.getCategory("rendering")
                    .get(key)
                    .getInt() / 100F);
        }

        // Read the entire group before asking Battlegear to re-register renderers.
        Runnable renderer = () -> {
            var props = config.getCategory("rendering");
            arrowForceRendered = props.get("Render arrow with bow uncharged")
                .getBoolean();
            enableSkeletonQuiver = props.get("Render quiver on skeleton back")
                .getBoolean();
            forceHUD = props.get("Force screen components rendering")
                .getBoolean();
            disabledRenderers = props.get("Disabled Renderers")
                .getStringList()
                .clone();
            Arrays.sort(disabledRenderers);
            refreshConfig();
        };
        ConfigChanges.bind(config, "rendering", "Render arrow with bow uncharged", renderer);
        ConfigChanges.bind(config, "rendering", "Render quiver on skeleton back", renderer);
        ConfigChanges.bind(config, "rendering", "Force screen components rendering", renderer);
        ConfigChanges.bind(config, "rendering", "Disabled Renderers", renderer);
    }

    @Unique
    private static void aac$offset(Configuration config, String key, int[] offsets, int index) {
        ConfigChanges.bind(
            config,
            "rendering",
            key,
            () -> offsets[index] = config.getCategory("rendering")
                .get(key)
                .getInt());
    }
}
