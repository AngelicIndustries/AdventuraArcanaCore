package industries.angelic.adventuraarcanacore.compat.config;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraftforge.common.ForgeChunkManager;
import net.minecraftforge.common.ForgeModContainer;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.ModContainer;
import industries.angelic.adventuraarcanacore.AdventuraArcanaCore;
import industries.angelic.adventuraarcanacore.core.PatchSwitches;

public final class CarbonConfigs {

    private CarbonConfigs() {}

    // Work on Carbon's input before it applies its own blacklist and selects GUI factories.
    public static void register(Map<ModContainer, List<Configuration>> registered, boolean fixFiles) {
        Map<String, ModContainer> mods = Loader.instance()
            .getIndexedModList();
        include(registered, mods.get("plantmegapack"), PmpSettings.current());
        include(registered, mods.get("llibrary"), LLibrarySettings.current());
        ModContainer nei = mods.get("NotEnoughItems");
        if (nei != null && PatchSwitches.enabled("carbonNEI")) {
            try {
                include(registered, nei, new NeiSettings());
            } catch (LinkageError | RuntimeException failure) {
                AdventuraArcanaCore.LOG.warn("Cannot expose NEI settings in Carbon", failure);
            }
        }
        ModContainer archaic = mods.get("archaicfix");
        if (archaic != null && PatchSwitches.enabled("carbonArchaicFix")) includeArchaicFix(registered, archaic);
        if (mods.containsKey("gtnhlib")) includeEarlyConfigs(registered, mods);
        if (PatchSwitches.enabled("carbonReload") && PatchSwitches.enabled("carbonWaila")) {
            ModContainer waila = mods.get("Waila");
            if (waila != null && registered.containsKey(waila)) {
                for (Configuration config : registered.get(waila)) {
                    if (config.hasKey("general", "waila.cfg.scale")) WailaSettings.bind(config);
                }
            }
        }
        if (!fixFiles) return;
        includeStatic(registered, mods.get("etfuturum"), "ganymedes01.etfuturum.configuration.ConfigBase");
        includeStatic(registered, mods.get("gaiablossom"), "henrykado.gaiablossom.Config");
        includeStatic(registered, mods.get("lwjgl3ify"), "me.eigenraven.lwjgl3ify.core.Config");

        Map<ModContainer, Map<File, Configuration>> files = new LinkedHashMap<>();
        registered.forEach((mod, configs) -> {
            for (Configuration config : configs) {
                File file = canonical(config.getConfigFile());
                String owner = owner(mod.getModId(), file);
                if (owner == null) continue;
                ModContainer target = mods.getOrDefault(owner, mod);
                files.computeIfAbsent(target, ignored -> new LinkedHashMap<>())
                    .merge(file, config, CarbonConfigs::prefer);
            }
        });
        // Forge creates forge.cfg before Carbon hooks Configuration. Prefer the objects Forge actually reloads.
        ModContainer forge = mods.get("Forge");
        if (forge != null) {
            Map<File, Configuration> configs = files.computeIfAbsent(forge, ignored -> new LinkedHashMap<>());
            includeForge(configs, ForgeModContainer.getConfig());
            includeForge(configs, ForgeChunkManager.getConfig());
        }
        registered.clear();
        files.forEach((mod, entries) -> registered.put(mod, new ArrayList<>(entries.values())));
    }

    private static void include(Map<ModContainer, List<Configuration>> registered, ModContainer mod,
        Configuration config) {
        if (mod == null || config == null) return;
        List<Configuration> files = registered.computeIfAbsent(mod, ignored -> new ArrayList<>());
        if (!files.contains(config)) files.add(config);
    }

    // ArchaicFix constructs this configuration in its core plugin, before Carbon hooks Forge.
    private static void includeArchaicFix(Map<ModContainer, List<Configuration>> registered, ModContainer mod) {
        try {
            Class<?> manager = Class.forName("org.embeddedt.archaicfix.config.ConfigurationManager");
            Field field = manager.getDeclaredField("configs");
            field.setAccessible(true);
            Map<?, ?> configs = (Map<?, ?>) field.get(null);
            Configuration config = (Configuration) configs.get(mod.getModId());
            if (config == null || config.getConfigFile() == null) return;
            // 0.8.2 provides a change listener but only its native editor normally refreshes the fields.
            if (PatchSwitches.enabled("carbonReload")) manager.getMethod("registerBus")
                .invoke(null);
            include(registered, mod, config);
        } catch (ReflectiveOperationException | LinkageError | RuntimeException failure) {
            AdventuraArcanaCore.LOG.warn("Cannot expose ArchaicFix settings in Carbon", failure);
        }
    }

