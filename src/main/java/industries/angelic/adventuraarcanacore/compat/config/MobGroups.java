package industries.angelic.adventuraarcanacore.compat.config;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Infer creature names from Mob Rewind's spawn controls, including new species. */
final class MobGroups {

    private static final Pattern SPAWN = Pattern
        .compile("enable(.+)Spawning|(.+)Spawn(?:Weight|Rolls|MinGroup|MaxGroup)");

    static Map<String, List<String>> byCreature(Collection<String> keys) {
        Map<String, List<String>> groups = new TreeMap<>();
        for (String key : keys) {
            Matcher match = SPAWN.matcher(key);
            if (!match.matches()) continue;
            String species = match.group(1) == null ? match.group(2) : match.group(1);
            groups.put(ConfigLabels.readable(species), new ArrayList<>());
        }
        List<String> species = new ArrayList<>(groups.keySet());
        species.sort(
            Comparator.comparingInt(String::length)
                .reversed());
        for (String key : keys) {
            String name = ConfigLabels.readable(key)
                .toLowerCase(Locale.ROOT);
            String group = "Other";
            for (String candidate : species) {
                String stem = candidate.toLowerCase(Locale.ROOT);
                if (name.startsWith(stem) || name.contains(" " + stem)) {
                    group = candidate;
                    break;
                }
            }
            if (group.equals("Other")) {
                if (name.contains("pupfish")) group = "Devils Hole Pupfish";
                else if (name.startsWith("cachalot")) group = "Cachalot Whale";
                else if (key.equals("spidersAttackFlies")) group = "Fly";
            }
            if (key.endsWith("PotionId")) group = "Potions";
            else if (key.endsWith("EnchantmentId")) group = "Enchantments";
            groups.computeIfAbsent(group, ignored -> new ArrayList<>())
                .add(key);
        }
        // ConfigCategory.keySet() is unordered. Keep the same controls on the same rows across launches.
        for (List<String> entries : groups.values()) {
            entries.sort(
                Comparator.comparingInt(MobGroups::priority)
                    .thenComparing(String::compareTo));
        }
        return groups;
    }

    private static int priority(String key) {
        if (key.endsWith("Spawning")) return 0;
        if (key.endsWith("SpawnWeight")) return 1;
        if (key.endsWith("SpawnRolls")) return 2;
        if (key.endsWith("SpawnMinGroup")) return 3;
        if (key.endsWith("SpawnMaxGroup")) return 4;
        return 5;
    }

    static String shortKey(String key) {
        if (!SPAWN.matcher(key)
            .matches()) return null;
        String suffix = key.endsWith("Spawning") ? "enabled" : key.substring(key.lastIndexOf("Spawn") + 5);
        return "mobrewind.config.mobgroup." + suffix.toLowerCase(Locale.ROOT);
    }

    private MobGroups() {}
}
