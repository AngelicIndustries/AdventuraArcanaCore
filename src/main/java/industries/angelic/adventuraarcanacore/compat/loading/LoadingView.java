package industries.angelic.adventuraarcanacore.compat.loading;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;

import industries.angelic.adventuraarcanacore.core.PatchSwitches;

/** Shared layout in GUI pixels, anchored to the lower edge on both rendering paths. */
public abstract class LoadingView extends Gui {

    static final int SHADE_HEIGHT = 80;
    static final int SHADE_ALPHA = 140;
    public final int screenWidth, screenHeight;
    private final boolean memory;

    protected LoadingView(int width, int height, boolean memory) {
        this.screenWidth = width;
        this.screenHeight = height;
        this.memory = memory;
    }

    static boolean showMemory(Minecraft mc) {
        return mc.gameSettings.showDebugInfo && PatchSwitches.enabled("worldLoadingMemory");
    }

    protected abstract void text(String s, int x, int y, int color);

    protected abstract int width(String s);

    protected abstract void fill(int x, int y, int w, int h, int color);

    protected void shade() {
        drawGradientRect(0, screenHeight - SHADE_HEIGHT, screenWidth, screenHeight, 0, SHADE_ALPHA << 24);
    }

    public static void render(Minecraft mc) {
        ScaledResolution size = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight);
        FontRenderer font = mc.fontRenderer;
        new LoadingView(size.getScaledWidth(), size.getScaledHeight(), showMemory(mc)) {

            protected void text(String s, int x, int y, int color) {
                font.drawStringWithShadow(s, x, y, color);
            }

            protected int width(String s) {
                return font.getStringWidth(s);
            }

            protected void fill(int x, int y, int w, int h, int color) {
                Gui.drawRect(x, y, x + w, y + h, color);
            }
        }.draw();
    }

    public void draw() {
        WorldProgress p = WorldProgress.snapshot();
        if (p == null) return;
        shade();
        int left = Math.round(screenWidth / 16f);
        int right = screenWidth - left;
        int y = screenHeight - 32;
        String count = p.total > 0 ? p.completed + " / " + p.total : "";
        int end = right - width(count);
        if (!count.isEmpty()) text(count, end, y, 0xffdadada);
        text(label(p.owner, p.task, end - left - (count.isEmpty() ? 0 : 8)), left, y, 0xffffffff);

        // A task can restart or finish before its stage. Keep the single bar tied to world entry.
        int filled = (right - left) * p.stage.ordinal() / WorldProgress.STAGES;
        fill(left, y + 13, right - left, 2, 0xff111611);
        if (filled > 0) fill(left, y + 13, filled, 2, 0xff9ad952);

        if (memory) {
            Runtime runtime = Runtime.getRuntime();
            long used = (runtime.totalMemory() - runtime.freeMemory()) >> 20;
            String heap = "Memory  " + used + " / " + (runtime.maxMemory() >> 20) + " MiB";
            text(heap, screenWidth - 9 - width(heap), 9, 0xffd4d4d4);
        }
    }

    // Shorten a long mod name first, so the action and counter remain readable.
    String label(String owner, String task, int limit) {
        if (owner == null || owner.isEmpty()) return fit(task, limit);
        int available = limit - width(": ");
        String name = fit(owner, Math.max(available / 3, available - width(task)));
        return name + ": " + fit(task, available - width(name));
    }

    private String fit(String s, int limit) {
        if (width(s) <= limit) return s;
        limit -= width("...");
        int n = s.length();
        while (n > 0 && width(s.substring(0, n)) > limit) n = s.offsetByCodePoints(n, -1);
        return s.substring(0, n) + "...";
    }
}
