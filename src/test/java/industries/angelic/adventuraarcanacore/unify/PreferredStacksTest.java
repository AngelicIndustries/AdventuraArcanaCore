package industries.angelic.adventuraarcanacore.unify;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.junit.Test;

public class PreferredStacksTest {

    @Test
    public void redirectsAreExactUniqueAndNeverChained() throws Exception {
        Map<String, String> redirects = new HashMap<>();
        try (BufferedReader reader = new BufferedReader(
            new InputStreamReader(
                getClass().getResourceAsStream("/assets/adventuraarcanacore/preferred_stacks.txt"),
                StandardCharsets.UTF_8))) {
            for (String line; (line = reader.readLine()) != null;) {
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split(" ");
                assertTrue(line, parts.length >= 3);
                assertTrue(
                    line,
                    Arrays.asList("food", "harvests", "plants", "materials")
                        .contains(parts[0]));
                for (int i = 1; i < parts.length; i++) {
                    assertTrue(line, parts[i].matches("[^:@ ]+:[^:@ ]+@[0-9]+"));
                    assertTrue(line, Integer.parseInt(parts[i].split("@")[1]) < 32767);
                    if (i > 1) assertNull(line, redirects.put(parts[i], parts[1]));
                }
            }
        }
        assertTrue(Collections.disjoint(redirects.keySet(), redirects.values()));
        assertEquals("saltymod:onion@0", redirects.get("plantmegapack:foodOnion@0"));
        assertEquals("harvestcraft:tomatoItem@0", redirects.get("plantmegapack:foodTomato@0"));
        for (String protectedStack : Arrays.asList(
            "harvestcraft:onionItem@0",
            "minecraft:red_flower@2",
            "plantmegapack:cropWildRice@0",
            "BiomesOPlenty:coral1@15",
            "Natura:berry@3",
            "saltymod:strider@2")) assertFalse(protectedStack, redirects.containsKey(protectedStack));
    }
}
