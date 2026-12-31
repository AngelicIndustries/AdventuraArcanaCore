package industries.angelic.adventuraarcanacore.wood.antiquities;

import java.awt.image.BufferedImage;

import industries.angelic.adventuraarcanacore.util.SpritePixels;

final class FurniturePaint {

    private FurniturePaint() {}

    /** Only wood changes between the two sheets. Keep the original grain, shadows, glass and fittings. */
    static void apply(BufferedImage oak, BufferedImage spruce, BufferedImage planks) {
        if (spruce != null && (oak.getWidth() != spruce.getWidth() || oak.getHeight() != spruce.getHeight())) return;
        int size = Math.min(planks.getWidth(), planks.getHeight());
        long r = 0, g = 0, b = 0, n = 0;
        for (int y = 0; y < size; y++) for (int x = 0; x < size; x++) {
            int pixel = planks.getRGB(x, y);
            if ((pixel >>> 24) == 0) continue;
            r += pixel >> 16 & 255;
            g += pixel >> 8 & 255;
            b += pixel & 255;
            n++;
        }
        if (n == 0) return;
        int tint = (int) (r / n) << 16 | (int) (g / n) << 8 | (int) (b / n);
        // Oak's main board shade in the Antiquities model sheets.
        double base = SpritePixels.luminance(0xA6824D);
        for (int y = 0; y < oak.getHeight(); y++) for (int x = 0; x < oak.getWidth(); x++) {
            int pixel = oak.getRGB(x, y);
            if ((pixel >>> 24) == 0) continue;
            // Vanilla spruce doors have a different silhouette. Keep the neutral hinges and window pixels.
            if (spruce == null ? (pixel >> 16 & 255) <= (pixel & 255) + 6 : pixel == spruce.getRGB(x, y)) continue;
            int shade = SpritePixels.scale(tint, SpritePixels.luminance(pixel) / base);
            oak.setRGB(x, y, (pixel & 0xFF000000) | (shade & 0xFFFFFF));
        }
    }
}
