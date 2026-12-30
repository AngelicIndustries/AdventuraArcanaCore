package industries.angelic.adventuraarcanacore.compat.config;

import java.io.File;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

import codechicken.lib.config.ConfigFile;
import codechicken.lib.config.ConfigTag;
import codechicken.nei.ItemList;
import codechicken.nei.ItemPanels;
import codechicken.nei.ItemZoom;
import codechicken.nei.ItemsPanelGrid;
import codechicken.nei.NEIClientConfig;
import codechicken.nei.SearchField;
import codechicken.nei.config.GuiOptionList;
import codechicken.nei.config.OptionList;
import codechicken.nei.config.OptionOpenGui;
import industries.angelic.adventuraarcanacore.compat.nei.NeiColor;

/** A view of NEI's global client tags. World data, shortcuts and custom editors stay with NEI. */
final class NeiSettings extends Configuration {

    private static final String PREFIX = "adventuraarcanacore.nei.";
    private final Map<String, Property> options = new LinkedHashMap<>();
    private final Map<String, String> previous = new LinkedHashMap<>();

    NeiSettings() {
        toggle("inventory", "widgetsenabled", true);
        toggle("inventory", "showItemQuantityWidget", true);
        toggle("inventory", "dynamicFontSize", true);
        toggle("inventory", "disableMouseScrollTransfer", false);
        toggle("inventory", "invertMouseScrollTransfer", false);
        bind("itempanelScale", get("inventory", "itempanelScale", 100, "", 1, 1000));

        color("inventory", "craftablesColor", NeiColor.CRAFTABLES);
        color("inventory", "expandedColor", NeiColor.EXPANDED);
        color("inventory", "collapsedColor", NeiColor.COLLAPSED);

        toggle("search", "search.widgetPosition", true);
        toggle("search", "search.hideUntilSearching", false);
        toggle("search", "search.quoteDropItemName", true);
        choice("search", "search.widgetAutofocus", 0, "Off", "On", "Extended");
        choice("search", "search.patternMode", 1, "Plain", "Extended", "Regex", "Extended+");

        choice("tooltips", "itemIDs", 1, "Hidden", "Auto", "Shown");
        toggle("tooltips", "showHotkeys", true);
        toggle("tooltips", "hotkeysHelpText", true);
        toggle("tooltips", "tooltip.showFluidTemperature", true);
        toggle("tooltips", "tooltip.showFluidState", true);
        toggle("tooltips", "guirecipe.cycledIngredientsTooltip", true);

        toggle("itemzoom", "itemzoom.enabled", true);
        toggle("itemzoom", "itemzoom.neiOnly", false);
        toggle("itemzoom", "itemzoom.onlySolid", false);
        toggle("itemzoom", "itemzoom.showName", true);
        color("itemzoom", "nameColor", NeiColor.NAME);
        toggle("itemzoom", "itemzoom.helpText", true);
        choice("itemzoom", "itemzoom.preferredSide", 0, "Auto", "Left", "Right");
        bind("itemzoom.zoom", get("itemzoom", "zoom", 500, "", ItemZoom.MIN_ZOOM, ItemZoom.MAX_ZOOM));

        toggle("bookmarks", "bookmarks.enabled", true);
        toggle("bookmarks", "bookmarks.worldSpecific", false);
        toggle("bookmarks", "bookmarks.animation", true);
        choice("bookmarks", "bookmarks.recipeTooltipsMode", 1, "Never", "Horizontal", "Vertical", "Always");
        choice("bookmarks", "bookmarks.showRecipeMarkerMode", 0, "None", "Text", "Background");
        bind("bookmarks.maxVerticalTooltipRows", get("bookmarks", "maxVerticalTooltipRows", 12, "", 0, 50));
        color("bookmarks", "recipeMarkerColor", NeiColor.MARKER);
        toggle("bookmarks", "bookmarks.showRecipeHandlerIcon", false);
        toggle("bookmarks", "bookmarks.ignorePotionOverlap", false);
        toggle("bookmarks", "bookmarks.bookmarkItemsWithRecipe", true);
        toggle("bookmarks", "bookmarks.bookmarkRecipeWithCount", false);
        toggle("bookmarks", "bookmarks.craftingTreeZoomWithoutModifier", false);

        toggle("history", "history.enabled", true);
        color("history", "color", NeiColor.HISTORY);
        bind("history.useRows", get("history", "useRows", 2, "", 1, 5));
        toggle("history", "history.worldSpecific", false);
        toggle("history", "history.save", false);

        for (String category : getCategoryNames()) setCategoryLanguageKey(category, PREFIX + category);
        refresh();
    }

    private void toggle(String category, String path, boolean value) {
        bind(path, get(category, path.substring(path.lastIndexOf('.') + 1), value));
    }

    private void choice(String category, String path, int index, String... values) {
        bind(path, get(category, path.substring(path.lastIndexOf('.') + 1), values[index]).setValidValues(values));
    }

    private void color(String category, String name, NeiColor color) {
        bind(color.path, get(category, name, color.defaultValue).setValidationPattern(CarbonColors.ARGB));
    }

