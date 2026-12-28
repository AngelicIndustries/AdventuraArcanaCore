package industries.angelic.adventuraarcanacore.compat.projectzulu;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ZuluBrewsTest {

    private static final int SPLASH = 0x4000, LONG = 256, STRONG = 64;

    @Test
    public void keepOnlyStandardBottles() {
        int count = 0;
        for (int damage = 0; damage <= 0x7fff; damage++) {
            if (ZuluBrews.standard(damage) && !ZuluPotions.duplicateCustom(damage, true)) count++;
        }
        assertEquals(49, count);
        assertFalse(ZuluBrews.standard(1));
        assertTrue(ZuluBrews.standard(SPLASH | 1));
        assertFalse(ZuluBrews.standard(SPLASH | LONG | 1));
        assertFalse(ZuluBrews.standard(STRONG | 11));
        assertFalse(ZuluBrews.standard(STRONG | LONG | 7));
        assertFalse(ZuluBrews.standard(512 | 7));
    }

    @Test
    public void modifiersReplaceOneAnotherAndPreserveSplash() {
        assertEquals(SPLASH | LONG | 7, ZuluBrews.upgrade(SPLASH | STRONG | 7, LONG));
        assertEquals(STRONG | 7, ZuluBrews.upgrade(LONG | 7, STRONG));
        assertEquals(SPLASH | STRONG | 7, ZuluBrews.upgrade(STRONG | 7, SPLASH));
        assertEquals(-1, ZuluBrews.upgrade(STRONG | 7, STRONG));
        assertEquals(-1, ZuluBrews.upgrade(0, LONG));
        assertEquals(-1, ZuluBrews.upgrade(11, STRONG));
        assertEquals(-1, ZuluBrews.upgrade(SPLASH | 1, LONG));
    }

    @Test
    public void matchVanillaDurationTiersAndSplashRounding() {
        assertEquals(3600, ZuluBrews.ticks(7));
        assertEquals(9600, ZuluBrews.ticks(7 | LONG));
        assertEquals(1800, ZuluBrews.ticks(7 | STRONG));
        assertEquals(1800, ZuluBrews.ticks(2));
        assertEquals(4800, ZuluBrews.ticks(8 | LONG));
        assertEquals(900, ZuluBrews.ticks(11));
        assertEquals(2400, ZuluBrews.ticks(4 | LONG));
        assertEquals(2701, ZuluBrews.ticks(7 | SPLASH));
        assertEquals(338, ZuluBrews.ticks(4 | STRONG | SPLASH));
        assertEquals(1, ZuluBrews.ticks(1 | SPLASH));
    }
}
