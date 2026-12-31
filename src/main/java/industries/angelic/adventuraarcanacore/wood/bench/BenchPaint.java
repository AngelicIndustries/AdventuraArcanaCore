package industries.angelic.adventuraarcanacore.wood.bench;

import industries.angelic.adventuraarcanacore.util.SpritePixels;

/** Read current pack textures at each atlas stitch. Tools, posts and the crafting grid keep their original colors. */
final class BenchPaint {

    enum Face {

        BOTTOM("bottom"),
        TOP("top"),
        FRONT("front"),
        SIDE("side");

        final String suffix;

        Face(String suffix) {
            this.suffix = suffix;
        }
    }

    private BenchPaint() {}

    static int[] paint(SpritePixels.Source source, String texture, Face face) {
        int colon = texture.indexOf(':');
        int[] plank = source
            .read(texture.substring(0, colon), "textures/blocks/" + texture.substring(colon + 1) + ".png");
        if (plank == null) plank = source.read("minecraft", "textures/blocks/planks_oak.png");
        if (face == Face.BOTTOM) return plank;
        // Hopseed has the vanilla iron tools. Natura uses blue metal on its Nether tables.
        String part = face == Face.FRONT ? "face" : face.suffix;
        int[] base = source.read("natura", "textures/blocks/hopseed_planks.png");
        int[] template = source.read("natura", "textures/blocks/hopseed_workbench_" + part + ".png");
        if (base == null || template == null) {
            base = source.read("minecraft", "textures/blocks/planks_oak.png");
            template = source.read("minecraft", "textures/blocks/crafting_table_" + face.suffix + ".png");
        }
        if (base == null || template == null || plank == null) return template;
        // Natura layers its decorations over a copy of the plank at the same coordinates.
        int[] pixels = template.clone();
        for (int i = 0; i < pixels.length; i++) if (pixels[i] == base[i]) pixels[i] = plank[i];
        return pixels;
    }
}
