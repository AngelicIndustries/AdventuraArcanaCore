package industries.angelic.adventuraarcanacore.compat.config;

import static org.junit.Assert.assertEquals;

import java.util.Arrays;
import java.util.Collections;

import org.junit.Test;

public class CarbonDescriptionTest {

    @Test
    public void shortTextNeverEnlarges() {
        CarbonDescription layout = CarbonDescription.fit(423, 32, 9, 3, width -> Collections.singletonList("Enabled"));
        assertEquals(1.0F, layout.scale, 0);
        assertEquals(1, layout.pages);
    }

    @Test
    public void cpuLoadFitsFiveLinesAtTwoPhysicalPixelsPerFontPixel() {
        CarbonDescription layout = CarbonDescription
            .fit(423, 32, 9, 3, width -> Arrays.asList("Threads", " ", "Speed", "Memory", "", "Note", "Cores"));
        assertEquals(2 / 3.0F, layout.scale, 0);
        assertEquals(5, layout.lines.size());
        assertEquals("Cores", layout.lines.get(4));
        assertEquals(1, layout.pages);
    }

    @Test
    public void smallerFontRewrapsAtWiderLimit() {
        CarbonDescription layout = CarbonDescription
            .fit(423, 32, 9, 2, width -> Collections.nCopies(width >= 846 ? 5 : 12, "Long line"));
        assertEquals(0.5F, layout.scale, 0);
        assertEquals(5, layout.lines.size());
        assertEquals(1, layout.pages);
    }

    @Test
    public void overflowKeepsEveryLineAtNativeResolution() {
        CarbonDescription layout = CarbonDescription.fit(850, 68, 9, 1, width -> Collections.nCopies(15, "Line"));
        assertEquals(1.0F, layout.scale, 0);
        assertEquals(7, layout.rows);
        assertEquals(3, layout.pages);
        assertEquals(15, layout.lines.size());
    }
}
