package industries.angelic.adventuraarcanacore.compat.nei;

import codechicken.nei.Button;
import codechicken.nei.Widget;

public final class PresetLayout {

    private static final int GAP = 4;

    private PresetLayout() {}

    public static void name(Widget field, Button enabled) {
        int right = enabled.x + enabled.w;
        enabled.w = Math.min(right - field.x - GAP - 40, Math.max(enabled.w, enabled.contentWidth() + 8));
        enabled.x = right - enabled.w;
        field.w = enabled.x - GAP - field.x;
    }

    /** NEI resets all four buttons on each update. Return the new top of the grid. */
    public static int modes(int left, int width, Button hide, Button subset, Button remove, Button group) {
        int y = hide.y;
        int labels = hide.contentWidth() + subset.contentWidth() + remove.contentWidth() + group.contentWidth();
        int spare = width - labels - 3 * GAP;
        if (spare >= 4 * 6) {
            int pad = spare / 4;
            place(hide, left, y, hide.contentWidth() + pad);
            place(subset, hide.x + hide.w + GAP, y, subset.contentWidth() + pad);
            place(remove, subset.x + subset.w + GAP, y, remove.contentWidth() + pad);
            int last = remove.x + remove.w + GAP;
            place(group, last, y, left + width - last);
        } else {
            int column = (width - GAP) / 2;
            int right = left + column + GAP;
            place(hide, left, y, column);
            place(subset, right, y, width - column - GAP);
            y += hide.h + GAP;
            place(remove, left, y, column);
            place(group, right, y, width - column - GAP);
        }
        return y + group.h + GAP;
    }

    private static void place(Button button, int x, int y, int width) {
        button.x = x;
        button.y = y;
        button.w = width;
    }
}
