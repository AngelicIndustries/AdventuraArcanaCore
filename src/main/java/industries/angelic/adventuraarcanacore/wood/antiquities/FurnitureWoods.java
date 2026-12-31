package industries.angelic.adventuraarcanacore.wood.antiquities;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import industries.angelic.adventuraarcanacore.wood.WoodCatalog;

/** Stable slots, including when a source mod is absent. Append new catalog indices at the end. */
final class FurnitureWoods {

    static final List<WoodCatalog.Entry> WOODS = additionalWoods();

    private FurnitureWoods() {}

    private static List<WoodCatalog.Entry> additionalWoods() {
        List<WoodCatalog.Entry> woods = new ArrayList<>();
        for (WoodCatalog.Entry wood : WoodCatalog.entries()) {
            // 0-11 and 59-60 use Antiquities' BoP set. 64-69 are vanilla.
            int id = wood.index();
            if (id >= 12 && id <= 58 || id >= 61 && id <= 63 || id == 70) woods.add(wood);
        }
        return Collections.unmodifiableList(woods);
    }

    static String name(WoodCatalog.Entry wood) {
        return "aac_" + wood.key();
    }
}
