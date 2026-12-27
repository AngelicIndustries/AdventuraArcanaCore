package industries.angelic.adventuraarcanacore.compat.loading;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.After;
import org.junit.Test;

import industries.angelic.adventuraarcanacore.compat.loading.WorldProgress.Stage;

public class LoadingViewTest {

    private final List<String> lines = new ArrayList<>();

    private final LoadingView view = new LoadingView(320, 240, false) {

        @Override
        protected void shade() {}

        @Override
        protected void text(String s, int x, int y, int color) {
            assertEquals(208, y);
            if (lines.isEmpty()) {
                assertEquals(300, x + width(s));
            } else {
                assertEquals(20, x);
                assertTrue(x + width(s) + 8 <= 300 - width(lines.get(0)));
            }
            lines.add(s);
        }

        @Override
        protected int width(String s) {
            return s.length() * 6;
        }

        @Override
        protected void fill(int x, int y, int w, int h, int color) {}
    };

    @After
    public void cleanup() {
        WorldProgress.stop();
    }

    @Test
    public void reserveTheCounterAndKeepTheActionOnNarrowScreens() {
        WorldProgress.start();
        WorldProgress.task(Stage.MODS, "A very long mod name that will overflow", "Loading spawn rules", 196);
        view.draw();
        assertEquals("0 / 196", lines.get(0));
        assertTrue(
            lines.get(1)
                .endsWith("...: Loading spawn rules"));
    }

    @Test
    public void showTheModFirst() {
        assertEquals("Angelica: Mapping shader passes", view.label("Angelica", "Mapping shader passes", 240));
    }
}
