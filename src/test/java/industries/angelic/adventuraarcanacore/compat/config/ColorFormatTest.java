package industries.angelic.adventuraarcanacore.compat.config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ColorFormatTest {

    @Test
    public void hotbarRgbKeepsColorsThatOverlapChatIndices() {
        roundTrip(ColorFormat.HOTBAR_RGB, "#000000", 0xFF000000);
        roundTrip(ColorFormat.HOTBAR_RGB, "#00000F", 0xFF00000F);
        roundTrip(ColorFormat.HOTBAR_RGB, "#123ABC", 0xFF123ABC);
        roundTrip(ColorFormat.HOTBAR_RGB, "#FFFFFF", 0xFFFFFFFF);
    }

    @Test
    public void keepRgbPrefixesAndLeadingZeroes() {
        roundTrip(ColorFormat.HASH_RGB, "#000A0F", 0xFF000A0F);
        roundTrip(ColorFormat.HEX_RGB, "0x00E676", 0xFF00E676);
        roundTrip(ColorFormat.DECIMAL_RGB, "4159204", 0xFF3F76E4);
        assertEquals("#112233", ColorFormat.HASH_RGB.format(0x80112233));
        assertEquals(0xFF112233, ColorFormat.HASH_RGB.parse("112233"));
    }

    @Test
    public void onlyOfferTheArrowPickerForLiteralColors() {
        ColorFormat arrow = ColorFormat.ARROW_RGB;
        assertTrue(arrow.canPick("#00aB9F"));
        roundTrip(arrow, "#0012AB", 0xFF0012AB);
        assertFalse(arrow.canPick("rainbow"));
        assertFalse(arrow.canPick("rainbow;0.5;0.3;0.1"));
        assertFalse(arrow.canPick("#00ff"));
        assertFalse(arrow.canPick("#ZZ1122"));
        assertFalse(arrow.canPick("112233"));
        assertFalse(arrow.canPick("#AA112233"));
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
    public void matchModularUiDebugColorParsing() {
        ColorFormat debug = ColorFormat.MODULAR_ARGB;
        assertTrue(debug.alpha);
        assertTrue(debug.canPick("#00ffaa"));
        assertFalse(debug.canPick("red"));
        assertFalse(debug.canPick("#1234567"));
        assertFalse(debug.canPick("12345678"));
        roundTrip(debug, "#DCB42873", 0xDCB42873);
        roundTrip(debug, "#010002FF", 0x010002FF);
        roundTrip(debug, "#00000000", 0);
        assertEquals(0xFF00FFAA, debug.parse("#00ffaa"));
        assertEquals(0xFF112233, debug.parse("#00112233"));
        assertEquals("#00000000", debug.format(0x00112233));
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
