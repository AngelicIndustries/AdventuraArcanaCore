package industries.angelic.adventuraarcanacore.compat.config;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraftforge.common.config.ConfigCategory;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

import carbonconfiglib.api.ISuggestionProvider.Suggestion;
import carbonconfiglib.gui.api.node.ConfigPath;
import carbonconfiglib.gui.api.node.IConfigNode;
import carbonconfiglib.gui.impl.forge.ForgeFolder;
import carbonconfiglib.gui.impl.forge.ForgeLeaf;
import carbonconfiglib.gui.impl.forge.ForgeRoot;
import cpw.mods.fml.common.Loader;
import industries.angelic.adventuraarcanacore.core.PatchSwitches;
import industries.angelic.adventuraarcanacore.gui.PatchGroup;

/** Keep Carbon's original paths, property editors and save callbacks, including for virtual folders. */
public final class ConfigTree extends ForgeRoot {

    private final List<IConfigNode> folders = new ArrayList<>();

    public ConfigTree(Configuration config, String mod, String file) {
        super(config, file, new ConfigPath(mod, file));
        if ("NotEnoughItems".equals(mod) && config instanceof NeiSettings nei) nei.refresh();
        ConfigPath root = new ConfigPath(mod, file);
        String prefix = "adventuraarcanacore.settings/" + mod + "/" + relativeFile(config.getConfigFile()) + "/";
        boolean filter = PatchSwitches.enabled("carbonVisibility");
        boolean labels = PatchSwitches.enabled("carbonLabels");
        Folder torches = null;
        List<IConfigNode> torchKinds = new ArrayList<>();
        for (String name : config.getCategoryNames()) {
            ConfigCategory category = config.getCategory(name);
            if (filter && !visible(category)) continue;
            Set<String> keys = new LinkedHashSet<>();
            for (Property property : category.getOrderedValues()) {
                if (!filter || property.showInGui()) keys.add(property.getName());
            }
            if (mod.equals("dashboard") && name.equals("editor") && keys.contains("hotbarNumberRGB")) {
                keys.remove(PatchSwitches.enabled("dashboardHotbarRGB") ? "hotbarNumberColor" : "hotbarNumberRGB");
            }
            if (filter && keys.isEmpty() && !category.isEmpty()) continue;
            boolean group = labels && mod.equals("mobrewind")
                && name.equals("mobs")
                && PatchSwitches.enabled("carbonMobGroups");
            Folder folder = new Folder(
                category,
                root.append(name),
                prefix + name,
                mod + ".config." + name,
                group,
                keys,
                labels);
            if ("adventuraarcanacore".equals(mod)) {
                if ("torches".equals(name)) torches = folder;
                if (name.startsWith("torches.")) {
                    torchKinds.add(folder);
                    continue;
                }
            }
            folders.add(folder);
        }
        // Match the nested Forge page while keeping the original paths for saves and backups.
        if (torches == null) folders.addAll(torchKinds);
        else torches.getChildren()
            .addAll(torchKinds);
    }

    public static void resetVisible(Configuration config, String mod) {
        for (String name : config.getCategoryNames()) {
            ConfigCategory category = config.getCategory(name);
            if (!visible(category)) continue;
            if ("Waila".equals(mod) && name.equals("modules") && PatchSwitches.enabled("carbonWaila")) {
                WailaSettings.resetUnlocked(category);
                continue;
            }
            for (Property property : category.values()) {
                if (property.showInGui()) property.setToDefault();
            }
        }
    }

    static boolean visible(ConfigCategory category) {
        for (ConfigCategory current = category; current != null; current = current.parent) {
            if (!current.showInGui()) return false;
        }
        return true;
    }

    private static String relativeFile(File file) {
        Path base = Loader.instance()
            .getConfigDir()
            .toPath()
            .toAbsolutePath()
            .normalize();
        Path path = file.toPath()
            .toAbsolutePath()
            .normalize();
        if (!base.getRoot()
            .equals(path.getRoot())) return file.getName();
        return base.relativize(path)
            .toString()
            .replace(File.separatorChar, '/');
    }

    // Forge defaults to the raw name, which can coincide with an unrelated translation.
    private static String languageKey(String supplied, String raw, String conventional) {
        return supplied == null || supplied.isEmpty() || supplied.equals(raw) ? conventional : supplied;
    }

    @Override
    public List<IConfigNode> getChildren() {
        return folders;
    }

    private static final class Folder extends ForgeFolder {

        private final ConfigCategory source;
        private final ConfigPath original;
        private final String key;
        private final String nativeKey;
        private final boolean group;
        private final Set<String> keys;
        private final boolean labels;
        private List<IConfigNode> entries;

        Folder(ConfigCategory source, ConfigPath path, String key, String conventional, boolean group, Set<String> keys,
            boolean labels) {
            super(source, path);
            this.keys = keys;
            this.labels = labels;
            this.source = source;
            this.original = path;
            this.key = key;
            this.group = group;
            this.nativeKey = languageKey(source.getLanguagekey(), source.getName(), conventional);
        }

