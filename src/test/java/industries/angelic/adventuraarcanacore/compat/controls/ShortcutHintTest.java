package industries.angelic.adventuraarcanacore.compat.controls;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.lwjgl.input.Keyboard;

public class ShortcutHintTest {

    @Test
    public void usesThePlatformControlKeyOnlyOnce() {
        assertEquals("Ctrl + ", ShortcutHint.controlPrefix(Keyboard.KEY_A, false));
        assertEquals("Cmd + ", ShortcutHint.controlPrefix(Keyboard.KEY_A, true));
        assertEquals("", ShortcutHint.controlPrefix(Keyboard.KEY_LCONTROL, false));
        assertEquals("", ShortcutHint.controlPrefix(Keyboard.KEY_RMETA, true));
        assertEquals("Cmd + ", ShortcutHint.controlPrefix(Keyboard.KEY_RCONTROL, true));
        assertEquals("Ctrl + ", ShortcutHint.controlPrefix(Keyboard.KEY_LMETA, false));
    }

    @Test
    public void findsEachTripodAfterARebind() {
        ShortcutHint.Gesture tripod = new ShortcutHint.Gesture("Shift + F6 + 1-9", "tripod");
        for (int slot = 1; slot <= 9; slot++) assertTrue(tripod.matchesKeys("shift+f6+" + slot));
        assertTrue(tripod.matchesKeys("f6+1-9"));
        assertFalse(tripod.matchesKeys("f4+3"));
        assertFalse(tripod.matchesKeys("f6+0"));
        assertFalse(tripod.matchesKeys("f6+10"));
    }

    @Test
    public void ordinaryKeysDoNotExpandIntoTripods() {
        ShortcutHint.Gesture drop = new ShortcutHint.Gesture("Shift + Q", "all");
        assertTrue(drop.matchesKeys("shift+q"));
        assertFalse(drop.matchesKeys("shift+3"));
    }

    @Test
    public void keepsTheEmojiTokenWholeDuringHighlighting() {
        String label = "reset :aacui/info:";
        assertEquals(2, ShortcutInfo.labelMatch(label, 2, 3));
        assertEquals(-1, ShortcutInfo.labelMatch(label, label.indexOf("in"), 2));
        assertEquals(-1, ShortcutInfo.labelMatch(label, 4, 3));
        assertEquals(0, ShortcutInfo.labelMatch("info", 0, 4));
    }
}
