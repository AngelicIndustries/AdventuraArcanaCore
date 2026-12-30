package industries.angelic.adventuraarcanacore.core;

/** Shared by the early mixin selector and Forge's config migration. */
public enum InventoryChatMode {

    OFF,
    WRAP,
    FADE;

    public static final String KEY = "inventoryChat";

    public static InventoryChatMode parse(String value) {
        if ("off".equalsIgnoreCase(value) || "false".equalsIgnoreCase(value)) return OFF;
        if ("fade".equalsIgnoreCase(value)) return FADE;
        return WRAP;
    }
}
