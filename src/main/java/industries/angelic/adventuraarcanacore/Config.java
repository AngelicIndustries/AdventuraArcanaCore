package industries.angelic.adventuraarcanacore;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import net.minecraftforge.common.config.ConfigCategory;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

import industries.angelic.adventuraarcanacore.compat.loading.LoadingWidget;
import industries.angelic.adventuraarcanacore.core.InventoryChatMode;
import industries.angelic.adventuraarcanacore.gui.ButtonStyle;

public final class Config {

    private static Configuration configuration;
    public static InventoryChatMode inventoryChat = InventoryChatMode.WRAP;
    public static LoadingWidget loadingWidget = LoadingWidget.DEFAULT;
    public static ButtonStyle buttons = ButtonStyle.DEFAULT;
    public static boolean debugMode;
    public static boolean enableCompartments = true;
    public static boolean enableWorktable = true;
    public static boolean pmpIvyForVines = true;
    public static boolean enableWildFood = true;
    public static boolean foodLinks = true;
    public static boolean wildFoodInBiomic = true;
    public static boolean beeNestsInBiomic = true;
    public static boolean enableBambooShoots = true;
    public static boolean growthcraftGrapes = true;
    public static boolean pmpBambooInBiomic = true;
    public static boolean madakeInBiomic = true;
    public static boolean bambooShootsInBiomic = true;
    public static boolean floraInBiomic = true;
    public static boolean leafDecorInBiomic = true;
    public static boolean netherFoodInBiomic = true;
    public static boolean decorInBiomic = true;
    public static boolean caveMoods;
    public static boolean giraffe;
    public static int giraffeSpawnWeight = 6;
    public static boolean wolfHowls = true;
    public static boolean extraBaubleSlots = true;
    public static boolean netherliciousDuplicates = true;
    public static boolean dropBrokenRecipes = true;
    public static double battleTowerChance = 1;
    public static double beeHoneyDrips = 1.0 / 12;
    /** Project Zulu's own two suits and Battlegear's knight in the overworld, the dimensions' own metals elsewhere. */
    private static final String[] HAUNTED_ARMOR_SETS = {
        "0;minecraft:iron_sword;minecraft:iron_helmet,minecraft:iron_chestplate,minecraft:iron_leggings,minecraft:iron_boots",
        "0;minecraft:golden_sword;minecraft:golden_helmet,minecraft:golden_chestplate,minecraft:golden_leggings,minecraft:golden_boots",
        "0;minecraft:iron_sword;minecraft:chainmail_helmet,minecraft:chainmail_chestplate,minecraft:chainmail_leggings,minecraft:chainmail_boots",
        "0;battlegear2:mace.iron,battlegear2:waraxe.iron,battlegear2:spear.iron,minecraft:iron_sword;battlegear2:knights_armour.helmet,battlegear2:knights_armour.plate,battlegear2:knights_armour.legs,battlegear2:knights_armour.boots",
        "-1;minecraft:golden_sword;minecraft:golden_helmet,minecraft:golden_chestplate,minecraft:golden_leggings,minecraft:golden_boots",
        "-1;fether:quartz_sword;fether:quartz_helmet,fether:quartz_chestplate,fether:quartz_leggings,fether:quartz_boots",
        "-1;netherlicious:EfrineSword;netherlicious:EfrineHelmet,netherlicious:EfrineChestPlate,netherlicious:EfrineLeggings,netherlicious:EfrineBoots",
        "7;TwilightForest:item.ironwoodSword;TwilightForest:item.ironwoodHelm,TwilightForest:item.ironwoodPlate,TwilightForest:item.ironwoodLegs,TwilightForest:item.ironwoodBoots",
        "7;TwilightForest:item.steeleafSword;TwilightForest:item.steeleafHelm,TwilightForest:item.steeleafPlate,TwilightForest:item.steeleafLegs,TwilightForest:item.steeleafBoots",
        "7;TwilightForest:item.knightlySword;TwilightForest:item.knightlyHelm,TwilightForest:item.knightlyPlate,TwilightForest:item.knightlyLegs,TwilightForest:item.knightlyBoots",
        "4;aether_legacy:zanite_sword;aether_legacy:zanite_helmet,aether_legacy:zanite_chestplate,aether_legacy:zanite_leggings,aether_legacy:zanite_boots",
        "4;aether_legacy:gravitite_sword;aether_legacy:gravitite_helmet,aether_legacy:gravitite_chestplate,aether_legacy:gravitite_leggings,aether_legacy:gravitite_boots" };
    public static String[] hauntedArmorSets = HAUNTED_ARMOR_SETS;
    public static final int COLOR_STRENGTH_SUPERNOVA = 0, COLOR_STRENGTH_LINEAR = 1, COLOR_STRENGTH_STRONG = 2,
        COLOR_STRENGTH_FULL = 3;
    private static final String[] COLOR_STRENGTHS = { "supernova", "linear", "strong", "full" };
    /** One of the COLOR_STRENGTH_ curves, from coloredLightStrength; read while chunks are built. */
    public static volatile int coloredLightStrengthCurve = COLOR_STRENGTH_STRONG;
    public static String[] itemLightColors = {};
    public static String[] removedSpawns = { "EntityHorse" };
    public static String[] specialMobsVanillaBiomes = { "Alpha Grove" };
    public static String[] shaderBlockAliases = { "dimdoors:fadebloom=minecraft:red_flower" };
    public static String[] torchLighters = { "Natura:natura.flintandblaze" };
    public static int torchRainDelay = 100;
    public static boolean torchesBurnUnloaded = true;
    public static boolean glowstonePaste = true;
    public static boolean ambrosiumLighter = true;
    /** The torches that burn out, by the ID of their config category, with their name for its comment. */
    public static final String[][] TORCH_KINDS = { { "torch", "Realistic Torches' torch" },
        { "soul_torch", "Netherlicious' soul torch" }, { "foxfire_torch", "Netherlicious' foxfire torch" },
        { "shadow_torch", "Netherlicious' shadow torch" }, { "bone_torch", "Netherlicious' bone torch" },
        { "soul_bone_torch", "Netherlicious' soul bone torch" },
        { "foxfire_bone_torch", "Netherlicious' foxfire bone torch" },
        { "shadow_bone_torch", "Netherlicious' shadow bone torch" },
        { "ambrosium_torch", "The Aether's ambrosium torch" }, { "hellfire_torch", "The Aether's hellfire torch" },
        { "ethereal_torch", "The Aether's ethereal torch, of cold fire" },
        { "ambrosium_bone_torch", "AAC's ambrosium bone torch" },
        { "hellfire_bone_torch", "AAC's hellfire bone torch" },
        { "ethereal_bone_torch", "AAC's ethereal bone torch, of cold fire" },
        { "candle", "HarvestCraft candles with a normal flame" }, { "soul_candle", "Soul candles" },
        { "foxfire_candle", "Foxfire candles" }, { "shadow_candle", "Shadow candles" },
        { "ambrosium_candle", "Ambrosium candles" }, { "hellfire_candle", "Hellfire candles" },
        { "ethereal_candle", "Ethereal candles, of cold fire" } };
    public static final Map<String, Integer> torchBurnout = new HashMap<>();
    public static final Map<String, Boolean> torchRain = new HashMap<>();

    private Config() {}

    public static final class Categories {

        public static final String GENERAL = "general";
        /** Read before preInit by core.PatchSwitches, which selects the mixins. */
        public static final String PATCHES = industries.angelic.adventuraarcanacore.core.PatchSwitches.CATEGORY;
        public static final String LOADING_WIDGET = "loadingwidget";
        public static final String BUTTONS = "buttons";
        public static final String BIOMIC = "biomic";
        public static final String SOUNDS = "sounds";
        public static final String TORCHES = "torches";
        /** Read before preInit by Dep Ensurer too, as a plain-text switch for the giraffe's assets. */
        public static final String MOBS = "mobs";

        private Categories() {}
    }

    public static void loadConfig(File file) {
        configuration = new Configuration(file);
        configuration.load();
        sync();
    }

