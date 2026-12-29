package industries.angelic.adventuraarcanacore.compat.controls;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;
import org.lwjgl.input.Keyboard;

public class NeiKeyLabelsTest {

    @Test
    public void separatesNeiModifiersFromActionNames() {
        for (String name : new String[] { "bookmark.favorite", "bookmark.favorite_item", "bookmark.remove_recipe",
            "gui.craft_items", "itemzoom.toggle" }) {
            check(name, "Shift");
        }
        for (String name : new String[] { "bookmark.chat_link", "copy.name", "copy.identifier", "copy.oredict" }) {
            check(name, "Ctrl");
        }
    }

    private static void check(String name, String modifier) {
        String id = "nei.options.keys." + name;
        assertEquals(modifier, NeiKeyLabels.modifier(id));
        assertEquals("Action", NeiKeyLabels.action(id, "Action (" + modifier + " +)"));
    }

    @Test
    public void keepsOptionalModifiersAndCustomLabelsIntact() {
        String label = "Add Bookmark (Shift +)";
        assertNull(NeiKeyLabels.modifier("nei.options.keys.bookmark.add"));
        assertEquals(label, NeiKeyLabels.action("nei.options.keys.bookmark.add", label));
        assertEquals(label, NeiKeyLabels.action("another.mod", label));
        assertEquals("Copy (ID)", NeiKeyLabels.action("nei.options.keys.copy.identifier", "Copy (ID)"));
    }

    @Test
    public void handlesModifierOnlyRebinds() {
        String chat = "nei.options.keys.bookmark.chat_link";
        String craft = "nei.options.keys.gui.craft_items";
        assertEquals(true, NeiKeyLabels.acceptsBareModifier(chat, Keyboard.KEY_RCONTROL, false));
        assertEquals(false, NeiKeyLabels.acceptsBareModifier(chat, Keyboard.KEY_RCONTROL, true));
        assertEquals(true, NeiKeyLabels.acceptsBareModifier(chat, Keyboard.KEY_LMETA, true));
        assertEquals(true, NeiKeyLabels.acceptsBareModifier(craft, Keyboard.KEY_RSHIFT, false));
        assertEquals(false, NeiKeyLabels.acceptsBareModifier(craft, Keyboard.KEY_LMENU, false));
        assertEquals(
            true,
            NeiKeyLabels.acceptsBareModifier("nei.options.keys.itemzoom.toggle", Keyboard.KEY_LMENU, false));
    }
}
