package industries.angelic.adventuraarcanacore.compat.nei;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import codechicken.nei.Button;

public class PresetLayoutTest {

    private static Button button(int pixels) {
        Button button = new Button() {

            @Override
            public int contentWidth() {
                return pixels;
            }

            @Override
            public boolean onButtonPress(boolean rightClick) {
                return false;
            }
        };
        button.y = 74;
        button.h = 20;
        return button;
    }

    @Test
    public void enabledKeepsItsRightEdgeAndMakesRoomForTheName() {
        Button field = button(0), enabled = button(39);
        field.x = 6;
        enabled.x = 133;
        enabled.w = 38;
        PresetLayout.name(field, enabled);
        assertEquals(171, enabled.x + enabled.w);
        assertEquals(47, enabled.w);
        assertEquals(enabled.x - 4, field.x + field.w);
    }

    @Test
    public void modeButtonsAndGridFitAtEveryGuiWidth() {
        Button[] buttons = { button(20), button(34), button(36), button(29) };
        for (int width = 120; width < 400; width++) {
            int top = PresetLayout.modes(7, width, buttons[0], buttons[1], buttons[2], buttons[3]);
            assertEquals(width >= 155 ? 98 : 122, top);
            for (Button b : buttons) {
                assertTrue(b.w >= b.contentWidth() + 6);
                assertTrue(b.x >= 7 && b.x + b.w <= 7 + width);
                assertTrue(b.y + b.h < top);
                for (Button other : buttons) {
                    if (b != other) assertTrue(
                        b.x + b.w <= other.x || other.x + other.w <= b.x
                            || b.y + b.h <= other.y
                            || other.y + other.h <= b.y);
                }
            }
        }
    }
}
