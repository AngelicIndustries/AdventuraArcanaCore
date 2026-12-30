package industries.angelic.adventuraarcanacore.compat.config;

/** Restart requirements set only when constructing the original Forge screen or its category entries. */
final class ConfigScreenRestarts {

    private ConfigScreenRestarts() {}

    static boolean requiresGame(String modId, String category) {
        // OpenModsConfigScreen and Wild Mobs' ModGuiConfig use GuiConfig's allRequireMcRestart flag.
        if ("OpenMods".equals(modId) || "OpenBlocks".equals(modId) || "wildmobsmod".equals(modId)) return true;

        // Netherlicious copies the fog and sky color into each biome at construction.
        if (NetherColors.category(modId, category)) return true;

        // RCConfigGuiFactory sets the flag on a dummy category entry.
        if ("reccomplex".equals(modId)) return "general".equals(category);

        // VNGuiConfig.getElements sets these on the original categories just before displaying them.
        return "VillageNames".equals(modId)
            && ("world of color".equals(category) || "villager professions".equals(category)
                || "village generator".equals(category));
    }
}
