package industries.angelic.adventuraarcanacore.compat.fluxloading;

import java.util.concurrent.TimeUnit;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/** The client owns the transition. The integrated server only reads its phase. */
public final class LoadingPause {

    private enum Phase {
        IDLE,
        TERRAIN,
        FADE
    }

    private static volatile Phase phase = Phase.IDLE;
    private static long lastOverlay;
    private static Runnable abort;

    private LoadingPause() {}

    public static boolean active() {
        return phase != Phase.IDLE;
    }

    public static boolean fading() {
        return phase == Phase.FADE;
    }

    public static boolean holdingWorld() {
        return active() && privateWorld();
    }

    public static boolean privateWorld() {
        Minecraft mc = Minecraft.getMinecraft();
        return mc.isSingleplayer() && !mc.getIntegratedServer()
            .getPublic();
    }

    public static void begin(Runnable cancel) {
        abort = cancel;
        lastOverlay = 0;
        phase = Phase.TERRAIN;
    }

    public static void fade() {
        if (active()) phase = Phase.FADE;
    }

    public static void finish() {
        if (!active()) return;
        LoadingAudio.restore();
        discardInput();
        phase = Phase.IDLE;
        abort = null;
    }

    public static void overlayDrawn() {
        lastOverlay = System.nanoTime();
    }

    // A canceled HUD event must not lock the player forever. World startup itself can take minutes.
    public static void checkOverlay(Minecraft mc) {
        if (!active()) return;
        if (mc.theWorld == null) {
            if (!mc.isIntegratedServerRunning() && mc.currentScreen != null) abort.run();
            return;
        }
        long now = System.nanoTime();
        if (lastOverlay == 0) lastOverlay = now;
        else if (now - lastOverlay > TimeUnit.SECONDS.toNanos(10)) abort.run();
    }

    public static void discardInput() {
        Mouse.getDX();
        Mouse.getDY();
        if (!privateWorld()) return;
        KeyBinding.unPressAllKeys();
        while (Keyboard.next()) {
            // Discard presses and releases together so they cannot fire after the fade.
        }
        while (Mouse.next()) {
            // Discard clicks and hotbar scrolling.
        }
        Mouse.getDWheel();
    }
}
