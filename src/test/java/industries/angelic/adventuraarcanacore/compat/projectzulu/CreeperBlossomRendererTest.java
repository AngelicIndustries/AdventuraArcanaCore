package industries.angelic.adventuraarcanacore.compat.projectzulu;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import industries.angelic.adventuraarcanacore.util.SpritePixels;

public class CreeperBlossomRendererTest {

    @Test
    public void petalsAndCenterKeepTheirColors() {
        SpritePixels.Source source = (domain, path) -> new int[] { 0xFFE0E0E0, 0xFFFFFFFF, 0xFF000000, 0 };
        assertArrayEquals(
            new int[] { 0xFFE0E0E0, 0xFFFFFFFF, 0xFF000000, 0 },
            CreeperBlossomRenderer.layer(source, false));
        assertArrayEquals(new int[4], CreeperBlossomRenderer.layer(source, true));
    }

    @Test
    public void foliageKeepsShadingWithOnlyASlightGreenCast() {
        SpritePixels.Source source = (domain, path) -> new int[] { 0xFF255722, 0xFF088A08, 0xFF4DCC3A };
        assertArrayEquals(new int[3], CreeperBlossomRenderer.layer(source, false));
        int[] stem = CreeperBlossomRenderer.layer(source, true);
        int previous = 0;
        for (int color : stem) {
            int green = color >> 8 & 255;
            int red = color >> 16 & 255;
            int blue = color & 255;
            assertEquals(255, color >>> 24);
            assertTrue(green > previous);
            assertTrue(green > red && green > blue);
            assertTrue(Math.min(red, blue) >= 0.9 * green);
            previous = green;
        }
    }
}
