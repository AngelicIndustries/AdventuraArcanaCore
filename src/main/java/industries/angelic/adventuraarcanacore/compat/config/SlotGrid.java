package industries.angelic.adventuraarcanacore.compat.config;

/** Cells are displayed left to right from the top, regardless of the mod's numbering. */
public enum SlotGrid {

    DASHBOARD(3, 0, 1, 2, 3, 4, 5, 6, 7, 8),
    DURADISPLAY(3, 7, 8, 9, 4, 5, 6, 1, 2, 3);

    final int side;
    private final int[] values;

    SlotGrid(int side, int... values) {
        this.side = side;
        this.values = values;
    }

    public static SlotGrid forPath(String path) {
        if (path.equals("dashboard.editor.cfg.editor.hotbarNumberPosition")) return DASHBOARD;
        if (path.startsWith("duradisplay.duradisplay.cfg.") && path.endsWith(".styleconfig.text.Position"))
            return DURADISPLAY;
        return null;
    }

    int value(int cell) {
        return values[cell];
    }

    int cell(String value) {
        for (int i = 0; i < values.length; i++) {
            if (Integer.toString(values[i])
                .equals(value)) return i;
        }
        return -1;
    }
}