    static void includeForge(Map<File, Configuration> configs, Configuration config) {
        if (config != null && config.getConfigFile() != null) configs.put(canonical(config.getConfigFile()), config);
    }

    public static String eventId(Configuration config, String original) {
        return eventId(config, original, ForgeModContainer.getConfig(), ForgeChunkManager.getConfig());
    }

    static String eventId(Configuration config, String original, Configuration general, Configuration chunks) {
        if (original != null || config == null) return original;
        if (config == general) return "general";
        if (config == chunks) return "chunkLoader";
        return null;
    }

    private static File canonical(File file) {
        try {
            return file.getCanonicalFile();
        } catch (IOException e) {
            return file.getAbsoluteFile();
        }
    }

    // Active mod during construction can be a temporary reader of another mod's file.
    static String owner(String mod, File file) {
        String name = file.getName();
        if ("UpdateCheckLib.cfg".equals(name) && ("etfuturum".equals(mod) || "carbonconfig".equals(mod))) return null;
        if ("llibrary".equals(mod) && "mowziesmobs.cfg".equals(name)) return "mowziesmobs";
        if ("saltymod".equals(mod) && "TwilightForest.cfg".equals(name)) return "TwilightForest";
        if ("netherlicious".equals(mod) && "ids.cfg".equals(name)
            && file.getParentFile() != null
            && "biomesoplenty".equals(
                file.getParentFile()
                    .getName()))
            return "BiomesOPlenty";
        if ("carbonconfig".equals(mod) && "ProjectZuluConfig.cfg".equals(name)) return "ProjectZulu|Core";
        return mod;
    }

    // Repeated loads can be bare readers without the defaults and documentation of the real instance.
    static Configuration prefer(Configuration first, Configuration next) {
        return score(next) > score(first) ? next : first;
    }

    private static int score(Configuration config) {
        int score = 0;
        for (String name : config.getCategoryNames()) {
            for (Property p : config.getCategory(name)
                .values()) {
                score++;
                if (p.comment != null && !p.comment.isEmpty()) score++;
                if (p.requiresMcRestart() || p.requiresWorldRestart()) score++;
            }
        }
        return score;
    }

    private static void includeStatic(Map<ModContainer, List<Configuration>> registered, ModContainer mod,
        String name) {
        if (mod == null) return;
        try {
            for (Field field : Class.forName(name)
                .getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers()) || !Configuration.class.isAssignableFrom(field.getType()))
                    continue;
                field.setAccessible(true);
                Configuration config = (Configuration) field.get(null);
                if (config != null && config.getConfigFile() != null)
                    registered.computeIfAbsent(mod, ignored -> new ArrayList<>())
                        .add(config);
            }
        } catch (ReflectiveOperationException | LinkageError failure) {
            AdventuraArcanaCore.LOG.warn("Could not include early configs from " + name, failure);
        }
    }

    // GTNHLib already knows the owners of configs created before Forge selects a mod.
    @SuppressWarnings("unchecked")
    private static void includeEarlyConfigs(Map<ModContainer, List<Configuration>> registered,
        Map<String, ModContainer> mods) {
        try {
            Class<?> manager = Class.forName("com.gtnewhorizon.gtnhlib.config.ConfigurationManager");
            Field classes = manager.getDeclaredField("modIdToConfigClasses");
            classes.setAccessible(true);
            Map<String, Set<Class<?>>> owners = (Map<String, Set<Class<?>>>) classes.get(null);
            Method getConfig = manager.getMethod("getConfig", Class.class);
            for (Map.Entry<String, Set<Class<?>>> entry : owners.entrySet()) {
                ModContainer owner = mods.get(entry.getKey());
                if (owner == null) continue;
                for (Class<?> type : entry.getValue()) {
                    Configuration config = (Configuration) getConfig.invoke(null, type);
                    if (config == null || config.getConfigFile() == null) continue;
                    if (PatchSwitches.enabled("carbonReload")) {
                        try {
                            GtnhFields.bind(type, config);
                        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
                            AdventuraArcanaCore.LOG
                                .warn("Could not bind Carbon controls for " + type.getName(), failure);
                        }
                    }
                    List<Configuration> files = registered.computeIfAbsent(owner, ignored -> new ArrayList<>());
                    if (files.stream()
                        .noneMatch(
                            other -> config.getConfigFile()
                                .equals(other.getConfigFile())))
                        files.add(config);
                }
            }
        } catch (ReflectiveOperationException | LinkageError | ClassCastException failure) {
            AdventuraArcanaCore.LOG.warn("Could not add early GTNHLib configs to Carbon Config", failure);
        }
    }
}
