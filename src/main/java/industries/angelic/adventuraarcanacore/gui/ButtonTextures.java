package industries.angelic.adventuraarcanacore.gui;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;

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

    private static final ResourceLocation ORIGINAL = new ResourceLocation("adventuraarcanacore", "original_widgets");
    private static final ResourceLocation WAYSTONES = new ResourceLocation("waystones", "textures/gui/menu.png");
    private static final ResourceLocation PANORAMA = new ResourceLocation("panoramaxxing", "textures/config.png");
    private static final ResourceLocation RESOURCIFY = new ResourceLocation("vintage-resourcify", "config.png");

    private static final ResourceLocation SERVER_UTILITIES = new ResourceLocation(
        "serverutilities",
        "textures/gui/widgets.png");
    private static final ResourceLocation COOKING = new ResourceLocation(
        "cookingforblockheads",
        "textures/gui/gui.png");
    private static final ResourceLocation NEI = new ResourceLocation("nei", "textures/gui/widgets/button.png");
    private static final String CATALOGUE_WIDGET = "textures/gui/sprites/widget/";
    private static final ResourceLocation CATALOGUE = new ResourceLocation(
        "catalogue",
        CATALOGUE_WIDGET + "button.png");
    private static final ResourceLocation CATALOGUE_HOVER = new ResourceLocation(
        "catalogue",
        CATALOGUE_WIDGET + "button_highlighted.png");
    private static final ResourceLocation CATALOGUE_DISABLED = new ResourceLocation(
        "catalogue",
        CATALOGUE_WIDGET + "button_disabled.png");

    private ButtonTextures() {}

    // Load the current resource pack's original widgets under a second key. TextureManager handles F3+T.
    public static final class OriginalWidgets extends SimpleTexture {

        private OriginalWidgets() {
            super(WIDGETS);
        }
    }

    public static ResourceLocation destination(ResourceLocation normal) {
        if (!Config.buttons.enabled || !Config.buttons.stoneWaystoneEntries || !WIDGETS.equals(normal)) return normal;
        TextureManager manager = Minecraft.getMinecraft()
            .getTextureManager();
        if (manager.getTexture(ORIGINAL) == null && !manager.loadTexture(ORIGINAL, new OriginalWidgets()))
            return normal;
        return ORIGINAL;
    }

    public static void reload() {
        TextureManager manager = Minecraft.getMinecraft()
            .getTextureManager();
        for (ResourceLocation key : new ResourceLocation[] { WIDGETS, WAYSTONES, PANORAMA, RESOURCIFY, SERVER_UTILITIES,
            COOKING, NEI, CATALOGUE, CATALOGUE_HOVER, CATALOGUE_DISABLED }) {
            ITextureObject texture = manager.getTexture(key);
            if (texture instanceof SimpleTexture) manager.loadTexture(key, texture);
        }
    }

    public static BufferedImage apply(ResourceLocation location, BufferedImage sheet, IResourceManager resources) {
        boolean widgets = WIDGETS.equals(location);
        boolean waystones = WAYSTONES.equals(location);
        boolean serverUtilities = SERVER_UTILITIES.equals(location);
        boolean nei = NEI.equals(location);
        boolean cooking = COOKING.equals(location);
        boolean catalogue = CATALOGUE.equals(location) || CATALOGUE_HOVER.equals(location)
            || CATALOGUE_DISABLED.equals(location);
        if (!widgets && !waystones
            && !serverUtilities
            && !nei
            && !cooking
            && !catalogue
            && !PANORAMA.equals(location)
            && !RESOURCIFY.equals(location)) return sheet;
        ButtonStyle style = Config.buttons;
        if (!style.enabled || sheet == null) return sheet;
        if (catalogue) {
            if (!style.catalogue || sheet.getWidth() != 200 || sheet.getHeight() != 20) return sheet;
        } else if (nei) {
            if (!style.nei || sheet.getWidth() != 24 || sheet.getHeight() != 96) return sheet;
        } else if (cooking) {
            if (!style.cookingForBlockheads || sheet.getWidth() != 256 || sheet.getHeight() != 256) return sheet;
        } else if (serverUtilities) {
            if (!style.serverUtilities || sheet.getWidth() != 256 || sheet.getHeight() != 256) return sheet;
        } else if (widgets) {
            if (sheet.getWidth() != sheet.getHeight() || sheet.getWidth() % 256 != 0) return sheet;
        } else if (sheet.getWidth() != (waystones ? 256 : 32) || sheet.getHeight() != (waystones ? 256 : 16)) {
            return sheet;
        }
        try (InputStream stream = resources.getResource(new ResourceLocation(style.texture))
            .getInputStream()) {
            BufferedImage tile = ImageIO.read(stream);
            if (tile == null) throw new IOException("Not an image");
            try {
                if (cooking) return cookingButtons(sheet, tile, style);
                if (serverUtilities || catalogue || nei) return modButtons(location, sheet, tile, style);
                return widgets ? render(sheet, tile, style) : icons(sheet, tile, style, waystones);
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
        BufferedImage out = copy(sheet);
        for (int state = 0; state < 3; state++) {
            int top = (46 + state * 20) * scale;
            draw(out, tile, style, 0, top, 200, 20, scale, state, 0);
            if (state > 0) languageButton(sheet, out, top, scale);
        }
        return out;
    }

    // Match just the button faces. ServerUtilities draws its icons and status tints separately.
    static BufferedImage modButtons(ResourceLocation location, BufferedImage sheet, BufferedImage tile,
        ButtonStyle style) {
        BufferedImage out = copy(sheet);
        if (NEI.equals(location)) {
            // NEI draws icons separately over four double-resolution 12x12 faces.
            int[] hashes = { 0xA5504F81, 0x74514681, 0x65CA44C1, 0xAC897601 };
            int[] states = { 1, 2, 1, 0 };
            for (int row = 0; row < hashes.length; row++) {
                int y = row * 24;
                if (Arrays.hashCode(sheet.getRGB(0, y, 24, 24, null, 0, 24)) == hashes[row])
                    draw(out, tile, style, 0, y, 12, 12, 2, states[row], row == 2 ? 0x241407 : 0);
            }
        } else if (SERVER_UTILITIES.equals(location)) {
            button(out, tile, style, 0, 1, 0x99EB69B4);
            button(out, tile, style, 20, 2, 0x111BC696);
            button(out, tile, style, 40, 0, 0xA6FCC0EB);
        } else if (CATALOGUE.equals(location)) button(out, tile, style, 0, 1, 0xFE1D1E36);
        else if (CATALOGUE_HOVER.equals(location)) button(out, tile, style, 0, 2, 0xFD94614C);
        else if (CATALOGUE_DISABLED.equals(location)) button(out, tile, style, 0, 0, 0xB4052EAB);
        return out;
    }

    private static void button(BufferedImage out, BufferedImage tile, ButtonStyle style, int y, int state,
        int expected) {
        if (Arrays.hashCode(out.getRGB(0, y, 200, 20, null, 0, 200)) == expected)
            draw(out, tile, style, 0, y, 200, 20, 1, state, 0);
    }

    // Each row has a blank face matching the background behind each baked sorting glyph.
    static BufferedImage cookingButtons(BufferedImage sheet, BufferedImage tile, ButtonStyle style) {
        BufferedImage out = copy(sheet);
        int[][] hashes = { { 0x7100E0CF, 0x3220D63D, 0x81F60057 }, // blank, normal / hovered / disabled
            { 0x3AE02DBF, 0xED3B6610, 0xDEB4F94D }, // name
            { 0x9406278D, 0x855A244C, 0x3C6FCC6A }, // hunger
            { 0x379924CB, 0x28ED218A, 0x6C0B54A8 }, // saturation
            { 0x7E6FF9A7, 0x22EC69D6, 0x8C89EE1B } // Spice of Life
        };
        for (int row = 0; row < 3; row++) {
            int state = (row + 1) % 3;
            int ink = row == 0 ? 0xFFFFFF : row == 1 ? 0xFFFFA0 : 0xB0B0B0;
            int[] blank = sheet.getRGB(176, row * 20, 20, 20, null, 0, 20);
            if (Arrays.hashCode(blank) != hashes[0][row]) continue;
            for (int icon = 1; icon < hashes.length; icon++) {
                int x = icon == 4 ? 176 : 176 + icon * 20;
                int y = row * 20 + (icon == 4 ? 60 : 0);
                int[] sprite = sheet.getRGB(x, y, 20, 20, null, 0, 20);
                if (Arrays.hashCode(sprite) != hashes[icon][row]) continue;
                draw(out, tile, style, x, y, 20, 20, 1, state, 0);
                for (int i = 0; i < sprite.length; i++) {
                    int pixel = sprite[i];
                    if (pixel == blank[i]) continue;
                    int u = x + i % 20, v = y + i / 20;
                    if (icon == 1) {
                        // Recover the coverage of the antialiased black A from the matching blue channel.
                        int alpha = 255 - (pixel & 255) * 255 / (blank[i] & 255);
                        pixel = blend(out.getRGB(u, v), ink, alpha);
                    } else if (icon == 4 && pixel == 0xFF424242) pixel = 0xFF000000 | ink;
                    out.setRGB(u, v, pixel);
                }
            }
        }
        return out;
    }

    private static BufferedImage copy(BufferedImage sheet) {
        int size = sheet.getWidth();
        // The source may be indexed. Work in ARGB so the overlay is not quantized to the old palette.
        BufferedImage out = new BufferedImage(size, sheet.getHeight(), BufferedImage.TYPE_INT_ARGB);
        int[] row = new int[size];
        for (int y = 0; y < sheet.getHeight(); y++) {
            sheet.getRGB(0, y, size, 1, row, 0, size);
            out.setRGB(0, y, size, 1, row, 0, size);
        }
        return out;
    }

    // Only match the shipped sprites. A resource pack can replace any button independently.
    static BufferedImage icons(BufferedImage sheet, BufferedImage tile, ButtonStyle style, boolean waystones) {
        BufferedImage out = copy(sheet);
        if (!waystones) {
            icon(out, tile, style, 0, 0, 16, false, 0x0149C714, 0);
            icon(out, tile, style, 16, 0, 16, true, 0x905A0B8C, 0);
            return out;
        }
        // Source coordinates in GuiWarpStone and GuiButtonWaystone. Modernity uses a white hover border.
        pair(out, tile, style, 60, 140, 0, 20, 0xF8661009, 0x45E042AD, 0xDCCE7AC9, 0); // settings
        pair(out, tile, style, 0, 20, 132, 20, 0x8C55C5D6, 0x0CB7C8D8, 0x70BE3096, 0); // help
        pair(out, tile, style, 20, 80, 92, 20, 0x05BF8BDD, 0x86291915, 0xEA27F69D, 0); // sort by name
        pair(out, tile, style, 40, 100, 92, 20, 0xC52F4114, 0xBA5AB672, 0xA997ABD4, 0); // sort by distance
        pair(out, tile, style, 36, 52, 40, 16, 0xEDA90A3E, 0xD1F342A4, 0x455065FE, 0); // rename
        pair(out, tile, style, 100, 116, 152, 16, 0x6F7D98B2, 0xD6A4C371, 0xC724F472, 0x009999); // pin
        pair(out, tile, style, 132, 148, 152, 16, 0x9CD961E0, 0x877AAE95, 0xF480BDA0, 0xB02020); // unpin
        pair(out, tile, style, 100, 116, 168, 16, 0x4A001170, 0x7EB049D8, 0xA1A76D30, 0xB02020); // remove
        return out;
    }

    private static void pair(BufferedImage out, BufferedImage tile, ButtonStyle style, int x, int hoverX, int y,
        int size, int normal, int hover, int modern, int tint) {
        icon(out, tile, style, x, y, size, false, normal, tint);
        icon(out, tile, style, hoverX, y, size, true, hover, tint, modern);
    }

    private static void icon(BufferedImage out, BufferedImage tile, ButtonStyle style, int x, int y, int size,
        boolean hover, int expected, int tint, int... alternatives) {
        int[] sprite = out.getRGB(x, y, size, size, null, 0, size);
        int hash = Arrays.hashCode(sprite);
        if (hash != expected && Arrays.stream(alternatives)
            .noneMatch(other -> other == hash)) return;
        draw(out, tile, style, x, y, size, size, 1, hover ? 2 : 1, tint);
        for (int i = 0; i < sprite.length; i++) {
            int color = sprite[i];
            // The glyphs are white or yellow with a one-pixel shadow in the same hue.
            if (color == 0xFFFFFFFF || color == 0xFFD0D0D0 || color == 0xFFFFFFA0 || color == 0xFFD1D183)
                out.setRGB(x + i % size, y + i / size, color);
        }
    }

    private static void draw(BufferedImage out, BufferedImage tile, ButtonStyle style, int left, int top, int width,
        int height, int scale, int state, int tint) {
        int frame = Math.min(tile.getWidth(), tile.getHeight());
        for (int y = 0; y < height * scale; y++) {
            for (int x = 0; x < width * scale; x++) {
                int u = x / scale, v = y / scale;
                int pixel = 0xFF0B0B0B;
                if (u > 0 && u < width - 1 && v > 0 && v < height - 1) {
                    int sx = (x - scale) % (16 * scale) * frame / (16 * scale);
                    int sy = (y - scale) % (16 * scale) * frame / (16 * scale);
                    int wood = tile.getRGB(sx, sy);
                    pixel = blend(pixel, wood, wood >>> 24);
                    if (tint != 0) pixel = blend(pixel, tint, 125);
                    if (state == 0) pixel = blend(pixel, 0x121010, 156);
                    if (state == 2) pixel = blend(pixel, style.hoverColor, (style.hoverOpacity * 255 + 50) / 100);
                    if (v == 1 || u == 1) pixel = blend(pixel, 0xFFFFFF, state == 0 ? 28 : 85);
                    if (v == height - 2 || u == width - 2 && v > 1) pixel = blend(pixel, 0, 119);
                }
                out.setRGB(left + x, top + y, pixel);
            }
        }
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