    public static void sync() {
        configuration.setCategoryLanguageKey(Categories.GENERAL, AdventuraArcanaCore.MODID + ".config.general");
        debugMode = configuration.getBoolean(
            "debugMode",
            Categories.GENERAL,
            false,
            "Enable debug logging.",
            AdventuraArcanaCore.MODID + ".config.debugMode");
        enableCompartments = configuration
            .get(
                Categories.GENERAL,
                "enableCompartments",
                true,
                "Enable compartment blocks and recipes. Requires a restart; use the same setting on client and server.")
            .setLanguageKey(AdventuraArcanaCore.MODID + ".config.enableCompartments")
            .setRequiresMcRestart(true)
            .getBoolean();
        enableWorktable = configuration
            .get(
                Categories.GENERAL,
                "enableWorktable",
                true,
                "Enable the worktable and its recipe. Requires a restart; use the same setting on client and server.")
            .setLanguageKey(AdventuraArcanaCore.MODID + ".config.enableWorktable")
            .setRequiresMcRestart(true)
            .getBoolean();
        enableWildFood = configuration.get(
            Categories.GENERAL,
            "enableWildFood",
            true,
            "Wild berry bushes, fruit pods and fruiting vines for HarvestCraft's crops that have no natural form of their own. Needs HarvestCraft; requires a restart; use the same setting on client and server.")
            .setLanguageKey(AdventuraArcanaCore.MODID + ".config.enableWildFood")
            .setRequiresMcRestart(true)
            .getBoolean();
        foodLinks = configuration.get(
            Categories.GENERAL,
            "foodLinks",
            true,
            "Other mods' wild plants drop HarvestCraft food: BOP's rice, sunflowers' seeds, PMP's berries and lettuce. Needs HarvestCraft; requires a restart.")
            .setLanguageKey(AdventuraArcanaCore.MODID + ".config.foodLinks")
            .setRequiresMcRestart(true)
            .getBoolean();
        enableBambooShoots = configuration.get(
            Categories.GENERAL,
            "enableBambooShoots",
            true,
            "A shoot for each bamboo species, in place of HarvestCraft's one shoot crop: picked when grown, it turns into its bamboo if left. Needs HarvestCraft; the bamboos need Plant Mega Pack, Madake needs Biomic. Requires a restart; use the same setting on client and server.")
            .setLanguageKey(AdventuraArcanaCore.MODID + ".config.enableBambooShoots")
            .setRequiresMcRestart(true)
            .getBoolean();
        growthcraftGrapes = configuration.get(
            Categories.GENERAL,
            "growthcraftGrapes",
            true,
            "Growthcraft's grape is the only grape: the wild grape vines give Growthcraft's grapes and grape seeds, and NEI hides HarvestCraft's grape, grape seeds and grape crop (HarvestCraft's recipes take Growthcraft's grapes). Needs Growthcraft Grapes; requires a restart.")
            .setLanguageKey(AdventuraArcanaCore.MODID + ".config.growthcraftGrapes")
            .setRequiresMcRestart(true)
            .getBoolean();
        extraBaubleSlots = configuration.get(
            Categories.GENERAL,
            "extraBaubleSlots",
            true,
            "Baubles Expanded gets at least 4 ring, 2 amulet and 3 charm slots, so the Aether's accessories and Uralte Zauber's artefacts don't compete for them. Needs Baubles Expanded; requires a restart; use the same setting on client and server.")
            .setLanguageKey(AdventuraArcanaCore.MODID + ".config.extraBaubleSlots")
            .setRequiresMcRestart(true)
            .getBoolean();
        netherliciousDuplicates = configuration.get(
            Categories.GENERAL,
            "netherliciousDuplicates",
            true,
            "Et Futurum's Nether Update blocks are the only ones: Netherlicious' copies (the same English name) leave the creative tabs and NEI, lose their recipes and drop as Et Futurum's, and Netherlicious' other recipes take Et Futurum's. Needs Netherlicious and Et Futurum; requires a restart; use the same setting on client and server.")
            .setLanguageKey(AdventuraArcanaCore.MODID + ".config.netherliciousDuplicates")
            .setRequiresMcRestart(true)
            .getBoolean();
        dropBrokenRecipes = configuration.get(
            Categories.GENERAL,
            "dropBrokenRecipes",
            true,
            "Drops crafting recipes that hold items no mod registered, which can't be crafted and crash NEI and the Netherlicious duplicate pass. BiblioCraft leaves some behind when its Reading Glasses are switched off. Requires a restart.")
            .setLanguageKey(AdventuraArcanaCore.MODID + ".config.dropBrokenRecipes")
            .setRequiresMcRestart(true)
            .getBoolean();
        shaderBlockAliases = configuration.get(
            Categories.GENERAL,
            "shaderBlockAliases",
            new String[] { "dimdoors:fadebloom=minecraft:red_flower" },
            "Modded blocks that shader packs treat like a vanilla block, as modded=vanilla registry names: they take its shader IDs, so a modded flower waves and is shaded like a flower. Needs the angelicaShaderBlockAliases patch; applies when shaders load.")
            .setLanguageKey(AdventuraArcanaCore.MODID + ".config.shaderBlockAliases")
            .getStringList();
        battleTowerChance = configuration.get(
            Categories.GENERAL,
            "battleTowerChance",
            1.0,
            "The chance that a newly generated chunk is tried as a Battle Tower site at all, on top of Battle Towers' own minimum distance between towers. 1 keeps its spacing (a tower as soon as a chunk is far enough from the others, so nearly a grid); lower values spread them irregularly and further apart. Needs the battleTowersTallWorlds patch.",
            0.0,
            1.0)
            .setLanguageKey(AdventuraArcanaCore.MODID + ".config.battleTowerChance")
            .getDouble();
        beeHoneyDrips = configuration.get(
            Categories.GENERAL,
            "beeHoneyDrips",
            1.0 / 12,
            "The share of Et Futurum's honey drips that a full bee nest or beehive still lets fall. 1 keeps them all, modern Minecraft's rate: about three a second right next to a nest. 0 drips none. Needs the etFuturumHoneyDrips patch. Client only.",
            0.0,
            1.0)
            .setLanguageKey(AdventuraArcanaCore.MODID + ".config.beeHoneyDrips")
            .getDouble();
        hauntedArmorSets = configuration.get(
            Categories.GENERAL,
            "hauntedArmorSets",
            HAUNTED_ARMOR_SETS,
            "The suits Project Zulu's haunted armor wears, one picked at random among those for the dimension it appears in, as DIMENSIONS;WEAPONS;HELMET,CHESTPLATE,LEGGINGS,BOOTS: dimension IDs, then the weapons it holds one of, then the armor, all as registry names. A suit with an item no mod registered is skipped. In a dimension without a suit it keeps Project Zulu's iron or gold. Needs the projectZuluHauntedArmorSets patch; changes need a restart.")
            .setLanguageKey(AdventuraArcanaCore.MODID + ".config.hauntedArmorSets")
            .setRequiresMcRestart(true)
            .getStringList();
        removedSpawns = configuration.get(
            Categories.GENERAL,
            "removedSpawns",
            removedSpawns,
            "Creatures, by entity name (EntityHorse, Wolf, ...), taken out of every biome's natural spawns, so another mod's take on them spawns instead. Spawn eggs, breeding and /summon still make them. Changes need a restart.")
            .setLanguageKey(AdventuraArcanaCore.MODID + ".config.removedSpawns")
            .setRequiresMcRestart(true)
            .getStringList();
        specialMobsVanillaBiomes = configuration.get(
            Categories.GENERAL,
            "specialMobsVanillaBiomes",
            specialMobsVanillaBiomes,
            "Biomes, by name, where Special Mobs doesn't swap vanilla zombies, skeletons, spiders, creepers and the rest for its own kinds, so they stay as vanilla made them. Needs the specialMobsVanillaBiomes patch.")
            .setLanguageKey(AdventuraArcanaCore.MODID + ".config.specialMobsVanillaBiomes")
            .getStringList();
        String strength = configuration.get(
            Categories.GENERAL,
            "coloredLightStrength",
            "strong",
            "How much of a colored light's color shows at each brightness. supernova: Supernova's own fade toward white, which leaves a redstone torch (level 7) 18% of its red and any light half its color at level 12. linear: in step with brightness (47% at level 7). strong: more at low brightness (68% at level 7). full: full color at any brightness. Needs the supernovaColorStrength patch; shows once chunks rebuild (F3+A). Client only.",
            COLOR_STRENGTHS)
            .setLanguageKey(AdventuraArcanaCore.MODID + ".config.coloredLightStrength")
            .getString();
        int curve = java.util.Arrays.asList(COLOR_STRENGTHS)
            .indexOf(strength);
        coloredLightStrengthCurve = curve < 0 ? COLOR_STRENGTH_STRONG : curve;
        itemLightColors = itemLightColorsProperty().getStringList();
        industries.angelic.adventuraarcanacore.compat.ItemLightColors.load(itemLightColors);
        loadingWidget = LoadingWidget.read(configuration);
        buttons = ButtonStyle.read(configuration);
        configuration.setCategoryLanguageKey(Categories.PATCHES, AdventuraArcanaCore.MODID + ".config.patches");
        configuration.setCategoryComment(
            Categories.PATCHES,
            "Patches to other mods, each applied only with its mod. Changes need a restart.");
        configuration.setCategoryRequiresMcRestart(Categories.PATCHES, true);
        patch(
            "salutationSuggestions",
            "Show Salutation suggestions above the argument being edited and keep the cursor after the completed word. Client only.");
        patch(
            "spectatorCompletion",
            "Suggest spectator for /gamemode and /defaultgamemode when Et Futurum enables it. Server side.");
        patch("barakoAttackSound", "Restore Barako's missing attack sound in Mowzie's Mobs. Client only.");
        patch(
            "resumePausedSounds",
            "Resume only paused sounds, preventing menu clicks from replaying on Return to Game.");
        patch(
            "creativeSword",
            "Add a sword to the Combat tab that kills in one hit in creative mode. Use the same setting on client and server.");
        patch(
            "creativeClearInventory",
            "The creative inventory's Destroy Item slot reads Clear Inventory while shift is held, as shift-clicking it clears the whole inventory. Client only.");
        patch(
            "growthcraftWithoutForestry",
            "Growthcraft loads without Forestry: its Forestry integration becomes optional.");
        patch(
            "keepForgeSplash",
            "Forge no longer turns its splash screen off in config/splash.properties when the game crashes while loading. The crash is still reported, and the splash can still be turned off by hand. Client only.");
        patch("menuHud", "Hide the gameplay HUD behind settings, Controls and the mod list. Client only.");
        patch(
            "creativeHotbar",
            "Hide the extra HUD hotbar while the Creative inventory shows its own slots. Client only.");
        inventoryChat = readInventoryChat(configuration);
        patch(
            "inventoryVitals",
            "Compact health and armor into points when space is tight. Hide the extra hotbar, then XP, then status bars if they do not fit below an inventory. Client only.");
        patch(
            "inventoryPotionIcons",
            "Hide Adventure Backpack's potion icons in inventories with effect cards. Requires Dashboard. Client only.");
        patch(
            "inventoryPotionSidebar",
            "Move ServerUtilities buttons above the player inventory when they cover potion effects. Client only.");
        patch("dashboardHotbarRGB", "Allow any RGB color for Dashboard hotbar keys. Client only.");
        patch("neiColorPicker", "Add AngelLib color swatches beside NEI color fields. Client only.");
        patch("neiOptionRows", "Fit NEI settings into narrow windows and align tooltips with their rows. Client only.");
        patch("neiOptionsBackground", "Use Clear My Background in NEI options and editors. Client only.");
        patch(
            "neiPresetControls",
            "Fit NEI preset buttons to their labels and wrap them on narrow screens. Client only.");
        patch(
            "neiBookmarkPanel",
            "Keep NEI bookmark arrows, list counts and the pull button inside the panel. Client only.");
        patch(
            "neiRecipeCounter",
            "Keep three-digit page numbers readable while searching recipes and uses in NEI. Client only.");
        patch("neiSubsetMenu", "Fit NEI subset menus on screen and show full names on hover. Client only.");
        patch("neiSearchHint", "Match the empty NEI search hint to the quantity hint. Client only.");
        patch(
            "neiItemPanel",
            "Keep NEI page counts clear of the grouping button and fit the quantity hint in narrow inventories. Client only.");
        patch(
            "neiInventoryHud",
            "Hide the HUD hotbar behind NEI's centered search field and lower the status bars to clear the inventory. Client only.");
        patch(
            "neiInventoryWidgets",
            "Hide Uralte Zauber stats and the Better Sleeping bar behind NEI's item panel. Requires Dashboard. Client only.");
        patch(
            "controlCategories",
            "Group Waila and miscellaneous controls, clarify Waila, Battlegear and Shoulder Surfing labels and hide Bogo Sorter's terminal search in Controlling when AE2 is absent. Client only.");
        patch(
            "controlHints",
            "Show extra Freecam, NEI and Dashboard shortcuts in Controls. Search their descriptions and key combinations or hover over the action or key. Client only.");
        patch(
            "neiKeyModifiers",
            "Show NEI's required Shift and Ctrl modifiers on the key buttons and in key searches in Controlling. Client only.");
        patch(
            "controlConflicts",
            "Skip conflict warnings for compatible shortcuts that use separate screens or built-in modifiers. Keep warnings for custom bindings. Client only.");
        patch(
            "creativeSearchKey",
            "Use the chat key for FindIt on item stacks and NEI on crafting groups before opening Creative search. Client only.");
        patch(
            "neiItemZoomHint",
            "Highlight the Item Zoom shortcut and hide the hint after the first toggle. Re-enable Display Help Text in NEI to keep it visible. Client only.");
        patch(
            "neiItemZoomKey",
            "When Item Zoom and tooltip paging share a key, the zoom shortcut leaves the current page in place in NEI and Chromatic Tooltips. Client only.");
        patch(
            "neiPotionIds",
            "Keep effect IDs above 255 in the NEI potion editor. Disable on client and server if NEI changes its packet format to skip both the patch and the startup check.");
        patch(
            "projectZuluMutton",
            "Skip Project Zulu's extra raw sheep drop when Et Futurum supplies mutton. Existing mutton stays usable.");
        patch(
            "preferredFood",
            "Use one source per meat and dish in drops, recipes, trades, traps and loot. Use the same setting on both sides.");
        patch(
            "preferredHarvests",
            "Share produce across farms. Keep both onions and the original planting options. Use the same setting on both sides.");
        patch(
            "preferredPlants",
            "Use the preferred wild vegetation in Biomic, recipes, hanging baskets and NEI. Use the same setting on both sides.");
        patch(
            "preferredMaterials",
            "Use matching materials for mining, loot, trades, crafting and building. Use the same setting on both sides.");
        patch(
            "pamMeats",
            "Use Et Futurum mutton and SaltyMod calamari in HarvestCraft dishes, ovens, animal traps and fishing.");
        patch(
            "woodFamilies",
            "Use the pack's preferred planks and wood products in recipes and NEI. Keeps existing block IDs. Use the same setting on both sides.");
        patch(
            "woodCraftingTables",
            "Match crafting tables to the four planks used. Mixed planks still make an oak table. Use the same setting on both sides.");
        patch(
            "woodSlabs",
            "Craft Wyvern Lair, Towerwood and Encased Towerwood slabs. Furniture recipes use them too. Use the same setting on both sides.");
        patch(
            "woodFurniture",
            "Craft matching BiblioCraft furniture with a single wood type. Use the same setting on both sides.");
        patch("woodDrawers", "Craft Storage Drawers in additional wood finishes. Use the same setting on both sides.");
        patch("growthcraftNaturaFences", "Keep the Natura fence species when removing rope or breaking a roped fence.");
        patch("woodCreativeTab", "Group matching planks, workbenches, fittings and furniture in one creative tab.");
        patch(
            "visualWoodBenches",
            "Let Visual Workbench Legacy keep ingredients on AAC crafting tables. Empty the grids before disabling.");
        patch("woodDoors", "Craft doors from woods without their own door.");
        patch("twilightFences", "Craft fences and gates from Twilight Forest planks and Towerwood.");
        patch("plantWoodBrackets", "Craft Plant Mega Pack wall brackets from additional wood slabs.");
        patch("naturaWoodNames", "Include the wood species in the names of Natura sticks and bookshelves.");
        patch("bopMahoganySlab", "Show the Biomes O' Plenty mahogany slab in Creative and NEI. Client only.");
        patch(
            "antiquitiesWood",
            "Craft Antiquities furniture from additional woods. Use the same setting on both sides.");
        patch(
            "naturaWorkbenchTools",
            "Use vanilla iron tool colors on Natura's four Nether crafting tables. Client only.");
        patch(
            "woodFinishes",
            "Use Growthcraft bamboo and Biomic's palette on Natura eucalyptus. Rename Natura Darkwood to Shadowwood. Client only.");
        patch(
            "toasterBread",
            "Cooking for Blockheads' toaster makes Pam's toast and corn bread, salted and abyssal toast. Hides the duplicate toast and removes other recipes that produce toast. Needs Cooking for Blockheads and HarvestCraft; use the same setting on client and server.");
        patch(
            "kitchenSneakTake",
            "Sneak-using Cooking for Blockheads' oven top with an empty hand takes the cookware there, and sneak-using its toaster takes the bread back out and stops it. Use the same setting on client and server.");
        patch(
            "toasterLever",
            "Cooking for Blockheads' toaster lever goes down when it starts and pops up when it stops, with a sound for each. The toaster saves and shares whether it runs, so everyone sees it and it keeps toasting after a reload.");
        patch(
            "toasterNoEating",
            "Putting bread into Cooking for Blockheads' toaster no longer also starts eating it when you are hungry, nor does using a full toaster with bread it can toast. Use the same setting on client and server.");
        patch(
            "toasterSaltedBread",
            "SaltyMod's salted bread is drawn in Cooking for Blockheads' toaster without the salt particles beside the loaf, which hung in the air next to the slot. Client only.");
        patch(
            "recipeListScroll",
            "The mouse wheel scrolls Cooking for Blockheads' recipe list only over the list or its scrollbar, not anywhere on the screen.");
        patch("noNaturaClouds", "Natura generates no clouds in any dimension.");
        patch(
            "sharedCritterJar",
            "Use Biomes O' Plenty's Empty Jar for shadow eyes, Twilight Forest fireflies and Ice and Fire pixies. Old empty jars convert in the crafting grid. Catch eyes while invisible. Use the same setting on both sides.");
        patch(
            "iceAndFirePixieJars",
            "Give Mob Rewind Ice and Fire jars the critter jar model, light and sneak-use release. Use the same setting on both sides.");
        patch(
            "preferIceAndFirePixies",
            "When Mob Rewind Ice and Fire is present, suppress Biomes O' Plenty pixies and release Ice and Fire pixies from old jars.");
        patch(
            "pixieJarPlacing",
            "Biomes O' Plenty's pixie jar is set down when used, as Twilight Forest's firefly jar with the pixie flying inside, and shows as that jar in slots and hands; sneak-using it still lets the pixie out, now uncorked. Use the same setting on client and server.");
        patch(
            "fireflyJarRelease",
            "Sneak-using Twilight Forest's firefly jar uncorks it and lets the firefly out, giving back the empty jar (glass bottle without shared jars). As an item the jar shows its fireflies glowing, as a set-down jar does. Use the same setting on client and server.");
        patch(
            "mobRewindSeaNaga",
            "Call Mob Rewind MM's naga Sea Naga in English, including its spawn egg. Enable on the server for death messages.");
        patch(
            "projectZuluRipperFinDepth",
            "Measure Project Zulu's RipperFin spawn depth from the local water surface.");
        patch("batSpawnHeight", "Vanilla bats spawn below the local surface, with the usual seasonal light checks.");
        patch("squidSpawnDepth", "Vanilla squid spawn less than 18 blocks below the local water surface.");
        patch(
            "twilightForestFireflySpawnHeight",
            "Twilight Forest's mobile fireflies spawn below the local surface in the Overworld. Other dimensions keep their usual limit.");
        patch(
            "wildMobsJellyfishDepth",
            "Wild Mobs' jellyfish spawn more than eight blocks below the local water surface. Nether spawns are unchanged.");
        patch(
            "swampSlimeSurface",
            "Vanilla slimes spawn at the surface of swamps at any elevation, with the usual light and moon checks. Includes Forge swamps.");
        patch(
            "disableSlimeChunks",
            "Disable underground slime chunk spawns for vanilla slimes. Swamp spawns work independently.");
        patch(
            "projectZuluBossBarConfig",
            "Project Zulu's boss health bar reads its setting from ProjectZuluConfig.cfg once, instead of loading the file and writing it back twice every frame. Changing that setting then needs a restart. Client only.");
        patch(
            "projectZuluCreeperBlossomTint",
            "Tint Creeper Blossom stems and leaves like local grass. Keep the petals unchanged. Client only.");
        patch("projectZuluHammerPalmSlabs", "Keep Project Zulu's hammers working when palm wood is disabled.");
        patch(
            "projectZuluUniquePotions",
            "Keep unique Project Zulu potions with vanilla durations, redstone for longer effects and glowstone for level II. Its stands accept vanilla Night Vision, Fire Resistance and Leaping for unique recipes. Existing bottles still work. Use the same setting on client and server.");
        patch(
            "projectZuluGamerules",
            "Project Zulu no longer sets keepInventory and its dropInventory, dropHotbar, dropArmor and dropXP gamerules back to its config defaults whenever a world loads, which undid /gamerule changes. It only adds its own gamerules, with those defaults, to a world that lacks them.");
        patch(
            "arcticWolves",
            "Wolves that spawn in snowy biomes have Wild Mobs' arctic coat for life, and pass it on to their pups, so the pack can leave wolves to vanilla. Without Wild Mobs they keep vanilla's looks. Use the same setting on client and server.");
        patch(
            "projectZuluBeetleGait",
            "Project Zulu's beetles walk in a tripod gait, as insects do: the front and rear leg of one side step with the middle leg of the other. Their legs barely moved before. Client only.");
        patch(
            "specialMobsVanillaBiomes",
            "Special Mobs leaves vanilla mobs as they are in the biomes of specialMobsVanillaBiomes, such as the Alpha Grove, where only what Minecraft's Alpha versions had should spawn.");
        patch(
            "projectZuluLizardSounds",
            "Project Zulu's lizard hisses when hurt and dying and chirps now and then, instead of its harsh hurt sound and the player's hurt sound on death, and steps with the sound of the block it walks on, as other mobs do, instead of the iron golem's clanking steps. Past Footsteps then takes its steps over.");
        patch(
            "projectZuluHauntedArmorSets",
            "Project Zulu's haunted armor wears one of the hauntedArmorSets for its dimension, other mods' armor included, instead of always iron or gold.");
        patch(
            "projectZuluPharaohWizard",
            "With Uralte Zauber, Project Zulu's mummy pharaoh holds a pyromancer's wand instead of the ankh and casts from it like an evil wizard: Firebolt at range, Summon Mummy in place of raising mummies, Wither in place of calling ghast fireballs down from the sky, and Life Drain once it is hurt. It still teleports as before. Summon Mummy needs an Uralte Zauber that loads other mods' spells.");
        patch(
            "projectZuluPlaySound",
            "Project Zulu's /playsound, which replaced vanilla's with the player before the sound and a range instead of volume and pitch, is /zuluplaysound, and /playsound is vanilla's again.");
        patch(
            "wildCropsStay",
            "HarvestCraft's and Harvest the Nether's crops stay where they grow wild (grass, sand, netherrack); sowing still needs farmland.");
        patch("pmpOptionNames", "Read Plant Mega Pack's saved Sky rate and healing salve percentage.");
        patch("pmpHarvestCraftBerries", "Plant Mega Pack's berry bushes give HarvestCraft's berries (with foodLinks).");
        patch(
            "realisticTorchesLighters",
            "More items light Realistic Torches' torches, which otherwise only take the vanilla flint and steel: the torchLighters (Natura's flint and blaze) with a normal flame, Netherlicious' soul, foxfire and shadow flint and steels with theirs, the Aether's Zanite and Cinerarium with hellfire, its Zanite and Cyro with cold fire and AAC's Zanite and Ambrosium with ambrosium flame.");
        patch(
            "harvestCraftCandles",
            "HarvestCraft candles smolder and go out like torches. Lighters change the flame and keep the wax colour. Creative candles stay lit and drop unlit candles. Needs Realistic Torches and torchClock. Use the same setting on client and server.");
        patch(
            "torchClock",
            "Torches burn out on AAC's clock (torches category): Realistic Torches' torch, Netherlicious' torches and bone torches, which otherwise burn forever or vanish, and the Aether's torches, which burn forever and are drawn as vanilla's torch with their flame. Each smolders, then becomes an unlit torch that any lighter relights. AAC adds bone torches of the Aether's flames. Burning torches are kept per chunk, so only loaded chunks are looked at, once a second; Realistic Torches no longer ticks every lit torch. Needs Realistic Torches.");
        patch(
            "adjaChestTwilightForest",
            "Let AdjaChest pair Twilight Forest chests after the neighbor check changed in Twilight Forest 2.8.9. Use the same setting on client and server.");
        patch(
            "chestSneakPlacing",
            "A chest placed while sneaking pairs only on purpose: placed against the side of a single chest of its kind, it pairs with that one and takes its facing; placed anywhere else, it stays single. Such a chest never pairs on its own later, and no neighbor takes it. For the chests AdjaChest pairs (vanilla, Netherlicious, Twilight Forest) and, with aetherChestPairs, the Aether's. Needs AdjaChest; use the same setting on client and server.");
        patch(
            "aetherChestPairs",
            "The Aether's Skyroot, Elysian and breakable treasure chests pair as AdjaChest pairs vanilla ones: each with one neighbor of its kind facing the same way, so any number can stand side by side, and placing one turns no other. Needs AdjaChest; use the same setting on client and server.");
        patch("carbonConfig", "Let Carbon Config find Forge settings and early GTNHLib configs. Client only.");
        patch("carbonOlderPing", "Refresh Older Ping Display after a Carbon edit. Client only.");
        patch("carbonVrap", "Apply VRAP settings through its normal setter in Carbon. Client only.");
        patch("carbonExpressionFace", "Show Salamander's animated face on the expression editor button. Client only.");
        patch(
            "carbonConfigKeys",
            "Open Carbon from the Waila and Better Foliage config keys when it replaces their menus. Client only.");
        patch("carbonArchaicFix", "Edit ArchaicFix settings in Carbon. Client only.");
        patch("carbonLLibrary", "Edit LLibrary preferences in Carbon. Client only.");
        patch("carbonNEI", "Edit NEI client settings in Carbon and open NEI Options in a world. Client only.");
        patch("carbonWaila", "Respect server locks and update the Waila HUD from Carbon. Client only.");
        patch("carbonValidation", "Keep Forge input limits, choices and sliders in Carbon. Client only.");
        patch("carbonArrayIndex", "Save edits to the correct Forge list row in Carbon. Client only.");
        patch("carbonBattlegear", "Keep Battlegear rendering and HUD settings in sync with Carbon. Client only.");
        patch("carbonReload", "Apply live settings when Carbon saves or restores a Forge config. Client only.");
        patch("carbonRestarts", "Honor category restart requirements in Carbon. Client only.");
        patch("catalogueDistantHorizons", "Open Distant Horizons settings from Catalogue Vintage. Client only.");
        patch(
            "carbonPlantMegaPack",
            "Edit Plant Mega Pack settings in Carbon and open its plant and decorator editors. Client only.");
        patch("carbonDistantHorizons", "Use Carbon for the Distant Horizons settings screen. Client only.");
        patch("carbonOriginalSettings", "Show a Forge config button alongside Carbon. Client only.");
        patch(
            "carbonBackupReturn",
            "Close the Carbon backup selector when returning to the settings list. Client only.");
        patch("scrollCarbon", "Use Scrolling Extras in Carbon Config. Client only.");
        patch("scrollCodeChickenCore", "Use Scrolling Extras in CodeChickenCore panes. Client only.");
        patch(
            "catalogueMetadata",
            "Fill missing logos, websites, issue trackers and licenses in Catalogue Vintage. Show license icons with Minemoticon. Client only.");
        patch("catalogueLayout", "Fit long mod names, versions and IDs in Catalogue Vintage. Client only.");
        patch("scrollCatalogue", "Use Scrolling Extras in Catalogue. Client only.");
        patch(
            "angelicaSliderDrag",
            "Keep dragging Angelica video sliders outside the track until release. Client only.");
        patch(
            "angelicaSliderPrecision",
            "Use physical pixels for Angelica video sliders. Shift-drag for one step per two pixels. Client only.");
        patch("angelicaScrollbar", "Drag Angelica video scrollbars once per frame. Client only.");
        patch("angelicaWheel", "Keep wheel events received between Angelica list draws. Client only.");
        patch("resourcePackHeader", "Clip resource pack headings with Clear My Background. Client only.");
        patch("scrollIris", "Use Scrolling Extras in Angelica shader and lighting lists. Client only.");
        patch("scrollServerUtilities", "Use Scrolling Extras in ServerUtilities. Client only.");
        patch("scrollStructureMemory", "Use Scrolling Extras in Structure Memory. Client only.");
        patch("scrollShaderTuning", "Use Scrolling Extras in the shader tuning screen. Client only.");
        patch("scrollAtlas", "Use Scrolling Extras in Antique Atlas marker lists. Client only.");
        patch("scrollWaila", "Use Scrolling Extras in Waila tables. Client only.");
        patch("scrollBattlegear", "Use Scrolling Extras in Battlegear lists. Client only.");
        patch("scrollPlantMegaPack", "Scroll Plant Mega Pack lists with the mouse wheel. Client only.");
        patch(
            "pmpListBackground",
            "Use Clear My Background in Plant Mega Pack lists and improve plant and decorator detail contrast. Client only.");
        patch("scrollProjectZulu", "Use Scrolling Extras in Project Zulu spawner lists. Client only.");
        patch("carbonFileIcons", "Keep Carbon file icons visible as they scroll under the toolbar. Client only.");
        patch("catalogueIcons", "Load Catalogue list images in the background. Client only.");
        patch("carbonWheel", "Use lwjgl3ify wheel units on Carbon screens. Client only.");
        patch("carbonListHover", "Check only the hovered Carbon row for tooltips and wheel input. Client only.");
        patch("carbonHideLogo", "Remove the top left Carbon mod page button. Client only.");
        patch("carbonBackground", "Use Clear My Background behind Carbon settings and dropdowns. Client only.");
        patch("carbonPrompts", "Use white shadowed text on Carbon restart and confirmation screens. Client only.");
        patch(
            "carbonColumns",
            "Give Carbon labels more room. Show at most two columns on narrow screens. Client only.");
        patch(
            "carbonDashboardWidgets",
            "Hide Uralte Zauber stats and the Better Sleeping bar while a Carbon Config screen is open. Requires Dashboard. Client only.");
        patch(
            "carbonTooltips",
            "Hide redundant keys and fit descriptions to the footer at normal text size or smaller. Client only.");
        patch(
            "configColorPicker",
            "Show AngelLib color pickers for the button hover and loading bar colors. Client only.");
        patch("carbonColorPicker", "Show AngelLib colour pickers beside supported Carbon color settings. Client only.");
        patch("carbonSlotGrids", "Pick Dashboard and DuraDisplay text positions from grids. Client only.");
        patch("carbonWrapLabels", "Wrap long setting names onto two lines in Carbon. Client only.");
        patch("carbonTools", "Open mod tools such as HUD, font and sound editors directly from Carbon. Client only.");
        patch("carbonVisibility", "Hide settings and categories that mods mark as hidden in Forge. Client only.");
        patch("carbonLabels", "Localize Forge settings in Carbon Config. Client only.");
        patch(
            "carbonMobGroups",
            "Group Mob Rewind settings by creature in Carbon. Requires carbonLabels. Client only.");
        patch(
            "carbonFiles",
            "Remove duplicate file entries and match Forge configs to their owners in Carbon. Client only.");
        patch(
            "mainMenuInfo",
            "Draw an info icon and show game versions and mod counts on Custom Main Menu's aacInfo button. Client only.");
        patch(
            "worldListScrollbar",
            "Move the singleplayer scrollbar four pixels right to leave a gap after Wawel Auth's account faces. Client only.");
        patch(
            "worldListText",
            "Shorten long world list entries before Wawel Auth's account faces. Keep the last-played date when it fits. Client only.");
        patch(
            "fluxLoadingProgress",
            "Show Et Futurum's modern loading bar over FluxLoading, without the chunk grid. Requires modernLoadingScreen in Et Futurum. Client only.");
        patch(
            "worldLoadingInfo",
            "Show completed stages, current world loading tasks and counters over the FluxLoading background. Requires fluxLoadingProgress. Client only.");
        patch(
            "worldLoadingMemory",
            "Show JVM heap usage while loading a world with the F3 debug display enabled. Requires worldLoadingInfo. Client only.");
        patch(
            "panoramaPreview",
            "Use a second context for the moving panorama during client world setup on SDL builds of lwjgl3ify. Requires panoramaFrameRate. Client only.");
        patch(
            "panoramaFrameRate",
            "Animate Panoramaxxing's FluxLoading background at up to 60 FPS while waiting for the integrated server. Client only.");
        patch(
            "fluxLoadingPause",
            "Hold the camera until FluxLoading fades out. Pause gameplay in private single-player worlds while terrain loads.");
        patch(
            "fluxLoadingAudio",
            "Fade sound in with FluxLoading in private single-player worlds. Requires fluxLoadingPause.");
        patch(
            "fluxLoadingTerrain",
            "Keep the FluxLoading screenshot until Angelica draws terrain. Allow up to 1.5 seconds for Distant Horizons and at most five seconds in total before the usual fade delay. Client only.");
        patch(
            "fluxLoadingTransition",
            "Skip FluxLoading's mouse lock without a screenshot and hide the hotbar until the screenshot starts fading. Client only.");
        patch(
            "fluxLoadingThumbnails",
            "Stop FluxLoading from overwriting icon.png when its world list thumbnails are disabled. Client only.");
        patch(
            "fluxLoadingResize",
            "Keep FluxLoading screenshots centered and in proportion when the window changes size. Client only.");
        patch(
            "betterFoliageShortGrass",
            "With Angelica shaders, Better Foliage 2's short grass gets the lighting and wind of vanilla tall grass. The grass block underneath keeps its own shading. Client only.");
        patch(
            "betterFoliageSaltGrass",
            "Better Foliage 2 uses SaltyMod's grass overlay color for the tufts on salt grass, with or without shaders. Client only.");
        patch(
            "betterFoliageFilterCache",
            "Better Foliage's block filters keep their answers in a bit mask per block, safe across threads and read without making garbage. Angelica draws chunks on several threads, and the plain map Better Foliage used could find a block and then give back nothing, crashing the game (NullPointerException in BlockFilterSet.matches); its lookups also made half the garbage of drawing chunks. Client only.");
        patch(
            "naturaBerriesStandDown",
            "Natura's wild berry bushes are not generated in Biomic's overworld while wildFoodInBiomic is on.");
        patch(
            "saltyModBeeNests",
            "SaltyMod's bee nests are seeded per chunk, so a seed gives the same nests; none in Biomic's overworld while beeNestsInBiomic is on.");
        patch(
            "saltyModEtFuturumSounds",
            "Flattening SaltyMod's Salt Grass with a shovel and stripping its Bee Burrows play Et Futurum's sounds. SaltyMod 2.1.3 names them in a sound domain nothing registers, so they were silent. Needs Et Futurum.");
        patch(
            "twilightForestFireflyGlow",
            "Twilight Forest's fireflies glow over water: the glow of firefly blocks and of the tiny and ambient fireflies is drawn after water, without depth. Drawn before it, the glow cut a dark hole into the water behind it. Client only.");
        patch(
            "twilightForestFireflyShader",
            "With an Angelica shader pack active, replace Twilight Forest's flat firefly glows with pulsing green lights. Needs twilightForestFireflyGlow. Client only.");
        patch(
            "twilightForestFireflyColors",
            "Supernova gives Twilight Forest's fireflies and firefly jars green light. Overrides in supernova-colors.cfg still win. Use the same setting on client and server.");
        patch(
            "angelicaDsWeather",
            "Dynamic Surroundings' rain sounds, splashes and auroras work with Angelica's weather, which otherwise skips them. The game stops at startup if Angelica or Dynamic Surroundings changed in a way the patch doesn't fit.");
        patch(
            "ruinsEndlessIdsStats",
            "Ruins sizes its biome statistics for EndlessIDs' biome IDs, which otherwise overflow them.");
        patch(
            "ruinsWorldHandles",
            "Ruins keeps each world's records apart: in single player a world opened after another in the same game used the first world's, so it skipped that world's chunks and ruin spots and wrote its ruins into that world's file.");
        patch(
            "distantHorizonsBlockStates",
            "Distant Horizons compares adjacent blocks and checks its wrapper cache before creating temporary block states during chunk scans.");
        patch(
            "distantHorizonsChunkHash",
            "Distant Horizons hashes chunk coordinates without allocating an array for each lookup.");
        patch(
            "distantHorizonsChunkTasks",
            "Distant Horizons generates each chunk for its distant terrain as its own server task, so its tick budget applies between chunks instead of letting nine fresh chunks hold one tick and lag the server for seconds. The game stops at startup if Distant Horizons changed in a way the patch doesn't fit.");
        patch(
            "distantHorizonsQuickShutdown",
            "Distant Horizons cancels the work it queued for the server thread before it shuts down, instead of waiting for it in vain: quitting a single-player world no longer holds the game for 10 seconds (long enough for the desktop to report it not responding), nor a server's stop for 5. The game stops at startup if Distant Horizons changed in a way the patch doesn't fit.");
        patch(
            "reccomplexBedrock",
            "Recurrent Complex measures underground structures' heights from the bedrock floor in tall Biomic worlds. Affects newly generated structures only.");
        patch(
            "reccomplexNaturalFill",
            "Recurrent Complex fills the ground under a structure once per column, instead of queueing columns again and again, which could hold the server for seconds. The game stops at startup if Recurrent Complex changed in a way the patch doesn't fit.");
        patch(
            "reccomplexVillages",
            "Recurrent Complex doesn't build its natural structures into villages, where a graveyard could stand inside a house: a structure whose ground plan meets a village's and that reaches near the surface is not placed. Dungeons deep under a village still are. The game stops at startup if Recurrent Complex changed in a way the patch doesn't fit.");
        patch(
            "betterSleepingFixes",
            "Better Sleeping ends the night as soon as its share of players is asleep, not only when someone gets into bed; its sleeping message shows the real share, lying in bed makes nobody tired and the sleep bar's marker follows guiOffsetLeft.");
        patch(
            "betterSleepingDashboard",
            "With Dashboard, Better Sleeping's sleep bar and Ring Watch time can be moved, resized and hidden in Dashboard's HUD editor. Moving them there overrides guiOffsetLeft and guiOffsetTop. The game stops at startup if Better Sleeping changed in a way the patch doesn't fit.");
        patch(
            "wailaChromaticGlState",
            "When Chromatic Tooltips Compat draws WAILA's box, the box puts back the drawing state it changes, as WAILA's own box does. HUD elements drawn after it, like Better Sleeping's sleep bar, no longer get black boxes around them while you look at plants, doors and other blocks with a flat icon. The game stops at startup if WAILA changed in a way the patch doesn't fit.");
        patch(
            "wailaHideLiving",
            "With Vintage Damage Indicators, WAILA shows no box for mobs, animals and players, which Vintage Damage Indicators already shows, nor for the parts of large mobs like the Colossoteus, which it showed as unknown. Item frames, minecarts, boats and other entities keep theirs. The game stops at startup if WAILA changed in a way the patch doesn't fit.");
        patch(
            "wailaModNameSneaking",
            "WAILA names the mod of a block or entity at the bottom of its box only while you sneak. The game stops at startup if WAILA changed in a way the patch doesn't fit.");
        patch(
            "wawlaLightLevelSneaking",
            "Wawla's light level shows in WAILA's box only while you sneak. The game stops at startup if Wawla changed in a way the patch doesn't fit.");
        patch(
            "hangGliderNerf",
            "OpenBlocks' hang glider glides about 2.5 blocks per block of height instead of 6, dives at a third of the speed, wears out after 4 minutes in the air and is repaired with leather.");
        patch(
            "openBlocksGraveHeight",
            "OpenBlocks places graves up to its maximalPosY (249 by default) below a world's top rather than below Y=256, so in a taller world (Hohenangst's 512) a player who dies high up gets a grave there, not one clamped down to Y=249.");
        patch(
            "aetherParachuteRider",
            "The Aether's parachutes vanish when their rider changes worlds or dies, instead of following them into another dimension, which crashes servers.");
        patch(
            "aetherGloveAccessories",
            "The Aether's copper and netherite gloves can be worn when their own Et Futurum recipe option is on; the Aether mixes the two up.");
        patch(
            "aetherWingFlap",
            "Each player's Aether wings flap with their own beat, slowly while they stand. The Aether flapped them with the beat of whoever was drawn before, and took other players for always flying.");
        patch(
            "aetherJumpingField",
            "The Aether finds the field telling whether a player is jumping once, instead of every tick for every player, when it first tried a name that only exists in development and so created an exception each time.");
        patch(
            "bopNoWorldTypeScreen",
            "Biomes O' Plenty doesn't show its world type screen before Create World; the pack picks the world type.");
        patch(
            "distantHorizonsNoDevBuildMessage",
            "Distant Horizons doesn't warn in chat that it is a nightly/unstable build; the pack uses that build on purpose. Its other chat warnings stay.");
        patch(
            "etFuturumNoExperimentalMessage",
            "Et Futurum doesn't warn in chat about its experimental features, which Biomic turns on; the warning stays in the log.");
        patch(
            "dimDoorsEntityChunkGen",
            "A mob going through a Dimensional Doors door can generate the pocket behind it. Hodgepodge's preventEntityChunkLoading hands entity ticks empty chunks, so the dungeon was built into nothing and the game crashed.");
        patch(
            "structureMemoryUnbindMark",
            "Unbind Structure Memory's hidden N shortcut. You can still mark a spot from the Structure Memory screen. Client only.");
        patch(
            "structureMemoryPerSave",
            "Structure Memory keeps one memory per save (or server), instead of sharing it between saves with the same seed (or servers with the same spawn). A world's memory from before is no longer read.");
        patch(
            "structureMemoryTrackedBlocks",
            "Structure Memory looks up the blocks its structure rules name in a table built once, instead of walking every rule for every block of every chunk it scans, which took a fifth of the client's time. Client only.");
        patch(
            "battleTowersTallWorlds",
            "Battle Towers find the ground from the top down and build their floors relative to the world's ground level instead of vanilla's fixed heights, so they spawn in Biomic's tall worlds standing on the surface (searching up from a fixed height stopped at the first cave, and towers rose half buried from cave floors); a chunk becomes a site only by battleTowerChance, and the lines it printed for every new chunk go to the debug log.");
        patch(
            "battleTowersSites",
            "Battle Towers no longer forgets its towers when another world loads or saves, which put new towers next to old ones, and skips sites where Recurrent Complex or Ruins already built.");
        patch(
            "battleTowersBiomes",
            "Battle Towers checks its biome list at the spot where a tower would stand. It read the biome 16 times closer to the world's origin than the chunk, so a biome switched off in its config lost its towers somewhere else.");
        patch(
            "battleTowersUndergroundCollapse",
            "An underground Battle Tower stays standing when its golem dies, as at vanilla depths. Battle Towers only spared towers whose golem stood at y=50 or below; in tall worlds an underground tower's golem stands far above that, on the bottom floor, and the collapse's six explosions went off where the player stood and in the rock below.");
        patch(
            "etFuturumStickyBlocks",
            "Use modern collision shapes for Et Futurum slime and honey, bounce on full-height slime and keep a bed bounce from changing midair. Match this setting on both sides.");
        patch(
            "etFuturumHoneyDrips",
            "Full Et Futurum bee nests and beehives let fall only the share of their honey drips set by beeHoneyDrips. Client only.");
        patch(
            "gaiaSkipIntegrations",
            "Skip GaiaTweaks' late mixins for other mods, including the Aether and Battle Towers. Use the same setting on client and server.");
        patch("gaiaKeepWolfCoats", "Keep the normal wolf coat and collar when a wolf is named Alfredo. Client only.");
        patch(
            "gaiaUnbindAchievements",
            "Leave GaiaTweaks' achievements key unbound so Dashboard can use L. Client only.");
        patch(
            "gaiaBiomicCaves",
            "Generate GaiaTweaks cave biomes in new Biomic overworld chunks. Adjust cave heights in tall worlds and limit icy stone to exposed surfaces.");
        patch(
            "golemTweaksHealing",
            "Heal Et Futurum snow golems with held or thrown snowballs using Golem Tweaks' snowGolemHealAmount. Use the same setting on client and server.");
        patch(
            "golemTweaksShearing",
            "Disable shearing on Golem Tweaks snow golems while Et Futurum's shearable snow golems are enabled. Use the same setting on client and server.");
        patch(
            "etFuturumConcreteTracking",
            "Falling concrete powder turns into concrete in the first water it reaches from the falling block itself, instead of from Et Futurum's per-tick tracking, which crashed the server (ConcurrentModificationException in doConcreteTracking), made two concrete from one powder falling fast into deep water, and kept powder whose chunk had unloaded.");
        patch(
            "arrowsCatchFire",
            "Arrows catch fire flying through fire or lava, and a burning arrow sets off the TNT minecart it hits, as on modern versions. Dimensional Doors' 6.x traps shoot arrows through fire with this, fire charges without it.");
        patch(
            "villageNamesFlatLookup",
            "Village Names finds a village's name horizontally, so its sign, Antique Atlas marker and waystones agree in tall worlds; it used to name a village twice, at vanilla's height and at its real one.");
        patch(
            "angelicaShaderLogo",
            "Show the Angelica logo on the shader pack screen. Hover for the name and version. Requires Minemoticon. Client only.");
        patch(
            "angelicaDimensionShaderOptions",
            "Shader packs use a dimension's own option values there, from config/adventuraarcanacore/shader_dimensions/DIMENSION/PACK.txt (for Limbo: no clouds or stars, a darker atmosphere), instead of drawing every modded dimension like the overworld.");
        patch(
            "angelicaShaderBlockAliases",
            "Shader packs treat the modded blocks in shaderBlockAliases like the vanilla blocks they name (Dimensional Doors' Fadebloom waves like a flower).");
        patch(
            "supernovaColorStrength",
            "Supernova's colored light keeps as much color at each brightness as coloredLightStrength says, instead of fading dim light toward white. Client only.");
        patch(
            "coloredDynamicLights",
            "Angelica's dynamic lights (held, worn, dropped and burning) take colors: a block item the one Supernova gives the block, other items the one in itemLightColors, fire Supernova's fire color. Angelica keeps them white otherwise. Client only.");
        patch(
            "coloredLightDebug",
            "The /lightdebugblock and /lightdebughand client commands: trace the colored light of the block you look at, or of the held item's dynamic light, from the light engine to the colors Angelica draws, in chat and the log; with emit, give that block type or item a light level for the game. Does nothing until used. Client only.");
        patch(
            "aetherSkyrootDoorIcon",
            "The Aether's Skyroot Door item draws its icon instead of the missing texture (it asked for the file with the wrong case), and WAILA shows the door with that icon and its name.");
        patch(
            "biblioCraftEasterEggDrops",
            "BiblioCraft's easter egg (mobs and players with certain names drop its tools when they die) drops nothing for tools switched off in its config, instead of stacks without an item that crash the game.");
        patch(
            "biblioCraftNoReadingEnchant",
            "BiblioCraft's Reading enchant, a helmet version of its Reading Glasses, can't be had from the enchanting table, books or anvils.");
        patch(
            "wildMobsSeaScorpionSpawnCap",
            "Wild Mobs' sea scorpions count against the water creature cap they spawn under, instead of against none of it (they spawned without end, tens of thousands in Biomic's deep oceans, bringing the server to a crawl) and against the monster cap.");
        patch(
            "wildMobsSkeletonWolfGhosts",
            "Only the server gives Wild Mobs skeletons their skeleton wolves. Clients spawned wolves of their own for skeletons the server sent them, which nothing ever removed: thousands piled up over a session, ticking and drawn, until frame rates fell.");
        patch(
            "wildMobsCreatureBucketAim",
            "Wild Mobs' jellyfish and sea scorpion buckets do nothing when used with no block in reach, instead of crashing the game.");
        patch(
            "wildMobsNetherJellyfishBucketList",
            "Wild Mobs' lava jellyfish bucket lists only the Nether Medusa Bucket in the creative tabs and NEI, instead of six copies of the water jellyfish buckets that release only into lava. Client only.");
        patch(
            "mowziesMobsFoliaathSoil",
            "Mowzie's Mobs' Foliaath seeds take on any grass or dirt, such as Biomes O' Plenty's, the Aether's or coarse dirt, not only vanilla grass and dirt. Farmland still doesn't.");
        patch(
            "mowziesMobsBlowgunAim",
            "In first person, Mowzie's Mobs' blowgun is held level from the mouth toward the crosshair while it is blown, instead of in the bow's drawing pose. Client only.");
        patch(
            "adventureBackpackTools",
            "Adventure Backpack accepts scythes, kamas, fire starters, the Cooper's Mallet, the Bug Net and Twilight Forest utility items in its tool slots. The Ring of Thalek goes in regular storage.");
        patch(
            "adventureBackpackConjuredItems",
            "Keep Uralte Zauber's conjured items out of Adventure Backpacks so shift-clicking cannot lose them and tool cycling cannot store them.");
        patch(
            "adventureBackpackWornTankLight",
            "Adventure Backpack lights the fluid in a worn backpack's, copter pack's or coal jetpack's tanks where the wearer is, as it does for a placed backpack; it used to take the light of whatever CodeChickenLib drew last, often dark or black.");
        patch(
            "netherliciousLanternBaubles",
            "Netherlicious' lanterns, except the redstone ones, are worn in a Baubles Expanded belt slot, like Et Futurum's, and Even Mo' Bends hangs them from the belt. Needs Netherlicious and Baubles Expanded; use the same setting on client and server.");
        patch(
            "netherliciousLanternColors",
            "Supernova lights Netherlicious' fire lanterns warm, like Et Futurum's lantern, and its lit redstone lanterns red, like a redstone torch, instead of both white. supernova-colors.cfg still overrides them. Needs Netherlicious and Supernova.");
        configuration.setCategoryLanguageKey(Categories.BIOMIC, AdventuraArcanaCore.MODID + ".config.biomic");
        configuration.setCategoryComment(
            Categories.BIOMIC,
            "The pack's additions to Biomic's worlds, each applied only with Biomic and the mods it names. Changes need a restart.");
        configuration.setCategoryRequiresMcRestart(Categories.BIOMIC, true);
        pmpIvyForVines = biomic(
            "pmpIvyForVines",
            "Vanilla's vine becomes Plant Mega Pack's ivy in Biomic's worlds (Swedish where hot and wet, Japanese elsewhere). Needs Plant Mega Pack.");
        wildFoodInBiomic = biomic(
            "wildFoodInBiomic",
            "HarvestCraft's food grows wild in Biomic's habitats (crop patches, berry bushes, fruit groves, fruiting vines), and HarvestCraft's own gardens, fruit trees, hives and salt stand down there. Needs HarvestCraft.");
        beeNestsInBiomic = biomic(
            "beeNestsInBiomic",
            "Et Futurum's bee nests hang on trees in Biomic's habitats, the only wild hives there. Needs Et Futurum Requiem.");
        pmpBambooInBiomic = biomic(
            "pmpBambooInBiomic",
            "Origen's bamboo grows as Plant Mega Pack's species in Biomic's worlds (Moso by default, Tropical Blue in the sinkhole's jungle, Giant Timber in the fossilized fenlands), and Growthcraft's bamboo stands down. Needs Plant Mega Pack.");
        madakeInBiomic = biomic(
            "madakeInBiomic",
            "Regions Unexplored's bamboo tree is Madake in Biomic's worlds and grows in both of the Bamboo Forest's tree groups.");
        bambooShootsInBiomic = biomic(
            "bambooShootsInBiomic",
            "Bamboo shoots grow wild where their bamboo grows in Biomic's habitats, and HarvestCraft's generic shoot crop becomes a Moso shoot when a chunk generates. Needs HarvestCraft (enableBambooShoots).");
        floraInBiomic = biomic(
            "floraInBiomic",
            "Other mods' plants in Biomic's habitats (Plant Mega Pack's above all, BOP's, SaltyMod's, Natura's), epiphytes and tree mushrooms on trunks, vines, water plants, flower patches and the sky islands' plants; Plant Mega Pack's own generator stands down. Each plant needs its mod.");
        leafDecorInBiomic = biomic(
            "leafDecorInBiomic",
            "Origen's leaf decor in BOP's and Plant Mega Pack's plants: their shrubs in bush clumps, ivy and flowering vines on cliffs, moss and willow on walls. Each plant needs its mod.");
        netherFoodInBiomic = biomic(
            "netherFoodInBiomic",
            "Harvest the Nether grows wild in Biomic's Tartarus: its crops in patches by biome, glow flowers over Soul Valley, ignis trees here and there; its own gardens and trees stand down. Needs Harvest the Nether.");
        decorInBiomic = biomic(
            "decorInBiomic",
            "BOP's and Plant Mega Pack's blocks in Biomic's cave and sea decoration: moss, ivy, glowshrooms, stone formations, bones and miner's delight in caves; Plant Mega Pack's kelp, eelgrass, sea plants and corals in the seas, in place of Biomic's ported seagrass and algae. Each block needs its mod.");
        configuration.setCategoryLanguageKey(Categories.SOUNDS, AdventuraArcanaCore.MODID + ".config.sounds");
        configuration.setCategoryComment(Categories.SOUNDS, "The pack's sound changes.");
        caveMoods = configuration.get(
            Categories.SOUNDS,
            "caveMoods",
            false,
            "Vanilla's random cave sounds play underground, with the ones Et Futurum adds. Off so scary sounds come from real creatures; other mods' replacements, such as Netherlicious's Nether moods, still play. Client side.")
            .setLanguageKey(AdventuraArcanaCore.MODID + ".config.caveMoods")
            .getBoolean();
        wolfHowls = configuration
            .get(
                Categories.SOUNDS,
                "wolfHowls",
                true,
                "Wild wolves howl at night in the Overworld, and wild wolves nearby may join in. Server side.")
            .setLanguageKey(AdventuraArcanaCore.MODID + ".config.wolfHowls")
            .getBoolean();
        configuration.setCategoryLanguageKey(Categories.MOBS, AdventuraArcanaCore.MODID + ".config.mobs");
        configuration.setCategoryComment(Categories.MOBS, "Mobs AAC adds. Changes need a restart.");
        configuration.setCategoryRequiresMcRestart(Categories.MOBS, true);
        giraffe = configuration.get(
            Categories.MOBS,
            "giraffe",
            false,
            "Giraffes in savannas, with Naturalist's model, sounds and textures, which Dep Ensurer fetches only while this is on. Needs Behavioral, Salamander and Dep Ensurer; use the same setting on client and server.")
            .setLanguageKey(AdventuraArcanaCore.MODID + ".config.giraffe")
            .getBoolean();
        giraffeSpawnWeight = configuration.get(
            Categories.MOBS,
            "giraffeSpawnWeight",
            6,
            "Giraffe spawn weight in savannas, in groups of 1 to 3; 0 for none. Spawn managers such as JustAnotherSpawner can override it.",
            0,
            1000)
            .setLanguageKey(AdventuraArcanaCore.MODID + ".config.giraffeSpawnWeight")
            .getInt();
        configuration.setCategoryLanguageKey(Categories.TORCHES, AdventuraArcanaCore.MODID + ".config.torches");
        configuration.setCategoryComment(
            Categories.TORCHES,
            "Torches that burn out, after Realistic Torches: Realistic Torches' torch, Netherlicious' soul, foxfire and shadow torches and bone torches, and the Aether's ambrosium, hellfire and ethereal (cold fire) torches with AAC's bone torches of those flames. A lit torch smolders for the last tenth of its time, then becomes an unlit torch (the wooden ones Realistic Torches', the bone ones AAC's), which it also drops. Any lighter relights it, into its own flame. HarvestCraft candles keep their wax colour and share settings by flame. Each torch has its own settings below; Realistic Torches' torch.burnoutTime no longer applies. Needs Realistic Torches (Netherlicious for its torches and every bone torch, the Aether for its flames) and the torchClock patch. Changes need a restart.");
        configuration.setCategoryRequiresMcRestart(Categories.TORCHES, true);
        torchLighters = configuration.get(
            Categories.TORCHES,
            "torchLighters",
            new String[] { "Natura:natura.flintandblaze" },
            "Items that light torches with a normal flame, like the vanilla flint and steel, as registry names. Needs the realisticTorchesLighters patch.")
            .setLanguageKey(AdventuraArcanaCore.MODID + ".config.torchLighters")
            .getStringList();
        torchRainDelay = configuration.get(
            Categories.TORCHES,
            "rainDelay",
            100,
            "Ticks a torch must stand in the rain before it goes out, if rain puts it out (20 ticks = 1 second). Rain is looked for once a second.",
            0,
            72000)
            .setLanguageKey(AdventuraArcanaCore.MODID + ".config.rainDelay")
            .getInt();
        torchesBurnUnloaded = configuration.get(
            Categories.TORCHES,
            "burnUnloaded",
            true,
            "Torches keep burning while their chunk is unloaded, catching up when it loads again; off pauses them while nobody is near. Rain only reaches torches in loaded chunks.")
            .setLanguageKey(AdventuraArcanaCore.MODID + ".config.burnUnloaded")
            .getBoolean();
        glowstonePaste = configuration.get(
            Categories.TORCHES,
            "glowstonePaste",
            true,
            "Glowstone paste, from glowstone dust, clay and a water bucket, turns a lit Realistic Torches torch into a vanilla torch that never goes out. Needs Realistic Torches.")
            .setLanguageKey(AdventuraArcanaCore.MODID + ".config.glowstonePaste")
            .getBoolean();
        ambrosiumLighter = configuration.get(
            Categories.TORCHES,
            "ambrosiumLighter",
            true,
            "Zanite and Ambrosium, from an ambrosium shard and a zanite gemstone, lights torches with ambrosium flame, as the Aether's Zanite and Cinerarium lights them with hellfire and its Zanite and Cyro with cold fire. Needs the Aether and Realistic Torches.")
            .setLanguageKey(AdventuraArcanaCore.MODID + ".config.ambrosiumLighter")
            .getBoolean();
        for (String[] torch : TORCH_KINDS) {
            String category = Categories.TORCHES + "." + torch[0];
            configuration.setCategoryLanguageKey(category, AdventuraArcanaCore.MODID + ".config.torches." + torch[0]);
            configuration.setCategoryComment(category, torch[1] + ".");
            torchBurnout.put(
                torch[0],
                configuration.get(
                    category,
                    "burnout",
                    72000,
                    "Ticks until it goes out, the last tenth smoldering (20 ticks = 1 second). 0 or less: it never does.")
                    .setLanguageKey(AdventuraArcanaCore.MODID + ".config.torchBurnout")
                    .getInt());
            torchRain.put(
                torch[0],
                configuration
                    .get(
                        category,
                        "rain",
                        !torch[0].startsWith("soul") && !torch[0].startsWith("ethereal"),
                        "Whether rain puts it out (after rainDelay), and keeps it from being lit.")
                    .setLanguageKey(AdventuraArcanaCore.MODID + ".config.torchRain")
                    .getBoolean());
        }
        dropStaleKeys();
        if (configuration.hasChanged()) {
            configuration.save();
        }
    }