        @Override
        public IChatComponent getName() {
            if (!labels) return super.getName();
            return new ChatComponentText(
                ConfigLabels.current()
                    .label(key + "/title", nativeKey, source.getName()));
        }

        @Override
        public IChatComponent getTooltip() {
            if (!labels) return super.getTooltip();
            String text = ConfigLabels.current()
                .text(key + "/description", nativeKey + ".tooltip");
            return text == null ? super.getTooltip() : new ChatComponentText(text);
        }

        @Override
        public List<IConfigNode> getChildren() {
            if (entries != null) return entries;
            entries = new ArrayList<>();
            if ("adventuraarcanacore.config.patches".equals(nativeKey)) {
                for (Map.Entry<PatchGroup, List<String>> entry : PatchGroup.group(keys)
                    .entrySet()) {
                    List<IConfigNode> leaves = new ArrayList<>();
                    for (String raw : entry.getValue()) leaves.add(leaf(source.get(raw)));
                    PatchGroup page = entry.getKey();
                    entries.add(new GroupFolder(page.id(), page.languageKey(), leaves));
                }
            } else if (group) {
                for (Map.Entry<String, List<String>> entry : MobGroups.byCreature(keys)
                    .entrySet()) {
                    List<IConfigNode> leaves = new ArrayList<>();
                    for (String raw : entry.getValue()) leaves.add(leaf(source.get(raw)));
                    entries.add(new GroupFolder(entry.getKey(), null, leaves));
                }
            } else {
                for (String raw : keys) entries.add(leaf(source.get(raw)));
            }
            if (key.equals("adventuraarcanacore.settings/Waila/Waila.cfg/modules")
                && PatchSwitches.enabled("carbonWaila")) WailaSettings.lockModules(source, original, entries);
            return entries;
        }

        private ForgeLeaf leaf(Property property) {
            String raw = property.getName();
            ConfigPath path = original.append(raw);
            if (!labels) return new ForgeLeaf(property, path);
            // A .lang key cannot contain '='. Shorten only the lookup key, never Forge's property or Carbon's path.
            String biome = raw.indexOf('=') < 0 ? null : NetherColors.biome(path.toPath(), raw);
            return new Leaf(property, path, key + "/" + (biome == null ? raw : biome), nativeKey + "." + raw, group);
        }
    }

    private static final class GroupFolder implements carbonconfiglib.gui.api.node.IConfigFolderNode {

        private final String name;
        private final List<IConfigNode> leaves;

        private final String languageKey;

        GroupFolder(String name, String languageKey, List<IConfigNode> leaves) {
            this.languageKey = languageKey;
            this.name = name;
            this.leaves = leaves;
        }

        @Override
        public String getNodeName() {
            return name.toLowerCase(Locale.ROOT)
                .replace(' ', '_');
        }

        @Override
        public IChatComponent getName() {
            if (languageKey != null) return new net.minecraft.util.ChatComponentTranslation(languageKey);
            String id = getNodeName();
            return new ChatComponentText(
                ConfigLabels.current()
                    .label("mobrewind.config.mobgroup." + id, "entity.mobrewind." + id + ".name", name));
        }

        @Override
        public List<IConfigNode> getChildren() {
            return leaves;
        }
    }

    private static final class Leaf extends ForgeLeaf {

        private final Property source;
        private final String key;
        private final String nativeKey;

        private final String shortKey;

        Leaf(Property source, ConfigPath path, String key, String conventional, boolean group) {
            super(source, path);
            this.nativeKey = key.startsWith("adventuraarcanacore.settings/Waila/Waila.cfg/") && !source.getName()
                .startsWith("waila.cfg.") ? "option." + source.getName()
                    : languageKey(source.getLanguageKey(), source.getName(), conventional);
            this.shortKey = group ? MobGroups.shortKey(source.getName()) : null;
            this.source = source;
            this.key = key;
        }

        @Override
        public IChatComponent getName() {
            String compact = ConfigLabels.current()
                .lookup(shortKey);
            return new ChatComponentText(compact == null ? fullName() : compact);
        }

        private String fullName() {
            return ConfigLabels.current()
                .label(key + "/title", nativeKey, source.getName());
        }

        @Override
        public IChatComponent getTooltip() {
            String text = ConfigLabels.current()
                .text(key + "/description", nativeKey + ".tooltip");
            IChatComponent tip = text == null ? super.getTooltip() : new ChatComponentText(text);
            if (ConfigLabels.current()
                .lookup(shortKey) == null) return tip;
            return new ChatComponentText(fullName() + "\n").appendSibling(tip);
        }

        @Override
        public List<Suggestion> getValidValues() {
            List<Suggestion> choices = super.getValidValues();
            for (int index = 0; index < choices.size(); index++) {
                String value = choices.get(index)
                    .getValue();
                String label = ConfigLabels.current()
                    .text(key + "/value/" + value, nativeKey + "." + value);
                if (label != null) choices.set(index, Suggestion.namedValue(label, value));
            }
            return choices;
        }
    }
}
