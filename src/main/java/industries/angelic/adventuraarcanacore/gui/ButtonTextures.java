package industries.angelic.adventuraarcanacore.gui;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

import javax.imageio.ImageIO;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;

import industries.angelic.adventuraarcanacore.AdventuraArcanaCore;
import industries.angelic.adventuraarcanacore.Config;

public final class ButtonTextures {

    private static final ResourceLocation WIDGETS = new ResourceLocation("minecraft", "textures/gui/widgets.png");

    private ButtonTextures() {}

    public static void reload() {
        TextureManager manager = Minecraft.getMinecraft()
            .getTextureManager();
        ITextureObject texture = manager.getTexture(WIDGETS);
        if (texture instanceof SimpleTexture) manager.loadTexture(WIDGETS, texture);
    }

    public static BufferedImage apply(ResourceLocation location, BufferedImage sheet, IResourceManager resources) {
        if (!WIDGETS.equals(location)) return sheet;
        ButtonStyle style = Config.buttons;
        if (!style.enabled || sheet == null || sheet.getWidth() != sheet.getHeight() || sheet.getWidth() % 256 != 0)
            return sheet;
        try (InputStream stream = resources.getResource(new ResourceLocation(style.texture))
            .getInputStream()) {
            BufferedImage tile = ImageIO.read(stream);
            if (tile == null) throw new IOException("Not an image");
            try {
                return render(sheet, tile, style);
            } finally {
                if (tile instanceof AutoCloseable closeable) closeable.close();
            }
        } catch (Exception error) {
            AdventuraArcanaCore.LOG
                .warn("Cannot use button texture {}, keeping the original buttons", style.texture, error);
            return sheet;
        }
    }

    static BufferedImage render(BufferedImage sheet, BufferedImage tile, ButtonStyle style) {
        int size = sheet.getWidth(), scale = size / 256;
        // The source may be indexed. Work in ARGB so the overlay is not quantized to the old palette.
        BufferedImage out = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        int[] row = new int[size];
        for (int y = 0; y < size; y++) {
            sheet.getRGB(0, y, size, 1, row, 0, size);
            out.setRGB(0, y, size, 1, row, 0, size);
        }
        int frame = Math.min(tile.getWidth(), tile.getHeight());
        for (int state = 0; state < 3; state++) {
            int top = (46 + state * 20) * scale;
            for (int y = 0; y < 20 * scale; y++) {
                for (int x = 0; x < 200 * scale; x++) {
                    int u = x / scale, v = y / scale;
                    int pixel = 0xFF0B0B0B;
                    if (u > 0 && u < 199 && v > 0 && v < 19) {
                        int sx = (x - scale) % (16 * scale) * frame / (16 * scale);
                        int sy = (y - scale) % (16 * scale) * frame / (16 * scale);
                        int wood = tile.getRGB(sx, sy);
                        pixel = blend(pixel, wood, wood >>> 24);
                        if (state == 0) pixel = blend(pixel, 0x121010, 156);
                        if (state == 2) pixel = blend(pixel, style.hoverColor, (style.hoverOpacity * 255 + 50) / 100);
                        if (v == 1 || u == 1) pixel = blend(pixel, 0xFFFFFF, state == 0 ? 28 : 85);
                        if (v == 18 || u == 198 && v > 1) pixel = blend(pixel, 0, 119);
                    }
                    out.setRGB(x, top + y, pixel);
                }
            }
            if (state > 0) languageButton(sheet, out, top, scale);
        }
        return out;
    }

    // The globe shares its sprite with the button face. Replace only pixels matching the original background.
    private static void languageButton(BufferedImage sheet, BufferedImage out, int top, int scale) {
        for (int y = top; y < top + 20 * scale; y++) {
            for (int x = 0; x < 20 * scale; x++) {
                int src = x < 10 * scale ? x : x + 180 * scale;
                int globeY = y + 40 * scale;
                int original = sheet.getRGB(x, globeY);
                if (original == sheet.getRGB(x, y) || original == sheet.getRGB(src, y))
                    out.setRGB(x, globeY, out.getRGB(src, y));
            }
        }
    }

    private static int blend(int base, int tint, int alpha) {
        int result = 0xFF000000;
        for (int shift = 0; shift <= 16; shift += 8) {
            int a = (base >> shift) & 255, b = (tint >> shift) & 255;
            result |= ((a * (255 - alpha) + b * alpha + 127) / 255) << shift;
        }
        return result;
    }
}
