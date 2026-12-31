package industries.angelic.adventuraarcanacore.compat.plantmegapack;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;

import industries.angelic.adventuraarcanacore.util.PaintedSprite;
import industries.angelic.adventuraarcanacore.util.SpritePixels;

/** Rebuild PMP's basket with the installed Biomes O' Plenty flower each time the block atlas is stitched. */
public final class HangingLavender {

    private HangingLavender() {}

    public static IIcon[] register(IIconRegister register) {
        IIcon[] icons = new IIcon[3];
        for (int i = 0; i < icons.length; i++) {
            int part = i;
            icons[i] = PaintedSprite
                .register(register, "adventuraarcanacore:hanging_lavender_" + part, source -> paint(source, part));
        }
        return icons;
    }

    static int[] paint(SpritePixels.Source source, int part) {
        int[] basket = source.read("plantmegapack", "textures/blocks/hangingLavender" + part + ".png");
        int[] flower = source.read("biomesoplenty", "textures/blocks/lavender.png");
        if (basket == null || flower == null) return basket;

        // Parts 0 and 1 meet halfway up the flower. Part 2 is the entire basket in the inventory.
        int[] out = basket.clone();
        int step = part == 2 ? 2 : 1;
        int left = part == 2 ? 4 : 0;
        int top = part == 2 ? 4 : part == 0 ? 8 : -8;
        for (int y = 0; y < 16; y += step) {
            int row = top + y / step;
            if (row < 0 || row >= 16) continue;
            for (int x = 0; x < 16; x += step) {
                int index = row * 16 + left + x / step;
                // Keep the grey chain and brown basket in front of the new petals and leaves.
                int pixel = basket[index];
                int red = pixel >> 16 & 255;
                if (pixel >>> 24 != 0 && red >= (pixel >> 8 & 255) && red >= (pixel & 255)) continue;
                int sample = part == 2 ? smallPixel(flower, y * 16 + x) : flower[y * 16 + x];
                // The basket rim shows through the bottom leaves. Leave those leaves where the new stem is sparse.
                if (sample >>> 24 != 0 || y < 12) out[index] = sample;
            }
        }
        return out;
    }

    // Prefer a visible texel from each 2x2 square so the narrow stems survive at inventory scale.
    private static int smallPixel(int[] flower, int start) {
        if (flower[start + 17] >>> 24 != 0) return flower[start + 17];
        if (flower[start + 16] >>> 24 != 0) return flower[start + 16];
        if (flower[start + 1] >>> 24 != 0) return flower[start + 1];
        return flower[start];
    }
}
