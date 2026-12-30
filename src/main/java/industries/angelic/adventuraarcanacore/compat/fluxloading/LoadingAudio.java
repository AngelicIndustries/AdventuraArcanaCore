package industries.angelic.adventuraarcanacore.compat.fluxloading;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.SoundCategory;

import industries.angelic.adventuraarcanacore.core.PatchSwitches;

/** Adjust only the live mixer. Leave the saved master and category sliders untouched. */
public final class LoadingAudio {

    private static final boolean ENABLED = PatchSwitches.enabled("fluxLoadingAudio");
    private static float applied = -1;

    private LoadingAudio() {}

    public static void volume(float fraction) {
        if (!ENABLED) return;
        Minecraft mc = Minecraft.getMinecraft();
        float master = mc.gameSettings.getSoundLevel(SoundCategory.MASTER);
        if (master <= 0) return;
        // SoundHandler stops every channel at exactly zero, including looping ambient sounds.
        float gain = master * Math.max(0.00001F, Math.min(1, fraction));
        if (gain == applied) return;
        mc.getSoundHandler()
            .setSoundLevel(SoundCategory.MASTER, gain);
        applied = gain;
    }

    public static void restore() {
        if (applied < 0) return;
        volume(1);
        applied = -1;
    }
}
