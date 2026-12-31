package industries.angelic.adventuraarcanacore.gui;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Both config screens group the same properties without changing their saved paths. */
public enum PatchGroup {

    HUD("menuHud", "dashboardHotbarRGB", "creativeHotbar", "creativeClearInventory", "salutationSuggestions",
        "inventoryChat", "inventoryVitals", "inventoryPotionIcons", "inventoryPotionSidebar", "neiBookmarkPanel",
        "neiRecipeCounter", "neiSubsetMenu", "neiSearchHint", "neiItemPanel", "neiInventoryHud", "neiInventoryWidgets",
        "neiItemZoomHint", "neiPotionIds", "projectZuluBossBarConfig", "betterSleepingDashboard",
        "wailaChromaticGlState", "wailaHideLiving", "wailaModNameSneaking", "wawlaLightLevelSneaking"),
    CONTROLS("controlCategories", "controlHints", "neiKeyModifiers", "controlConflicts", "creativeSearchKey",
        "neiItemZoomKey", "structureMemoryUnbindMark", "gaiaUnbindAchievements"),
    MENUS("mainMenuInfo", "worldListScrollbar", "worldListText", "resourcePackHeader", "neiColorPicker",
        "neiOptionRows", "neiOptionsBackground", "neiPresetControls", "pmpListBackground", "pmpOptionNames",
        "catalogueMetadata", "catalogueLayout", "catalogueDistantHorizons", "catalogueIcons", "angelicaShaderLogo",
        "bopNoWorldTypeScreen", "distantHorizonsNoDevBuildMessage", "etFuturumNoExperimentalMessage"),
    LOADING("keepForgeSplash", "fluxLoadingProgress", "worldLoadingInfo", "worldLoadingMemory", "panoramaPreview",
        "panoramaFrameRate", "fluxLoadingPause", "fluxLoadingAudio", "fluxLoadingTerrain", "fluxLoadingTransition",
        "fluxLoadingThumbnails", "fluxLoadingResize"),
    SCROLLING("recipeListScroll", "angelicaSliderDrag", "angelicaSliderPrecision", "angelicaScrollbar", "angelicaWheel",
        "carbonWheel", "scrollCarbon", "scrollCodeChickenCore", "scrollCatalogue", "scrollIris",
        "scrollServerUtilities", "scrollStructureMemory", "scrollShaderTuning", "scrollAtlas", "scrollWaila",
        "scrollBattlegear", "scrollPlantMegaPack", "scrollProjectZulu"),
    CARBON("carbonConfig", "carbonConfigKeys", "carbonValidation", "carbonArrayIndex", "carbonReload", "carbonRestarts",
        "carbonOriginalSettings", "carbonBackupReturn", "carbonFileIcons", "carbonListHover", "carbonHideLogo",
        "carbonBackground", "carbonPrompts", "carbonColumns", "carbonTooltips", "configColorPicker",
        "carbonColorPicker", "carbonSlotGrids", "carbonWrapLabels", "carbonTools", "carbonVisibility", "carbonLabels",
        "carbonFiles"),
    EDITORS("carbonOlderPing", "carbonVrap", "carbonExpressionFace", "carbonArchaicFix", "carbonLLibrary", "carbonNEI",
        "carbonWaila", "carbonBattlegear", "carbonPlantMegaPack", "carbonDistantHorizons", "carbonDashboardWidgets",
        "carbonMobGroups"),
    LIGHTING("twilightForestFireflyGlow", "twilightForestFireflyShader", "twilightForestFireflyColors",
        "angelicaDsWeather", "angelicaDimensionShaderOptions", "angelicaShaderBlockAliases", "supernovaColorStrength",
        "limitFrogLight", "coloredDynamicLights", "coloredLightDebug", "adventureBackpackWornTankLight",
        "netherliciousLanternColors"),
    RENDERING("betterFoliageShortGrass", "betterFoliageSaltGrass", "betterFoliageFilterCache",
        "projectZuluCreeperBlossomTint", "projectZuluBeetleGait", "aetherSkyrootDoorIcon", "aetherWingFlap"),
    AUDIO("barakoAttackSound", "resumePausedSounds", "projectZuluLizardSounds", "projectZuluPlaySound",
        "saltyModEtFuturumSounds"),
    SPAWNING("mobRewindSeaNaga", "projectZuluRipperFinDepth", "batSpawnHeight", "squidSpawnDepth",
        "twilightForestFireflySpawnHeight", "wildMobsJellyfishDepth", "swampSlimeSurface", "disableSlimeChunks",
        "specialMobsVanillaBiomes", "wildMobsSeaScorpionSpawnCap", "gaiaBiomicCaves", "preferIceAndFirePixies"),
    MOBS("arcticWolves", "projectZuluHauntedArmorSets", "projectZuluPharaohWizard", "gaiaKeepWolfCoats",
        "golemTweaksHealing", "golemTweaksShearing", "wildMobsSkeletonWolfGhosts", "mowziesMobsFoliaathSoil"),
    TERRAIN("preferredPlants", "noNaturaClouds", "reccomplexBedrock", "reccomplexNaturalFill", "reccomplexVillages",
        "openBlocksGraveHeight", "dimDoorsEntityChunkGen", "structureMemoryPerSave", "structureMemoryTrackedBlocks",
        "battleTowersTallWorlds", "battleTowersSites", "battleTowersBiomes", "battleTowersUndergroundCollapse",
        "villageNamesFlatLookup"),
    FOOD("preferredFood", "preferredHarvests", "projectZuluMutton", "pamMeats", "toasterBread", "kitchenSneakTake",
        "toasterLever", "toasterNoEating", "toasterSaltedBread", "wildCropsStay", "pmpHarvestCraftBerries",
        "naturaBerriesStandDown", "saltyModBeeNests"),
    BLOCKS("preferredMaterials", "woodFamilies", "woodFinishes", "naturaWorkbenchTools", "woodCraftingTables",
        "woodSlabs", "woodFurniture", "woodDrawers", "antiquitiesWood", "growthcraftNaturaFences", "bopMahoganySlab",
        "woodCreativeTab", "visualWoodBenches", "woodDoors", "twilightFences", "plantWoodBrackets", "naturaWoodNames",
        "sharedCritterJar", "iceAndFirePixieJars", "pixieJarPlacing", "fireflyJarRelease", "projectZuluHammerPalmSlabs",
        "realisticTorchesLighters", "harvestCraftCandles", "torchClock", "adjaChestTwilightForest", "chestSneakPlacing",
        "aetherChestPairs", "etFuturumStickyBlocks", "etFuturumHoneyDrips", "etFuturumConcreteTracking"),
    EQUIPMENT("creativeSword", "projectZuluUniquePotions", "hangGliderNerf", "aetherParachuteRider",
        "aetherGloveAccessories", "arrowsCatchFire", "biblioCraftEasterEggDrops", "biblioCraftNoReadingEnchant",
        "wildMobsCreatureBucketAim", "wildMobsNetherJellyfishBucketList", "mowziesMobsBlowgunAim",
        "adventureBackpackTools", "adventureBackpackConjuredItems", "netherliciousLanternBaubles"),
    GAMEPLAY("spectatorCompletion", "projectZuluGamerules", "betterSleepingFixes", "aetherJumpingField"),
    COMPATIBILITY("growthcraftWithoutForestry", "ruinsEndlessIdsStats", "ruinsWorldHandles",
        "distantHorizonsBlockStates", "distantHorizonsChunkHash", "distantHorizonsChunkTasks",
        "distantHorizonsQuickShutdown", "gaiaSkipIntegrations"),
    OTHER;

    private final String[] keys;

    PatchGroup(String... keys) {
        this.keys = keys;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public String languageKey() {
        return "adventuraarcanacore.config.patches." + id();
    }

    public static Map<PatchGroup, List<String>> group(Collection<String> keys) {
        Map<PatchGroup, List<String>> groups = new EnumMap<>(PatchGroup.class);
        java.util.Set<String> remaining = new java.util.LinkedHashSet<>(keys);
        for (PatchGroup group : values()) {
            for (String key : group.keys) {
                if (remaining.remove(key)) groups.computeIfAbsent(group, ignored -> new ArrayList<>())
                    .add(key);
            }
        }
        if (!remaining.isEmpty()) groups.put(OTHER, new ArrayList<>(remaining));
        return groups;
    }
}
