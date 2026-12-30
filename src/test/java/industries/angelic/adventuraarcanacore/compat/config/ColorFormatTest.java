package industries.angelic.adventuraarcanacore.compat.config;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class ColorFormatTest {

    @Test
    public void keepRgbPrefixesAndLeadingZeroes() {
        roundTrip(ColorFormat.HASH_RGB, "#000A0F", 0xFF000A0F);
        roundTrip(ColorFormat.HEX_RGB, "0x00E676", 0xFF00E676);
        roundTrip(ColorFormat.DECIMAL_RGB, "4159204", 0xFF3F76E4);
        assertEquals("#112233", ColorFormat.HASH_RGB.format(0x80112233));
        assertEquals(0xFF112233, ColorFormat.HASH_RGB.parse("112233"));
    }

    @Test
    public void bareRgbUsesLiteralHexWithoutPrefixes() {
        roundTrip(ColorFormat.BARE_RGB, "00FF00", 0xFF00FF00);
        assertEquals(0xFF00FF00, ColorFormat.BARE_RGB.parse("ff00"));
        assertEquals(0xFF000ABC, ColorFormat.BARE_RGB.parse("abc"));
        assertEquals("001122", ColorFormat.BARE_RGB.format(0x80001122));
    }

    @Test
    public void preserveSignedAndTransparentColors() {
        roundTrip(ColorFormat.DECIMAL_ARGB, "-1", 0xFFFFFFFF);
        roundTrip(ColorFormat.DECIMAL_ARGB, "-2147483648", 0x80000000);
        roundTrip(ColorFormat.ARGB, "00112233", 0x00112233);
        roundTrip(ColorFormat.ARGB, "FFFF8726", 0xFFFF8726);
    }

    @Test
    public void incompleteEditsHaveASafePreview() {
        for (ColorFormat format : ColorFormat.values()) {
            assertEquals(0xFF000000, format.parse(""));
            assertEquals(0xFF000000, format.parse("-"));
        }
    }

    private static void roundTrip(ColorFormat format, String stored, int argb) {
        assertEquals(argb, format.parse(stored));
        assertEquals(stored, format.format(argb));
    }
}
