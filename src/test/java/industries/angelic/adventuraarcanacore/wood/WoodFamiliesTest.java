package industries.angelic.adventuraarcanacore.wood;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.junit.Test;

public class WoodFamiliesTest {

    @Test
    public void aliasesAreExactUniqueAndNeverReplaceTheirOwnTargets() throws Exception {
        Set<String> targets = new HashSet<>();
        Set<String> old = new HashSet<>();
        try (BufferedReader reader = new BufferedReader(
            new InputStreamReader(
                getClass().getResourceAsStream("/assets/adventuraarcanacore/wood_products.txt"),
                StandardCharsets.UTF_8))) {
            for (String line; (line = reader.readLine()) != null;) {
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split(" ");
                assertTrue(line, parts.length >= 3);
                assertTrue(
                    line,
                    Arrays.asList("plank", "part", "retire")
                        .contains(parts[0]));
                if (parts[1].equals("-")) assertEquals("retire", parts[0]);
                else targets.add(parts[1]);
                for (int i = 2; i < parts.length; i++) {
                    assertTrue(line, parts[i].matches("[^ :]+:[^ @]+@[0-9]+"));
                    assertTrue(line, old.add(parts[i]));
                }
            }
        }
        assertTrue(Collections.disjoint(targets, old));
        assertTrue(targets.contains("Growthcraft|Bamboo:grc.bambooBlock@0"));
        assertTrue(old.contains("TwilightForest:tile.TFPlank@2"));
        assertFalse(old.contains("TwilightForest:tile.TFPlank@3"));
        assertFalse(old.contains("Natura:planks@11"));
    }

    @Test
    public void preservesGrainOrderWithoutRecoloringOtherMaterials() {
        BufferedImage grain = new BufferedImage(3, 1, BufferedImage.TYPE_INT_ARGB);
        grain.setRGB(0, 0, 0xffcc9999);
        grain.setRGB(1, 0, 0xff331111);
        grain.setRGB(2, 0, 0xffcc9999);
        BufferedImage colors = new BufferedImage(2, 1, BufferedImage.TYPE_INT_ARGB);
        colors.setRGB(0, 0, 0xff622606);
        colors.setRGB(1, 0, 0xffbe9065);
        Map<Integer, Integer> palette = WoodFinishes.palette(grain, colors);
        assertEquals(Integer.valueOf(0xffbe9065), palette.get(0xffcc9999));
        assertEquals(Integer.valueOf(0xff622606), palette.get(0xff331111));
        assertFalse(palette.containsKey(0xff00ff00));
        assertEquals(2, palette.size());
    }
}