    private void bind(String path, Property property) {
        String key = "inventory." + path;
        if (NEIClientConfig.global.config.containsTag(key)) {
            String label = path.startsWith("bookmarks.") || path.startsWith("history.") ? path : property.getName();
            options.put(key, property.setLanguageKey(PREFIX + label));
        } else {
            property.setShowInGui(false);
        }
    }

    static void addTools(Map<String, Runnable> actions, GuiScreen parent) {
        OptionList list = NEIClientConfig.getOptionList();
        actions.put("nei.options", () -> list.openGui(parent));
        editor(actions, parent, list, "panels", "world.panels");
        editor(actions, parent, list, "sorting", "inventory.itemsort");
        editor(actions, parent, list, "presets", "world.presets");
    }

    private static void editor(Map<String, Runnable> actions, GuiScreen parent, OptionList list, String label,
        String path) {
        if (!(list.getOption(path) instanceof OptionOpenGui option)) return;
        actions.put(PREFIX + label, () -> {
            Minecraft mc = Minecraft.getMinecraft();
            // All three editors cast the current screen to GuiOptionList in their constructors.
            // Give them a parent that returns straight to Carbon on Back or Escape.
            GuiOptionList bridge = new GuiOptionList(parent, list) {

                private boolean returning;

                @Override
                public void initGui() {
                    if (returning) mc.displayGuiScreen(parent);
                    returning = true;
                }
            };
            mc.displayGuiScreen(bridge);
            if (mc.currentScreen != bridge) return;
            option.onClick(0);
            if (mc.currentScreen == bridge) mc.displayGuiScreen(parent);
        });
    }

    @Override
    public File getConfigFile() {
        return new File(NEIClientConfig.configDir, "client.cfg");
    }

    // Hotkeys and NEI's own options screen can change tags between visits.
    void refresh() {
        options.forEach((key, property) -> {
            read(key, property, NEIClientConfig.getSetting(key));
            previous.put(key, property.getString());
        });
    }

    private static void read(String key, Property property, ConfigTag tag) {
        String[] values = property.getValidValues();
        if (property.getValidationPattern() == CarbonColors.ARGB) {
            int argb = NeiColor.find(key)
                .argb(tag.getHexValue());
            property.set(String.format(Locale.ROOT, "%08X", argb));
        } else if (values == null || values.length == 0) property.set(tag.getValue());
        else {
            int index = tag.getIntValue();
            property.set(index >= 0 && index < values.length ? values[index] : property.getDefault());
        }
    }

    @Override
    public void load() {
        // Carbon restored client.cfg. Apply only this page's tags, keeping unrelated live settings.
        ConfigFile backup = new ConfigFile(getConfigFile());
        refresh();
        options.forEach((key, property) -> {
            ConfigTag tag = backup.getTag(key, false);
            if (tag != null && tag.value != null) read(key, property, tag);
        });
        apply(true);
    }

    @Override
    public void save() {
        apply(false);
    }

    private void apply(boolean restoring) {
        boolean changed = false;
        boolean filter = false;
        boolean bookmarks = false;
        boolean history = false;
        for (Map.Entry<String, Property> entry : options.entrySet()) {
            String key = entry.getKey();
            Property property = entry.getValue();
            String value = property.getString();
            if (value.equals(previous.get(key))) continue;
            String[] choices = property.getValidValues();
            if (property.getValidationPattern() == CarbonColors.ARGB) {
                if (!CarbonColors.ARGB.matcher(value)
                    .matches()) continue;
                value = NeiColor.find(key)
                    .encode(Integer.parseUnsignedInt(value, 16));
            } else if (choices != null && choices.length > 0) {
                int index = Arrays.asList(choices)
                    .indexOf(value);
                if (index < 0) continue;
                value = Integer.toString(index);
            } else if (property.getType() == Property.Type.INTEGER) {
                if (!property.isIntValue() || property.getInt() < Integer.parseInt(property.getMinValue())
                    || property.getInt() > Integer.parseInt(property.getMaxValue())) continue;
            } else if (!property.isBooleanValue()) continue;
            // ConfigTag.setValue rewrites the whole file for each edit. Flush the batch once.
            NEIClientConfig.getSetting(key).value = value;
            changed = true;
            if ("inventory.itempanelScale".equals(key)) ItemsPanelGrid.updateScale();
            if ("inventory.search.patternMode".equals(key)) SearchField.searchParser.clearCache();
            if (key.startsWith("inventory.search.")) filter = true;
            if (key.equals("inventory.bookmarks.worldSpecific")) bookmarks = true;
            if (key.equals("inventory.history.worldSpecific") || key.equals("inventory.history.save")) history = true;
        }
        if (changed || restoring) NEIClientConfig.global.config.saveConfig();
        if (Minecraft.getMinecraft().theWorld != null && NEIClientConfig.getWorldPath() != null) {
            if (filter) ItemList.updateFilter.restart();
            // Match NEI's own switches once per panel, after all related edits have landed.
            if (bookmarks) {
                ItemPanels.bookmarkPanel.save();
                ItemPanels.bookmarkPanel.load();
            }
            if (history) {
                ItemPanels.itemPanel.historyPanel.save();
                ItemPanels.itemPanel.historyPanel.load();
            }
        }
        refresh();
    }
}
