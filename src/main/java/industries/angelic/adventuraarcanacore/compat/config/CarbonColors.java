package industries.angelic.adventuraarcanacore.compat.config;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.regex.Pattern;

import net.minecraftforge.common.config.Property;

import carbonconfiglib.gui.api.node.INode;
import carbonconfiglib.gui.base.widgets.CarbonEditBox;
import industries.angelic.adventuraarcanacore.core.PatchSwitches;

/** Keep the original Forge representation when Carbon creates a temporary text editor. */
public final class CarbonColors {

    public static final Pattern ARGB = Pattern.compile("[0-9A-Fa-f]{8}");
    private static final Map<INode, ColorFormat> colors = new WeakHashMap<>();

    private CarbonColors() {}

    public static ColorFormat format(Property property, String path) {
        if (property.isList() || !AngelColorPicker.available()) return null;
        Class<?> entry = property.getConfigEntryClass();
        String type = entry == null ? "" : entry.getName();
        if (property.getValidationPattern() == ARGB || LLibrarySettings.isAccent(property)
            || type.equals("industries.angelic.angellib.gui.ColorEntry")) return ColorFormat.ARGB;

        if (property.getType() == Property.Type.STRING
            && (path.equals("angelica.angelica-modules.cfg.general.menuBlurGradientTopColor")
                || path.equals("angelica.angelica-modules.cfg.general.menuBlurGradientBottomColor")))
            return ColorFormat.ARGB;
        if (property.getType() == Property.Type.STRING
            && (path.equals("modularui2.modularui2.cfg.general.debugOutlineColor")
                || path.equals("modularui2.modularui2.cfg.general.debugTextColor")))
            return ColorFormat.MODULAR_ARGB;
        if (path.startsWith("findit.") && path.endsWith(".general.ItemHighlightingColor")) return ColorFormat.ARGB;
        if (path.startsWith("bogosorter.") && path.endsWith(".general.buttonColor")) return ColorFormat.DECIMAL_ARGB;
        if (!AngelColorPicker.rgbAvailable()) return null;
        if (property.getType() == Property.Type.INTEGER
            && (path.equals("BiblioCraft.BiblioCraft.cfg.text colors.ReadingGlassesTextColor")
                || NetherColors.biome(path, property.getName()) != null))
            return ColorFormat.DECIMAL_RGB;
        if (path.equals("dashboard.editor.cfg.editor.hotbarNumberRGB") && PatchSwitches.enabled("dashboardHotbarRGB"))
            return ColorFormat.HOTBAR_RGB;
        if (path.startsWith("BetterAchievements.") && path.endsWith(".general." + property.getName())) {
            return switch (property.getName()) {
                case "canUnlockArrowColour", "cantUnlockArrowColour", "completeArrowColour" -> ColorFormat.ARROW_RGB;
                default -> null;
            };
        }
        if (type.equals("industries.angelic.angellib.gui.ColorEntry$BareRgb")
            || path.startsWith("duradisplay.") && path.endsWith(".color.Color")) return ColorFormat.BARE_RGB;
        if (type.equals("industries.angelic.angellib.gui.ColorEntry$Rgb")) {
            if (property.getType() == Property.Type.INTEGER) return ColorFormat.DECIMAL_RGB;
            return property.getDefault()
                .startsWith("0x") ? ColorFormat.HEX_RGB : ColorFormat.HASH_RGB;
        }
        if (path.startsWith("Waila.") && path.contains(".general.waila.cfg.")) {
            return switch (property.getName()) {
                case "waila.cfg.bgcolor", "waila.cfg.fontcolor", "waila.cfg.gradient1", "waila.cfg.gradient2" -> ColorFormat.DECIMAL_RGB;
                default -> null;
            };
        }
        return null;
    }

    public static void register(INode node, ColorFormat format) {
        if (format != null) colors.put(node, format);
    }

    public static ColorFormat format(INode node) {
        return colors.get(node);
    }

    public static int color(CarbonEditBox field, ColorFormat format) {
        return preview(
            format,
            field.getState()
                .getValue());
    }

    private static int preview(ColorFormat format, String value) {
        if (format == ColorFormat.HOTBAR_RGB && value.isEmpty()) return 0xFF000000 | HotbarColor.legacy();
        return format.parse(value);
    }

    public static void edit(CarbonEditBox field, ColorFormat format, Runnable beginEdit) {
        String current = field.getState()
            .getValue();
        if (!format.canPick(current)) return;
        int original = preview(format, current);
        AngelColorPicker.open(original, format.alpha, value -> {
            if (value == original) return;
            if (!field.isActive()) beginEdit.run();
            field.getState()
                .setValue(format.format(value));
        });
    }
}
