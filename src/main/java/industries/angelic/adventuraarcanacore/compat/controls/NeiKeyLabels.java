package industries.angelic.adventuraarcanacore.compat.controls;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;

import org.lwjgl.input.Keyboard;

import codechicken.nei.util.NEIKeyboardUtils;

/** NEI checks these modifiers itself even when Controlling stores only the base key. */
public final class NeiKeyLabels {

    public static final String DISPLAY = "Lcom/blamejared/controlling/keybinding/ComboKeyBinding;controlling$getDisplayName()Ljava/lang/String;";

    private NeiKeyLabels() {}

    static String modifier(String id) {
        switch (id) {
            case "nei.options.keys.bookmark.favorite":
            case "nei.options.keys.bookmark.favorite_item":
            case "nei.options.keys.bookmark.remove_recipe":
            case "nei.options.keys.gui.craft_items":
            case "nei.options.keys.itemzoom.toggle":
                return "Shift";
            case "nei.options.keys.bookmark.chat_link":
            case "nei.options.keys.copy.name":
            case "nei.options.keys.copy.identifier":
            case "nei.options.keys.copy.oredict":
                return "Ctrl";
            default:
                return null;
        }
    }

    public static String action(String id, String label) {
        String modifier = modifier(id);
        if (modifier == null) return label;
        String suffix = " (" + modifier + " +)";
        return label.endsWith(suffix) ? label.substring(0, label.length() - suffix.length()) : label;
    }

    public static String button(KeyBinding binding, String original) {
        int code = binding.getKeyCode();
        if (code == Keyboard.KEY_NONE) return original;
        String id = binding.getKeyDescription();
        String modifier = modifier(id);
        if (modifier == null) return original;
        // NEI reads the raw code, ignoring Controlling's optional modifier. Never prefix a combo twice.
        String key = GameSettings.getKeyDisplayString(code);
        if (NEIKeyboardUtils.isHashKey(code) && acceptsBareModifier(id, code, Minecraft.isRunningOnMac)) return key;
        if ("Ctrl".equals(modifier) && Minecraft.isRunningOnMac) modifier = "Cmd";
        return modifier + " + " + key;
    }

    // isHashDown accepts any modifier by itself. Crafting and chat explicitly check Shift and Ctrl instead.
    static boolean acceptsBareModifier(String id, int code, boolean mac) {
        if ("nei.options.keys.gui.craft_items".equals(id))
            return code == Keyboard.KEY_LSHIFT || code == Keyboard.KEY_RSHIFT;
        if ("nei.options.keys.bookmark.chat_link".equals(id)) {
            if (mac) return code == Keyboard.KEY_LMETA || code == Keyboard.KEY_RMETA;
            return code == Keyboard.KEY_LCONTROL || code == Keyboard.KEY_RCONTROL;
        }
        return true;
    }
}
