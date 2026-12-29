package industries.angelic.adventuraarcanacore.compat.config;

import java.io.File;
import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

import industries.angelic.adventuraarcanacore.AdventuraArcanaCore;

/** A Forge view of Plant Mega Pack's settings.cfg. Only PMP reads and writes its colon-separated file. */
public final class PmpSettings extends Configuration {

    public interface Source {

        File aac$optionsFile();

        void aac$loadOptions();

        void aac$saveOptions();
    }

    private static PmpSettings current;
    private final Source source;
    private final Map<Field, String> categories = new LinkedHashMap<>();

    public static void attach(Source source) {
        try {
            current = new PmpSettings(source);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            AdventuraArcanaCore.LOG.warn("Cannot expose Plant Mega Pack settings in Carbon", failure);
        }
    }

    static PmpSettings current() {
        return current;
    }

    // The original menu can change options while Carbon's file list remains open.
    public static void refresh(Source source) {
        if (current != null && current.source == source) current.readValues();
    }

    PmpSettings(Source source) throws ReflectiveOperationException {
        this.source = source;
        defineOptions();
        readValues();
    }

    // Match the live editors. PMP's older PMPOptions enum has different slider limits.
    private void defineOptions() throws NoSuchFieldException {
        toggle("content", "contentAquatic", true);
        toggle("content", "contentChestSeeds", true);
        toggle("content", "contentCraftingBambooBlocks", true);
        toggle("content", "contentCrops", true);
        toggle("content", "contentWallBracketExtra", false);

        toggle("plants", "plantBambooFallsWhenBroken", true);
        toggle("plants", "plantEffectPoison", false);
        toggle("plants", "plantEffectThorns", true);
        toggle("plants", "plantSolidShelfEpiphytes", true);

        toggle("tooltips", "tooltipAttributes", true);
        toggle("tooltips", "tooltipCategory", true);
        toggle("tooltips", "tooltipGrowthStages", true);
        toggle("tooltips", "tooltipLatinName", true);

        toggle("worldgen", "worldgenCoralReefs", true);
        toggle("worldgen", "worldgenSpawnAtFullGrowth", false);
        toggle("worldgen", "worldgenVillageCrops", true);
        toggle("worldgen", "worldgenVillagePlants", true);
        for (String dimension : new String[] { "Overworld", "Nether", "End", "Sky" }) {
            boolean surface = "Overworld".equals(dimension);
            number("worldgen", "worldgen" + dimension + "Rate", surface ? 90 : 50, 0, 100);
            number("worldgen", "worldgen" + dimension + "Passes", surface ? 8 : 4, 1, 24);
        }

        for (String powder : new String[] { "Conditioner", "Defoliant", "Fertilizer" }) {
            number("powders", "powder" + powder + "Radius", 2, 1, 4);
            number("powders", "powder" + powder + "Strength", 90, 1, 100);
        }

        number("salves", "salveHealthHeartsHealed", 20, 2, 100);
        for (String salve : new String[] { "FireResist", "NightVision", "Strength", "Swiftness", "WaterBreathing" }) {
            number("salves", "salve" + salve + "Duration", 30, 10, 120);
        }
    }

    private void toggle(String category, String key, boolean fallback) throws NoSuchFieldException {
        bind(category, get(category, key, fallback));
    }

    private void number(String category, String key, int fallback, int min, int max) throws NoSuchFieldException {
        bind(category, get(category, key, fallback, "", min, max));
    }

    private void bind(String category, Property property) throws NoSuchFieldException {
        String key = property.getName();
        property.setLanguageKey("option." + key);
        property.setRequiresMcRestart("content".equals(category));
        categories.put(
            source.getClass()
                .getField(key),
            category);
    }

    private Property option(Field field, String category) {
        return getCategory(category).get(field.getName());
    }

    private void readValues() {
        try {
            for (Map.Entry<Field, String> entry : categories.entrySet()) {
                Field field = entry.getKey();
                option(field, entry.getValue()).set(
                    field.get(source)
                        .toString());
            }
        } catch (IllegalAccessException failure) {
            throw new IllegalStateException(failure);
        }
    }

    @Override
    public File getConfigFile() {
        return source.aac$optionsFile();
    }

    @Override
    public void load() {
        source.aac$loadOptions();
        // Give ConfigBackup fresh properties so it can detect changes that require a restart.
        for (String name : getCategoryNames()) getCategory(name).clear();
        try {
            defineOptions();
        } catch (NoSuchFieldException failure) {
            throw new IllegalStateException(failure);
        }
        readValues();
    }

    @Override
    public void save() {
        try {
            for (Map.Entry<Field, String> entry : categories.entrySet()) {
                Field field = entry.getKey();
                Property property = option(field, entry.getValue());
                if (field.getType() == boolean.class) field.setBoolean(source, property.getBoolean());
                else field.setInt(source, property.getInt());
            }
        } catch (IllegalAccessException failure) {
            throw new IllegalStateException(failure);
        }
        source.aac$saveOptions();
    }
}
