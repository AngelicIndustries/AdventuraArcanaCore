package industries.angelic.adventuraarcanacore.compat.fluxloading;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class ScreenshotFitTest {

    @Test
    public void resizeAlwaysUsesTheOriginalFrame() {
        ScreenshotFit fit = new ScreenshotFit(1920, 1080);
        fit.cover(640, 480);
        assertEquals(853, fit.width);
        assertEquals(480, fit.height);
        fit.cover(2560, 1080);
        assertEquals(2560, fit.width);
        assertEquals(1440, fit.height);
        fit.cover(480, 640);
        assertEquals(1138, fit.width);
        assertEquals(640, fit.height);
        fit.cover(1920, 1080);
        assertEquals(1920, fit.width);
        assertEquals(1080, fit.height);
    }

    @Test
    public void minimizedViewportIsLeftAlone() {
        ScreenshotFit fit = new ScreenshotFit(854, 480);
        fit.cover(0, 480);
        assertEquals(0, fit.width);
        assertEquals(480, fit.height);
    }
}
