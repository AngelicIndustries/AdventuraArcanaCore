package industries.angelic.adventuraarcanacore.compat.controls;

import net.minecraft.client.settings.KeyBinding;

import industries.angelic.adventuraarcanacore.core.PatchSwitches;

/** Refine a positive result from Controlling without changing the bindings or how they fire. */
public final class ControlConflicts {

    public static final String CHECK = "Lcom/blamejared/controlling/keybinding/ComboKeyBinding;controlling$conflicts(Lnet/minecraft/client/settings/KeyBinding;)Z";

    private ControlConflicts() {}

    public static boolean show(KeyBinding a, KeyBinding b) {
        if (hiddenSearch(a) || hiddenSearch(b)) return false;
        if (a.getKeyCode() != a.getKeyCodeDefault() || b.getKeyCode() != b.getKeyCodeDefault()) return true;
        String first = a.getKeyDescription();
        String second = b.getKeyDescription();
        if ((creativeSearch(first, second) || creativeSearch(second, first))
            && !PatchSwitches.enabled("creativeSearchKey")) return true;
        return !compatible(first, second, PatchSwitches.enabled("neiItemZoomKey"));
    }

    private static boolean creativeSearch(String a, String b) {
        return a.equals("key.chat") && (b.equals("nei.options.keys.gui.findit.find_item")
            || b.equals("nei.options.keys.bookmark.open_crafting_tree"));
    }

    private static boolean hiddenSearch(KeyBinding key) {
        return "key.ae2_terminal_search".equals(key.getKeyDescription()) && key.getKeyCategory()
            .endsWith(".hidden");
    }

    private enum Context {
        WORLD,
        EDITOR,
        INVENTORY,
        UNKNOWN
    }

    // Keep this list explicit. Mods can register shortcuts in NEI categories that also fire in the world.
    private static Context context(String key) {
        switch (key) {
            case "key.left":
            case "key.back":
            case "key.right":
            case "key.sprint":
            case "key.sneak":
            case "key.chat":
            case "key.pickItem":
            case "key.mobrewindiceandfire.breath":
            case "key.behavioral.descend":
            case "key.behavioral.inspect":
            case "key.uraltezauber.previous_spell":
            case "backhand.swap_offhand":
            case "waila.keybind.showadvanced":
            case "Camera closer":
            case "Camera farther":
            case "Camera left":
            case "Camera right":
            case "Camera up":
            case "Camera down":
            case "Swap shoulder":
                return Context.WORLD;
            case "key.dashboard.reset":
            case "key.dashboard.attach":
            case "key.dashboard.snap":
            case "key.dashboard.hide_menu":
            case "key.dashboard.avoid_direction":
            case "key.dashboard.avoid":
            case "key.dashboard.lock":
            case "key.dashboard.opacity_modifier":
            case "key.dashboard.free_move_modifier":
                return Context.EDITOR;
            case "key.sort_gui":
            case "nei.options.keys.showenchant":
            case "nei.options.keys.recipe.recipe":
            case "nei.options.keys.recipe.prev_machine":
            case "nei.options.keys.recipe.next_machine":
            case "nei.options.keys.recipe.prev_recipe":
            case "nei.options.keys.recipe.next_recipe":
            case "nei.options.keys.gui.getprevioussearch":
            case "nei.options.keys.gui.getnextsearch":
            case "nei.options.keys.gui.prev":
            case "nei.options.keys.gui.next":
            case "nei.options.keys.gui.hide":
            case "nei.options.keys.gui.overlay":
            case "nei.options.keys.gui.findit.find_item":
            case "nei.options.keys.gui.enchant":
            case "nei.options.keys.gui.search":
            case "nei.options.keys.bookmark.favorite":
            case "nei.options.keys.bookmark.favorite_item":
            case "nei.options.keys.bookmark.add":
            case "nei.options.keys.bookmark.remove_recipe":
            case "nei.options.keys.bookmark.hide":
            case "nei.options.keys.bookmark.open_crafting_tree":
            case "nei.options.keys.bookmark.pull_items":
            case "nei.options.keys.bookmark.chat_link":
            case "nei.options.keys.copy.oredict":
            case "nei.options.keys.copy.identifier":
                return Context.INVENTORY;
            default:
                return Context.UNKNOWN;
        }
    }

    static boolean compatible(String a, String b, boolean zoomPriority) {
        Context first = context(a);
        Context second = context(b);
        if (first != second && first != Context.UNKNOWN && second != Context.UNKNOWN) return true;
        return paired(a, b, zoomPriority) || paired(b, a, zoomPriority);
    }

    // Controlling sees the base key but misses NEI modifier, hover and focus checks.
    private static boolean paired(String a, String b, boolean zoomPriority) {
        return switch (a) {
            // Dashboard gets the wheel while the editor has focus. Camera rotation needs gameplay focus.
            case "key.anextratouch.free_look" -> b.equals("key.dashboard.size_modifier");
            case "key.sneak" -> b.equals("waila.keybind.showadvanced");
            // Crafting groups require an empty hover. FindIt requires a stack.
            case "nei.options.keys.bookmark.open_crafting_tree" -> b.equals("nei.options.keys.gui.findit.find_item");
            // The recipe widget consumes Shift+F on cycling ingredients before the item panel handles it.
            case "nei.options.keys.bookmark.favorite_item" -> b.equals("nei.options.keys.bookmark.favorite");
            // Focused search fields consume history navigation before recipe screen hotkeys.
            case "nei.options.keys.gui.getprevioussearch" -> b.equals("nei.options.keys.recipe.prev_machine");
            case "nei.options.keys.gui.getnextsearch" -> b.equals("nei.options.keys.recipe.next_machine");
            case "nei.options.keys.gui.search" -> b.equals("nei.options.keys.bookmark.favorite")
                || b.equals("nei.options.keys.bookmark.favorite_item");
            case "nei.options.keys.gui.craft_items" -> b.equals("nei.options.keys.copy.name");
            case "nei.options.keys.gui.enchant" -> b.equals("nei.options.keys.copy.identifier");
            case "nei.options.keys.bookmark.add" -> b.equals("nei.options.keys.bookmark.remove_recipe");
            case "nei.options.keys.gui.next_tooltip" -> b.equals("key.chromatictooltips.next_page");
            case "nei.options.keys.itemzoom.toggle" -> zoomPriority
                && (b.equals("nei.options.keys.gui.next_tooltip") || b.equals("key.chromatictooltips.next_page"));
            default -> false;
        };
    }
}
