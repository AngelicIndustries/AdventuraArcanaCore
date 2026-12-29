package industries.angelic.adventuraarcanacore.compat.controls;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class ControlConflictsTest {

    private static void check(String a, String b, boolean compatible) {
        assertEquals(compatible, ControlConflicts.compatible(a, b, true));
        assertEquals(compatible, ControlConflicts.compatible(b, a, true));
    }

    @Test
    public void separatesGameplayInventoryAndEditor() {
        check("key.behavioral.inspect", "nei.options.keys.showenchant", true);
        check("Camera up", "nei.options.keys.gui.prev", true);
        check("key.left", "key.dashboard.attach", true);
        check("key.dashboard.attach", "nei.options.keys.bookmark.add", true);
        check("key.sneak", "waila.keybind.showadvanced", true);
    }

    @Test
    public void distinguishesBuiltInModifiers() {
        check("nei.options.keys.gui.craft_items", "nei.options.keys.copy.name", true);
        check("nei.options.keys.bookmark.remove_recipe", "nei.options.keys.bookmark.add", true);
        check("nei.options.keys.gui.search", "nei.options.keys.bookmark.favorite", true);
        check("nei.options.keys.gui.enchant", "nei.options.keys.copy.identifier", true);
    }

    @Test
    public void zoomPriorityDependsOnThePatch() {
        for (String page : new String[] { "key.chromatictooltips.next_page", "nei.options.keys.gui.next_tooltip" }) {
            String toggle = "nei.options.keys.itemzoom.toggle";
            check(toggle, page, true);
            assertEquals(false, ControlConflicts.compatible(page, toggle, false));
            assertEquals(false, ControlConflicts.compatible(toggle, page, false));
        }
    }

    @Test
    public void respectsNeiHoverAndSearchFocus() {
        check("nei.options.keys.gui.findit.find_item", "nei.options.keys.bookmark.open_crafting_tree", true);
        check("nei.options.keys.bookmark.favorite", "nei.options.keys.bookmark.favorite_item", true);
        check("nei.options.keys.gui.getprevioussearch", "nei.options.keys.recipe.prev_machine", true);
        check("nei.options.keys.gui.getnextsearch", "nei.options.keys.recipe.next_machine", true);
        check("nei.options.keys.gui.getprevioussearch", "nei.options.keys.recipe.next_machine", false);
        check("nei.options.keys.gui.findit.find_item", "nei.options.keys.bookmark.favorite", false);
    }

    @Test
    public void onlyPairsFreeLookWithDashboardResize() {
        check("key.anextratouch.free_look", "key.dashboard.size_modifier", true);
        check("key.anextratouch.free_look", "key.dashboard.reset", false);
        check("key.anextratouch.free_look", "key.sneak", false);
    }

    @Test
    public void keepsAmbiguousAndUnknownPairs() {
        check("key.left", "key.right", false);
        check("nei.options.keys.gui.unknown", "key.left", false);
        check("unknown", "key.dashboard.lock", false);
    }
}
