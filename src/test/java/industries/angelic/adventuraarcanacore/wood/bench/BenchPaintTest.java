package industries.angelic.adventuraarcanacore.wood.bench;

import static org.junit.Assert.assertArrayEquals;

import java.util.HashMap;
import java.util.Map;

import org.junit.Test;

public class BenchPaintTest {

    @Test
    public void usesCurrentGrainAndLeavesToolsAndGridUntouched() {
        Map<String, int[]> files = new HashMap<>();
        files.put("natura:textures/blocks/hopseed_planks.png", new int[] { 10, 11, 12 });
        files.put("natura:textures/blocks/hopseed_workbench_face.png", new int[] { 10, 12, 12 });
        files.put("biomic:textures/blocks/ru/pine_planks.png", new int[] { 20, 21, 22 });
        assertArrayEquals(new int[] { 20, 12, 22 }, paint(files, BenchPaint.Face.FRONT));
        files.put("biomic:textures/blocks/ru/pine_planks.png", new int[] { 30, 31, 32 });
        assertArrayEquals(new int[] { 30, 12, 32 }, paint(files, BenchPaint.Face.FRONT));
        assertArrayEquals(new int[] { 30, 31, 32 }, paint(files, BenchPaint.Face.BOTTOM));
    }

    @Test
    public void usesIronToolsEvenWhenTheNetherTablesKeepTheirBlueOnes() {
        Map<String, int[]> files = new HashMap<>();
        files.put("biomic:textures/blocks/ru/pine_planks.png", new int[] { 20, 21 });
        files.put("natura:textures/blocks/hopseed_planks.png", new int[] { 10, 11 });
        files.put("natura:textures/blocks/darkwood_planks.png", new int[] { 30, 31 });
        for (String part : new String[] { "face", "side" }) {
            files.put("natura:textures/blocks/hopseed_workbench_" + part + ".png", new int[] { 10, 0xFFD8D8D8 });
            files.put("natura:textures/blocks/darkwood_workbench_" + part + ".png", new int[] { 30, 0xFF6868F2 });
        }
        for (BenchPaint.Face face : new BenchPaint.Face[] { BenchPaint.Face.FRONT, BenchPaint.Face.SIDE }) {
            assertArrayEquals(new int[] { 20, 0xFFD8D8D8 }, paint(files, face));
        }
    }

    @Test
    public void missingNaturaOrWoodTexturesFallBackToVanilla() {
        Map<String, int[]> files = new HashMap<>();
        files.put("minecraft:textures/blocks/planks_oak.png", new int[] { 10, 11, 12 });
        files.put("minecraft:textures/blocks/crafting_table_top.png", new int[] { 10, 15, 12 });
        assertArrayEquals(new int[] { 10, 15, 12 }, paint(files, BenchPaint.Face.TOP));
        files.put("biomic:textures/blocks/ru/pine_planks.png", new int[] { 20, 21, 22 });
        assertArrayEquals(new int[] { 20, 15, 22 }, paint(files, BenchPaint.Face.TOP));
    }

    private static int[] paint(Map<String, int[]> files, BenchPaint.Face face) {
        return BenchPaint.paint((domain, path) -> files.get(domain + ":" + path), "biomic:ru/pine_planks", face);
    }
}
