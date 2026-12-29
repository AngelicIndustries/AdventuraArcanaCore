package industries.angelic.adventuraarcanacore.compat.config;

import java.io.File;
import java.util.Locale;
import java.util.regex.Pattern;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

/** A view of LLibrary's live preferences. Only LLibrary reads and writes the binary file. */
public final class LLibrarySettings extends Configuration {

    public interface Source {

        NBTTagCompound aac$serialize();

        void aac$deserialize(NBTTagCompound data);

        void aac$load();

        void aac$save();
    }

    private static final Pattern ARGB = Pattern.compile("[0-9A-Fa-f]{8}");
    private static LLibrarySettings current;
    private final Source source;
    private final Property effects = option("general", "patreonEffects", true);
    private final Property updates = option("general", "versionCheck", true);
    private final Property tabs = option("general", "tabsAlwaysVisible", false);
    private final Property left = option("general", "tabsLeftSide", true);
    private final Property dark = option("theme", "darkMode", false);
    private final Property accent = get("theme", "accentColor", "FF038288")
        .setLanguageKey("adventuraarcanacore.llibrary.accentColor")
        .setValidationPattern(ARGB);

    LLibrarySettings(Source source) {
        this.source = source;
        readValues();
    }

    private Property option(String group, String name, boolean value) {
        return get(group, name, value).setLanguageKey("adventuraarcanacore.llibrary." + name);
    }

    public static void sync(Source source) {
        if (current == null) current = new LLibrarySettings(source);
        else if (current.source == source) current.readValues();
    }

    static LLibrarySettings current() {
        return current;
    }

    public static boolean isAccent(Property property) {
        return current != null && current.accent == property;
    }

    private void readValues() {
        NBTTagCompound data = source.aac$serialize();
        effects.set(data.getBoolean("patreonEffects"));
        updates.set(data.getBoolean("versionCheck"));
        tabs.set(data.getBoolean("tabsAlwaysVisible"));
        left.set(data.getBoolean("tabsLeftSide"));
        dark.set("dark".equals(data.getString("colorMode")));
        accent.set(String.format(Locale.ROOT, "%08X", data.getInteger("accentColor")));
    }

    @Override
    public File getConfigFile() {
        return new File("llibrary", "config.dat");
    }

    @Override
    public void load() {
        source.aac$load();
    }

    @Override
    public void save() {
        String color = accent.getString()
            .trim();
        NBTTagCompound data = source.aac$serialize();
        data.setBoolean("patreonEffects", effects.getBoolean());
        data.setBoolean("versionCheck", updates.getBoolean());
        data.setBoolean("tabsAlwaysVisible", tabs.getBoolean());
        data.setBoolean("tabsLeftSide", left.getBoolean());
        data.setString("colorMode", dark.getBoolean() ? "dark" : "light");
        // With Carbon validation disabled, leave a malformed color at its last native value.
        if (ARGB.matcher(color)
            .matches()) data.setInteger("accentColor", (int) Long.parseLong(color, 16));
        source.aac$deserialize(data);
        source.aac$save();
    }
}
