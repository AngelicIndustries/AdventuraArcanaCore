package industries.angelic.adventuraarcanacore.compat.nei;

import codechicken.nei.Widget;

/** Reposition NEI's own widgets so rendering, tooltips and mouse input use the same bounds. */
public final class ItemPanelLayout {

    private ItemPanelLayout() {}

    public static int header(Widget prev, Widget next, Widget groups, Widget label, int labelWidth, int height) {
        int left = prev.x;
        int right = next.x + next.w;
        int start = left + prev.w;
        int end = groups == null ? next.x : groups.x;
        if (end - start >= labelWidth + 4) {
            label.x = (start + end) / 2;
            return height;
        }

        // The page count gets its own row. Keep the arrows at the edges and G between them.
        int width = right - left;
        int buttons = groups == null ? 2 : 3;
        int size = Math.min(prev.w, width / buttons);
        if (size < 10) {
            if (groups != null) groups.y = prev.y + height;
            next.x = left;
            next.y = prev.y + (buttons - 1) * height;
            if (groups != null) groups.x = left;
            height *= buttons;
        } else {
            prev.w = next.w = size;
            next.x = right - size;
            if (groups != null) {
                groups.w = size;
                groups.x = left + (width - size) / 2;
            }
        }
        label.x = (left + right) / 2;
        label.y = prev.y + height;
        return height + 11;
    }

    // Keep the side search at the bottom and put quantity above it, clear of the subset button.
    public static void stackSearch(Widget panel, Widget search, Widget field, Widget less, Widget more) {
        search.w = panel.x + panel.w - search.x;
        field.x = panel.x;
        field.w = panel.w - more.w;
        field.y = more.y = search.y - field.h;
        less.x = more.x = field.x + field.w;
        less.y = more.y + more.h;
    }

    public static void quantity(Widget field, Widget less, Widget more, int hintWidth) {
        // NEI pads the field by two pixels, then vanilla reserves four more on each side.
        int needed = hintWidth + 12;
        if (field.w >= needed) return;
        int left = Math.min(field.x, less.x);
        // Rectangle4i.x2() is inclusive. NEI subtracts a full button width in centered mode.
        int right = more.x + more.w + (less.y == more.y ? 1 : 0);
        int width = right - left;
        int size = (width - needed - 2) / 2;
        if (width < 28) {
            // A one-slot panel only has room for one digit. Put the buttons below it.
            field.x = less.x = left;
            field.w = width;
            field.y -= 10;
            more.h = less.h = 10;
            more.y = less.y = field.y + field.h;
            less.w = width / 2;
            more.x = left + less.w;
            more.w = right - more.x;
        } else if (less.y == more.y && size >= 12) {
            less.w = more.w = size;
            more.x = right - size;
            field.x = left + size + 1;
            field.w = more.x - field.x - 1;
        } else {
            // Same arrangement as NEI's side search mode, with the buttons sharing one column.
            int column = Math.max(10, Math.min(18, width - needed));
            field.x = left;
            field.w = width - column;
            less.x = more.x = left + field.w;
            less.w = more.w = column;
            more.h = less.h = field.h / 2;
            less.y = more.y + more.h;
        }
    }
}
