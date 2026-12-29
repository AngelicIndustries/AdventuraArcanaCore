package industries.angelic.adventuraarcanacore.compat.controls;

import static org.junit.Assert.assertEquals;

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
}
