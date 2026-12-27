package industries.angelic.adventuraarcanacore.compat.loading;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;

import org.lwjgl.opengl.GL11;

import industries.angelic.adventuraarcanacore.Config;
import industries.angelic.adventuraarcanacore.core.PatchSwitches;

/** Both renderers use the same logical pixels before applying the widget scale. */
public abstract class LoadingView extends Gui {

    // Leave enough logical pixels for a counter and a shortened label even at high zoom.
    private static final int MIN_WIDTH = 128;
    private static final int HEIGHT = 15;
    public final int screenWidth, screenHeight;
    public final float scale;
    final int left, right, top, shadeTop, shadeBottom;
    private final int barColor;
    private final boolean memory;

    protected LoadingView(ScaledResolution size, boolean memory) {
        this(size.getScaledWidth_double(), size.getScaledHeight_double(), memory, Config.loadingWidget);
    }

    protected LoadingView(double width, double height, boolean memory, LoadingWidget options) {
        double span = width * options.width / 100;
        scale = Math.min(options.scale / 100, (float) Math.max(0.5, span / MIN_WIDTH));
        // Cover fractional pixels with the gradient, but keep the widget on whole visible pixels.
        screenWidth = (int) Math.ceil(width / scale);
        screenHeight = (int) Math.ceil(height / scale);
        int visibleWidth = (int) (width / scale);
        int length = Math.min(visibleWidth, (int) Math.round(span / scale));
        left = position(visibleWidth, length, options.centerX);
        right = left + length;
        top = position((int) (height / scale), HEIGHT, options.centerY);
        shadeTop = Math.max(0, top - 48);
        shadeBottom = Math.min(screenHeight, top + 64);
        barColor = options.color;
        this.memory = memory;
    }

    private static int position(int extent, int length, float percent) {
        return Math.max(0, Math.min(extent - length, Math.round(extent * percent / 100 - (length + 1) / 2)));
    }

    static boolean showMemory(Minecraft mc) {
        return mc.gameSettings.showDebugInfo && PatchSwitches.enabled("worldLoadingMemory");
    }

    protected abstract void text(String s, int x, int y, int color);

    protected abstract int width(String s);

    protected abstract void fill(int x, int y, int w, int h, int color);

    protected void shade() {
        int middle = top + 8;
        gradient(shadeTop, middle, middle < 32 ? 140 : 0, 98);
        gradient(middle, shadeBottom, 98, screenHeight - middle < 32 ? 140 : 0);
    }

    protected void gradient(int start, int end, int from, int to) {
        drawGradientRect(0, start, screenWidth, end, from << 24, to << 24);
    }

    public static void render(Minecraft mc) {
        ScaledResolution size = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight);
        FontRenderer font = mc.fontRenderer;
        LoadingView view = new LoadingView(size, showMemory(mc)) {

            protected void text(String s, int x, int y, int color) {
                font.drawStringWithShadow(s, x, y, color);
            }

            protected int width(String s) {
                return font.getStringWidth(s);
            }

            protected void fill(int x, int y, int w, int h, int color) {
                Gui.drawRect(x, y, x + w, y + h, color);
            }
        };
        GL11.glPushMatrix();
        try {
            GL11.glScalef(view.scale, view.scale, 1);
            view.draw();
        } finally {
            GL11.glPopMatrix();
        }
    }

    public void draw() {
        WorldProgress p = WorldProgress.snapshot();
        if (p == null || screenHeight < HEIGHT || screenWidth < 32) return;
        shade();
        int y = top;
        String count = p.total > 0 ? p.completed + " / " + p.total : "";
        if (width(count) + 48 > right - left) count = "";
        int end = right - width(count);
        if (!count.isEmpty()) text(count, end, y, 0xffdadada);
        text(label(p.owner, p.task, end - left - (count.isEmpty() ? 0 : 8)), left, y, 0xffffffff);

        // A task can restart or finish before its stage. Keep the single bar tied to world entry.
        int filled = (right - left) * p.stage.ordinal() / WorldProgress.STAGES;
        fill(left, y + 13, right - left, 2, 0xff111611);
        if (filled > 0) fill(left, y + 13, filled, 2, barColor);

        if (memory && screenHeight >= 48) {
            Runtime runtime = Runtime.getRuntime();
            long used = (runtime.totalMemory() - runtime.freeMemory()) >> 20;
            String heap = "Memory  " + used + " / " + (runtime.maxMemory() >> 20) + " MiB";
            if (width(heap) + 9 <= screenWidth)
                text(heap, screenWidth - 9 - width(heap), top < 24 ? screenHeight - 18 : 9, 0xffd4d4d4);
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
