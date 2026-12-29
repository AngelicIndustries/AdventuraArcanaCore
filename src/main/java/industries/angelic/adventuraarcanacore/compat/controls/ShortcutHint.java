package industries.angelic.adventuraarcanacore.compat.controls;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.EnumChatFormatting;

import org.lwjgl.input.Keyboard;

import cpw.mods.fml.common.Loader;

/** Extra gestures read by the mods themselves, without a separate binding in Controls. */
public enum ShortcutHint {

    CAMERA("key.freecam.toggle"),
    DROP("key.drop"),
    BOOKMARK("nei.options.keys.bookmark.add"),
    PULL("nei.options.keys.bookmark.pull_items"),
    LINK("nei.options.keys.bookmark.chat_link"),
    TREE("nei.options.keys.bookmark.open_crafting_tree"),
    OVERLAY("nei.options.keys.gui.overlay"),
    CRAFT("nei.options.keys.gui.craft_items"),
    SIZE("key.dashboard.size_modifier"),
    OPACITY("key.dashboard.opacity_modifier"),
    RESET("key.dashboard.reset"),
    FREE_MOVE("key.dashboard.free_move_modifier"),
    SNAP("key.dashboard.snap");

    // Controlling's KeyEntry already implements this getter.
    public interface Entry {

        KeyBinding getKeybinding();
    }

    public interface Host {

        void aac$hoverShortcut(ShortcutHint hint, String title, GuiButton button, int code);
    }

    private static final String TRIPODS = "1-9";
    private static final Map<String, ShortcutHint> BY_ID = new HashMap<>();
    static {
        for (ShortcutHint hint : values()) BY_ID.put(hint.id, hint);
    }

    private final String id;

    ShortcutHint(String id) {
        this.id = id;
    }

    public static ShortcutHint forBinding(KeyBinding binding) {
        ShortcutHint hint = BY_ID.get(binding.getKeyDescription());
        if (hint == null || binding.getKeyCode() == 0) return null;
        if (hint == DROP && !Loader.isModLoaded("NotEnoughItems")) return null;
        // Freecam and the inventory drop handler listen to keyboard events only.
        if ((hint == CAMERA || hint == DROP) && binding.getKeyCode() < 0) return null;
        return hint;
    }

    private String boundKey() {
        for (KeyBinding binding : Minecraft.getMinecraft().gameSettings.keyBindings) {
            if (id.equals(binding.getKeyDescription()) && binding.getKeyCode() != 0)
                return GameSettings.getKeyDisplayString(binding.getKeyCode());
        }
        return null;
    }

    public List<String> lines(String title, String button, int code) {
        List<String> lines = new ArrayList<>();
        lines.add(title);
        for (Gesture gesture : gestures(button, code)) {
            lines.add(EnumChatFormatting.WHITE + gesture.keys + "  " + EnumChatFormatting.GRAY + text(gesture.action));
        }
        return lines;
    }

    // For key searches use Controlling's resolved display name, even before the row has been drawn.
    // For action searches only the descriptions matter.
    public static boolean matches(KeyBinding binding, String query, String displayName) {
        ShortcutHint hint = forBinding(binding);
        if (hint == null) return false;
        boolean byKey = displayName != null;
        String needle = query.trim()
            .toLowerCase(Locale.ROOT);
        if (byKey) needle = needle.replace(" ", "");
        if (needle.isEmpty()) return false;
        for (Gesture gesture : hint.gestures(byKey ? displayName : "", binding.getKeyCode())) {
            if (byKey) {
                if (gesture.matchesKeys(needle)) return true;
            } else if (text(gesture.action).toLowerCase(Locale.ROOT)
                .contains(needle)) return true;
        }
        return false;
    }

    static final class Gesture {

        final String keys;
        final String action;

        Gesture(String keys, String action) {
            this.keys = keys;
            this.action = action;
        }

        boolean matchesKeys(String needle) {
            String compact = keys.toLowerCase(Locale.ROOT)
                .replace(" ", "");
            if (compact.contains(needle)) return true;
            if (!"tripod".equals(action)) return false;
            String prefix = compact.substring(0, compact.length() - TRIPODS.length());
            for (int i = 1; i <= 9; i++) {
                if ((prefix + i).contains(needle)) return true;
            }
            return false;
        }
    }

    private List<Gesture> gestures(String button, int code) {
        List<Gesture> lines = new ArrayList<>(3);
        String key = GameSettings.getKeyDisplayString(code);
        boolean mac = Minecraft.isRunningOnMac;
        String shift = code == Keyboard.KEY_LSHIFT || code == Keyboard.KEY_RSHIFT ? "" : "Shift + ";
        String ctrl = controlPrefix(code, mac);
        switch (this) {
            case CAMERA:
                // Freecam honors Controlling's extra modifier. NEI and the editor read raw codes.
                String combo = EnumChatFormatting.getTextWithoutFormattingCodes(button);
                if (combo.startsWith("[ ") && combo.endsWith(" ]")) combo = combo.substring(2, combo.length() - 2);
                add(lines, "tripod", combo, TRIPODS);
                add(lines, "speed", text("wheel"));
                break;
            case DROP:
                if (!shift.isEmpty()) add(lines, "stack", ctrl + key);
                add(lines, "all", shift + key);
                break;
            case BOOKMARK:
                if (!shift.isEmpty()) add(lines, "count", ctrl + key);
                if (!ctrl.isEmpty()) add(lines, "recipe", shift + key);
                add(lines, "both", ctrl + shift + key);
                break;
            case PULL:
                add(lines, "pull", shift + key);
                break;
            case LINK:
                add(lines, "link", ctrl + shift + key);
                break;
            case TREE:
                add(lines, "tree", shift + key);
                break;
            case OVERLAY:
                if (!ctrl.isEmpty()) add(lines, "fill", shift + key);
                add(lines, "quantity", ctrl + shift + key);
                break;
            case CRAFT:
                add(lines, "craft", ctrl + shift + key);
                break;
            case SIZE:
                add(lines, "size", key, text("wheel"));
                add(lines, "resetSize", key, RESET.boundKey());
                break;
            case OPACITY:
                add(lines, "opacity", key, text("wheel"));
                add(lines, "resetOpacity", key, RESET.boundKey());
                break;
            case RESET:
                add(lines, "position", key);
                add(lines, "resetSize", SIZE.boundKey(), key);
                add(lines, "resetOpacity", OPACITY.boundKey(), key);
                break;
            case FREE_MOVE:
                add(lines, "free", key, text("drag"));
                break;
            case SNAP:
                add(lines, "snap", key, text("drag"));
                break;
        }
        return lines;
    }

    static String controlPrefix(int code, boolean mac) {
        if (mac) return code == Keyboard.KEY_LMETA || code == Keyboard.KEY_RMETA ? "" : "Cmd + ";
        return code == Keyboard.KEY_LCONTROL || code == Keyboard.KEY_RCONTROL ? "" : "Ctrl + ";
    }

    private static String text(String name) {
        return I18n.format("adventuraarcanacore.controls.hint." + name);
    }

    private static void add(List<Gesture> lines, String action, String... parts) {
        for (String part : parts) if (part == null) return;
        lines.add(new Gesture(String.join(" + ", parts), action));
    }
}
