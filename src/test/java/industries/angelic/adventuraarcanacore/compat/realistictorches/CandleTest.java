package industries.angelic.adventuraarcanacore.compat.realistictorches;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import org.junit.Test;

public class CandleTest {

    private static final String TEXTURE = "harvestcraft:candle_14";
    private static final int[] FLAME = { 87, 103, 104, 119, 120 };

    private static int[] candle() {
        int[] pixels = new int[256];
        for (int cell : FLAME) pixels[cell] = 0xFFFFCC00;
        pixels[135] = 0xFF443322;
        pixels[151] = 0xFF443322;
        pixels[167] = 0xFFBB1111;
        return pixels;
    }

    @Test
    public void unlitCandleKeepsTheWickAndWax() {
        int[] original = candle();
        int[] expected = original.clone();
        for (int cell : FLAME) expected[cell] = 0;
        assertArrayEquals(expected, TorchPaint.candle((domain, path) -> original, TEXTURE, null, false));
        assertArrayEquals(candle(), original);
    }

    @Test
    public void specialFlameUsesTheTorchColourOnlyAboveTheWick() {
        int[] original = candle();
        int[] soul = new int[256];
        soul[103] = 0xFF33EEFF;
        soul[119] = 0xFF33EEFF;
        soul[135] = 0xFF553311;
        int[] expected = original.clone();
        for (int cell : FLAME) expected[cell] = soul[103];
        int[] painted = TorchPaint.candle(
            (domain, path) -> domain.equals("harvestcraft") ? original : soul,
            TEXTURE,
            Torches.Kind.SOUL_TORCH,
            false);
        assertArrayEquals(expected, painted);
        assertArrayEquals(candle(), original);
    }

    @Test
    public void smolderingChangesOnlyTheFlame() {
        int[] original = candle();
        int[] faded = TorchPaint.candle((domain, path) -> original, TEXTURE, Torches.Kind.TORCH, true);
        for (int cell : FLAME) {
            assertNotEquals(original[cell], faded[cell]);
            assertEquals(255, faded[cell] >>> 24);
            faded[cell] = original[cell];
        }
        assertArrayEquals(original, faded);
    }
}
