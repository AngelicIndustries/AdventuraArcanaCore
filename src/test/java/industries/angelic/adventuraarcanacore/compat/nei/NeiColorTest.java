package industries.angelic.adventuraarcanacore.compat.nei;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import org.junit.Test;

public class NeiColorTest {

    @Test
    public void onlyKnownNeiColorsGetPickers() {
        for (NeiColor color : NeiColor.values()) assertSame(color, NeiColor.find("inventory." + color.path));
        assertNull(NeiColor.find("inventory.itemzoom.zoom"));
        assertNull(NeiColor.find("inventory.bookmarks.maxVerticalTooltipRows"));
        assertNull(NeiColor.find("other.color"));
    }

    @Test
    public void opaqueMarkerUsesSixDigits() {
        assertEquals(0xFFADADAD, NeiColor.MARKER.argb(0xADADAD));
        assertEquals("0x000017", NeiColor.MARKER.encode(0xFF000017));
        assertEquals("0x80112233", NeiColor.MARKER.encode(0x80112233));
        assertEquals("0xffffffff", NeiColor.NAME.encode(-1));
    }

    @Test
    public void keepLeadingZeroesAndAlpha() {
        for (NeiColor color : NeiColor.values()) {
            if (color == NeiColor.MARKER) continue;
            assertEquals("0x00000102", color.encode(color.argb(0x102)));
            assertEquals("0x035555ee", color.encode(color.argb(0x035555EE)));
        }
    }
}