    private static boolean biomic(String key, String comment) {
        return configuration.get(Categories.BIOMIC, key, true, comment)
            .setLanguageKey(AdventuraArcanaCore.MODID + ".config." + key)
            .setRequiresMcRestart(true)
            .getBoolean();
    }

    private static net.minecraftforge.common.config.Property itemLightColorsProperty() {
        return configuration.get(
            Categories.GENERAL,
            "itemLightColors",
            new String[0],
            "Colors of the dynamic light of items that aren't blocks, held, worn or dropped, as modid:item=r,g,b for every metadata or modid:item:meta=r,g,b for one (0 to 15 each). Block items take the color Supernova gives their block (supernova-colors.cfg). /lightcolor sets both. Needs the coloredDynamicLights patch. Client only.")
            .setLanguageKey(AdventuraArcanaCore.MODID + ".config.itemLightColors");
    }

    /** Stores itemLightColors (from /lightcolor) and saves the file. */
    public static void setItemLightColors(String[] entries) {
        itemLightColorsProperty().set(entries);
        configuration.save();
        itemLightColors = entries;
        industries.angelic.adventuraarcanacore.compat.ItemLightColors.load(entries);
    }

    static InventoryChatMode readInventoryChat(Configuration config) {
        ConfigCategory patches = config.getCategory(Categories.PATCHES);
        Property previous = patches.get(InventoryChatMode.KEY);
        InventoryChatMode mode = InventoryChatMode.parse(previous == null ? null : previous.getString());
        // Forge keeps an existing property's type even when a string is requested.
        if (previous != null && previous.getType() != Property.Type.STRING) patches.remove(InventoryChatMode.KEY);
        Property property = config.get(
            Categories.PATCHES,
            InventoryChatMode.KEY,
            "wrap",
            "Off leaves chat unchanged. Wrap fits messages beside inventories. Fade softens the right edge without rewrapping. Client only. Restart Minecraft to apply.",
            new String[] { "off", "wrap", "fade" })
            .setLanguageKey(AdventuraArcanaCore.MODID + ".config.inventoryChat")
            .setRequiresMcRestart(true);
        String value = mode.name()
            .toLowerCase(java.util.Locale.ROOT);
        if (!value.equals(property.getString())) property.set(value);
        return mode;
    }

    private static void patch(String key, String comment) {
        configuration.get(Categories.PATCHES, key, true, comment)
            .setLanguageKey(AdventuraArcanaCore.MODID + ".config." + key)
            .setRequiresMcRestart(true);
    }

    /**
     * Drops the keys of options a former version had: they stay in the file without a comment, and so show on the
     * config screen without a description. Every current option gets its comment while syncing.
     */
    private static void dropStaleKeys() {
        for (String name : configuration.getCategoryNames()) {
            ConfigCategory category = configuration.getCategory(name);
            for (String key : new ArrayList<>(category.keySet())) {
                Property property = category.get(key);
                if (property.comment == null || property.comment.trim()
                    .isEmpty()) category.remove(key);
            }
        }
    }

    public static Configuration getRawConfig() {
        return configuration;
    }
}
