package industries.angelic.adventuraarcanacore.compat.loading;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;

import javax.imageio.ImageIO;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.ResourceLocation;

/** Copy the menu font before handoff. The presenter never calls back into Minecraft's font renderer. */
public final class PreviewText extends LoadingView {

    private final int[] advances = new int[128];
    private final boolean[] mask = new boolean[128 * 64];
    public final int[] pixels;
    public final int offset, rows;

    public PreviewText(Minecraft mc, ScaledResolution size) throws IOException {
        this(mc, size, showMemory(mc));
    }

    private PreviewText(Minecraft mc, ScaledResolution size, boolean memory) throws IOException {
        super(size, memory);
        // Only upload the strip around the widget unless the debug readout needs the rest.
        offset = memory ? 0 : shadeTop;
        rows = memory ? screenHeight : shadeBottom - shadeTop;
        pixels = new int[screenWidth * rows];
        try (InputStream in = mc.getResourceManager()
            .getResource(new ResourceLocation("textures/font/ascii.png"))
            .getInputStream()) {
            BufferedImage image = ImageIO.read(in);
            if (image == null) throw new IOException("Missing font image");
            for (int c = 32; c < 128; c++) {
                advances[c] = mc.fontRenderer.getCharWidth((char) c);
                for (int y = 0; y < 8; y++) for (int x = 0; x < 8; x++) {
                    int sx = ((c % 16) * 8 + x) * image.getWidth() / 128;
                    int sy = ((c / 16) * 8 + y) * image.getHeight() / 128;
                    mask[c * 64 + y * 8 + x] = (image.getRGB(sx, sy) >>> 24) > 32;
                }
            }
        }
    }

    @Override
    public void draw() {
        Arrays.fill(pixels, 0);
        super.draw();
    }

    @Override
    protected void gradient(int start, int end, int from, int to) {
        for (int y = start; y < end; y++) {
            int alpha = from + (to - from) * (y - start) / (end - start);
            fill(0, y, screenWidth, 1, alpha << 24);
        }
    }

    private int glyph(char c) {
        return c < 128 ? c : '?';
    }

    @Override
    protected int width(String s) {
        int length = 0;
        for (int i = 0; i < s.length(); i++) length += advances[glyph(s.charAt(i))];
        return length;
    }

    @Override
    protected void text(String s, int x, int y, int color) {
        for (int i = 0; i < s.length(); i++) {
            int c = glyph(s.charAt(i));
            for (int j = 0; j < 64; j++) {
                if (!mask[c * 64 + j] || x + j % 8 >= screenWidth - 1) continue;
                int index = (y - offset + j / 8) * screenWidth + x + j % 8;
                pixels[index + screenWidth + 1] = 0xff000000 | ((color & 0xfcfcfc) >> 2);
                pixels[index] = color;
            }
            x += advances[c];
        }
    }

    @Override
    protected void fill(int x, int y, int w, int h, int color) {
        for (int i = 0; i < h; i++)
            Arrays.fill(pixels, (y - offset + i) * screenWidth + x, (y - offset + i) * screenWidth + x + w, color);
    }
}
