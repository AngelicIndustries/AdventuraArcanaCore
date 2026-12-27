package industries.angelic.adventuraarcanacore.compat.loading;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.After;
import org.junit.Test;

import industries.angelic.adventuraarcanacore.compat.loading.WorldProgress.Stage;

public class LoadingViewTest {

    private static class TestView extends LoadingView {

        final List<String> lines = new ArrayList<>();
        int fillColor;

        TestView(int w, int h, LoadingWidget options) {
            super(w, h, false, options);
        }

        @Override
        protected void shade() {}

        @Override
        protected void text(String s, int x, int y, int color) {
            assertEquals(top, y);
            if (x == left) {
                int reserved = lines.isEmpty() ? 0 : 8 + width(lines.get(0));
                assertTrue(x + width(s) <= right - reserved);
            } else {
                assertEquals(right, x + width(s));
            }
            lines.add(s);
        }

        @Override
        protected int width(String s) {
            return s.length() * 6;
        }

        @Override
        protected void fill(int x, int y, int w, int h, int color) {
            fillColor = color;
        }
    }

    private final TestView view = new TestView(320, 240, LoadingWidget.DEFAULT);

    @After
    public void cleanup() {
        WorldProgress.stop();
    }

    @Test
    public void reserveTheCounterAndKeepTheActionOnNarrowScreens() {
        WorldProgress.start();
        WorldProgress.task(Stage.MODS, "A very long mod name that will overflow", "Loading spawn rules", 196);
        view.draw();
        assertEquals("0 / 196", view.lines.get(0));
        assertTrue(
            view.lines.get(1)
                .endsWith("...: Loading spawn rules"));
    }

    @Test
    public void showTheModFirst() {
        assertEquals("Angelica: Mapping shader passes", view.label("Angelica", "Mapping shader passes", 240));
    }

    @Test
    public void defaultPositionAndMidpointGreen() {
        WorldProgress.start();
        WorldProgress.stage(Stage.TERRAIN);
        view.draw();
        assertEquals(20, view.left);
        assertEquals(300, view.right);
        assertEquals(208, view.top);
        assertEquals(0xff4dec29, view.fillColor);
        assertEquals(view.fillColor, new LoadingWidget("invalid", 50, 90, 80, 100).color);
    }

    @Test
    public void customCenterAndWidthFollowTheViewportAtDifferentScales() {
        WorldProgress.start();
        WorldProgress.stage(Stage.CLIENT);
        for (int scale : new int[] { 50, 100, 150, 200 }) {
            for (int w : new int[] { 640, 1280 }) {
                TestView custom = new TestView(w, 480, new LoadingWidget("#fF974f", 75, 25, 50, scale));
                custom.draw();
                assertEquals(scale / 100f, custom.scale, 0.001);
                assertEquals(w / 2, custom.left * custom.scale, 1);
                assertEquals(w, custom.right * custom.scale, 1);
                assertEquals(120, (custom.top + 8) * custom.scale, 1);
                assertEquals(0xffff974f, custom.fillColor);
            }
        }
    }

    @Test
    public void shadeCoversFractionalPixelsWithoutClippingTheBar() {
        TestView fractional = new TestView(427, 240, new LoadingWidget("4DEC29", 100, 25, 100, 150));
        assertEquals(285, fractional.screenWidth);
        assertEquals(284, fractional.right);
    }

    @Test
    public void keepBothEdgesVisibleAndReserveCounterSpaceAtMaxZoom() {
        WorldProgress.start();
        WorldProgress.task(Stage.MODS, "Just Another Spawner", "Loading biome spawn lists", 196);
        for (int edge : new int[] { 0, 100 }) {
            TestView small = new TestView(320, 240, new LoadingWidget("00aAfF", edge, edge, 25, 300));
            small.draw();
            assertEquals(0xff00aaff, small.fillColor);
            assertEquals(128, small.right - small.left);
            assertEquals(0, edge == 0 ? small.left : small.screenWidth - small.right);
            assertEquals(0, edge == 0 ? small.top : small.screenHeight - small.top - 15);
            assertTrue(small.shadeTop <= small.top);
            assertTrue(small.shadeBottom >= small.top + 15);
        }
    }
}
