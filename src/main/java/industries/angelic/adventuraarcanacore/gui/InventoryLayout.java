package industries.angelic.adventuraarcanacore.gui;

/** Space between the bottom of a container and the centered search field or screen edge, in GUI pixels. */
final class InventoryLayout {

    boolean hideHotbar;
    boolean hideBars;
    boolean hideXp;
    int bars;
    int xp;

    void reset() {
        hideHotbar = hideBars = hideXp = false;
        bars = xp = 0;
    }

    void fit(int height, int bottom, int searchTop) {
        // Forge starts hearts 39 pixels from the bottom. At 37 the standard inventory still fits
        // with the hotbar selection one pixel above the slots and XP immediately above that.
        hideHotbar = searchTop >= 0 || height - bottom < 37;
        int end = searchTop >= 0 ? searchTop : height;
        int room = end - bottom;
        hideBars = room < 10;
        hideXp = room < 15;
        // Keep the usual positions when possible. Reserve ten pixels for the icons and five for XP.
        int offset = Math.max(0, bottom - (height - 39));
        if (searchTop >= 0) offset = Math.max(offset, MenuHud.offset(height, searchTop));
        bars = hideBars ? 0 : offset;
        xp = hideXp ? 0 : hideHotbar ? offset : Math.min(1, offset);
    }
}
