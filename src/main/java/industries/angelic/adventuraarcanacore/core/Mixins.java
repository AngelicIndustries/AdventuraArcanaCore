package industries.angelic.adventuraarcanacore.core;

import com.gtnewhorizon.gtnhmixins.builders.IBaseTransformer.Phase;
import com.gtnewhorizon.gtnhmixins.builders.IMixins;
import com.gtnewhorizon.gtnhmixins.builders.MixinBuilder;

import industries.angelic.adventuraarcanacore.unify.PreferredStacks;

/** Patch registrations. See docs/MIXINS.md for early, late, sided and conditional examples. */
public enum Mixins implements IMixins {

    CONTROL_CATEGORIES(new MixinBuilder("Group related key bindings in Controls").setPhase(Phase.EARLY)
        .setApplyIf(() -> PatchSwitches.enabled("controlCategories"))
        .addClientMixins("minecraft.MixinControlCategories")),
    CONTROL_LABELS(new MixinBuilder("Clarify control labels").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.CONTROLLING)
        .setApplyIf(() -> PatchSwitches.enabled("controlCategories"))
        .addClientMixins("controlling.MixinKeyLabel", "controlling.MixinActionLabel")),
    CONTROL_HINTS(new MixinBuilder("Show extra shortcuts in Controls").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.CONTROLLING)
        .setApplyIf(() -> PatchSwitches.enabled("controlHints"))
        .addClientMixins(
            "controlling.MixinShortcutMarker",
            "controlling.MixinShortcutTooltip",
            "controlling.MixinShortcutHighlight",
            "controlling.MixinShortcutSearch")),
    CHAT_SCROLL_OFFSET(new MixinBuilder("Read the visible chat input range").setPhase(Phase.EARLY)
        .setApplyIf(() -> PatchSwitches.enabled("salutationSuggestions"))
        .addClientMixins("minecraft.AccessorTextScroll")),
    SALUTATION_SUGGESTIONS(new MixinBuilder("Complete commands at the caret").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.SALUTATION)
        .setApplyIf(() -> PatchSwitches.enabled("salutationSuggestions"))
        .addClientMixins("salutation.MixinCommandSuggestions")),
    INVENTORY_CHAT(new MixinBuilder("Fit chat beside inventories").setPhase(Phase.EARLY)
        .setApplyIf(() -> PatchSwitches.enabled("inventoryChat"))
        .addClientMixins("minecraft.AccessorChatLines", "minecraft.MixinInventoryChat")),
    INVENTORY_BOUNDS(new MixinBuilder("Read inventory bounds for HUD elements").setPhase(Phase.EARLY)
        .setApplyIf(
            () -> PatchSwitches.enabled("inventoryChat") || PatchSwitches.enabled("inventoryVitals")
                || PatchSwitches.enabled("inventoryPotionSidebar"))
        .addClientMixins("minecraft.AccessorInventoryBounds")),
    INVENTORY_POTIONS(new MixinBuilder("Prefer the inventory's detailed potion effects").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.ADVENTURE_BACKPACK)
        .addRequiredMod(TargetMod.DASHBOARD)
        .setApplyIf(() -> PatchSwitches.enabled("inventoryPotionIcons"))
        .addClientMixins("adventurebackpack.MixinInventoryPotions")),
    INVENTORY_POTION_SIDEBAR(new MixinBuilder("Keep sidebar buttons off inventory effects").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.SERVER_UTILITIES)
        .setApplyIf(() -> PatchSwitches.enabled("inventoryPotionSidebar"))
        .addClientMixins("serverutilities.AccessorSidebarButton", "serverutilities.MixinPotionSidebar")),
    NEI_COLOR_PICKER(new MixinBuilder("Add AngelLib color pickers to NEI options").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.NEI)
        .setApplyIf(() -> PatchSwitches.enabled("neiColorPicker"))
        .addClientMixins("nei.MixinColorFields")),
    NEI_OPTION_ROWS(new MixinBuilder("Fit NEI settings into narrow windows").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.NEI)
        .setApplyIf(() -> PatchSwitches.enabled("neiOptionRows"))
        .addClientMixins("nei.MixinOptionRows", "nei.MixinOptionLabels", "nei.MixinOptionFieldLabel")),
    NEI_OPTIONS_BACKGROUND(new MixinBuilder("Use Clear My Background in NEI options").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.NEI)
        .addRequiredMod(TargetMod.CLEAR_MY_BACKGROUND)
        .setApplyIf(() -> PatchSwitches.enabled("neiOptionsBackground"))
        .addClientMixins("nei.MixinOptionBackdrop", "nei.MixinOptionClip")),
    NEI_PRESET_CONTROLS(new MixinBuilder("Fit the NEI preset editor controls").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.NEI)
        .setApplyIf(() -> PatchSwitches.enabled("neiPresetControls"))
        .addClientMixins("nei.MixinPresetControls")),
    NEI_DISABLED_COLORS(new MixinBuilder("Improve disabled NEI button contrast").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.NEI)
        .addClientMixins("nei.MixinDisabledColors")),
    NEI_CONTROL_LABELS(new MixinBuilder("Center NEI quantity and pull labels").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.NEI)
        .setApplyIf(() -> PatchSwitches.enabled("neiItemPanel") || PatchSwitches.enabled("neiBookmarkPanel"))
        .addClientMixins("nei.MixinControlLabels")),
    NEI_BOOKMARK_PANEL(new MixinBuilder("Fit NEI bookmark controls").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.NEI)
        .setApplyIf(() -> PatchSwitches.enabled("neiBookmarkPanel"))
        .addClientMixins("nei.MixinBookmarkPanel")),
    NEI_RECIPE_COUNTER(new MixinBuilder("Fit NEI recipe page numbers").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.NEI)
        .setApplyIf(() -> PatchSwitches.enabled("neiRecipeCounter"))
        .addClientMixins("nei.MixinRecipeSearchBar")),
    NEI_SUBSET_MENU(new MixinBuilder("Keep NEI subset menus on screen").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.NEI)
        .setApplyIf(() -> PatchSwitches.enabled("neiSubsetMenu"))
        .addClientMixins("nei.MixinSubsetMenu", "nei.MixinSubsetText")),
    NEI_SEARCH_HINT(new MixinBuilder("Brighten NEI search hints").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.NEI)
        .setApplyIf(() -> PatchSwitches.enabled("neiSearchHint"))
        .addClientMixins("nei.MixinSearchHint")),
    NEI_ITEM_PANEL(new MixinBuilder("Fit page counts and quantities in narrow NEI panels").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.NEI)
        .setApplyIf(() -> PatchSwitches.enabled("neiItemPanel"))
        .addClientMixins("nei.MixinItemPanel", "nei.MixinQuantityLayout", "nei.MixinQuantityHint")),
    NEI_INVENTORY_HUD(new MixinBuilder("Fit the status bars above NEI search").setPhase(Phase.EARLY)
        .setApplyIf(() -> PatchSwitches.enabled("neiInventoryHud") || PatchSwitches.enabled("inventoryVitals"))
        .addClientMixins("minecraft.MixinInventoryBars")),
    NEI_INVENTORY_WIDGETS(new MixinBuilder("Hide Dashboard widgets behind the NEI item panel").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.NEI)
        .addRequiredMod(TargetMod.DASHBOARD)
        .setApplyIf(() -> PatchSwitches.enabled("neiInventoryWidgets"))
        .addClientMixins("nei.MixinInventoryWidgets")),
    DASHBOARD_HOTBAR_RGB(new MixinBuilder("Allow RGB hotbar keys in Dashboard").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.DASHBOARD)
        .setApplyIf(() -> PatchSwitches.enabled("dashboardHotbarRGB"))
        .addClientMixins(
            "dashboard.MixinHotbarConfig",
            "dashboard.AccessorHotbarConfig",
            "dashboard.MixinHotbarNumbers",
            "dashboard.MixinHotbarSection")),
    INVENTORY_LEVEL(new MixinBuilder("Move Dashboard level numbers with inventory XP").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.DASHBOARD)
        .setApplyIf(() -> PatchSwitches.enabled("inventoryVitals"))
        .addClientMixins("dashboard.MixinInventoryLevel")),
    NEI_MAGIC_NUMBERS(new MixinBuilder("Keep debug numbers off NEI items").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.NEI)
        .addRequiredMod(TargetMod.URALTE_ZAUBER)
        .setApplyIf(() -> PatchSwitches.enabled("neiInventoryWidgets"))
        .addClientMixins("nei.MixinMagicNumbers")),
    NEI_KEY_MODIFIERS(new MixinBuilder("Show NEI modifiers on shortcut buttons").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.CONTROLLING)
        .addRequiredMod(TargetMod.NEI)
        .setApplyIf(() -> PatchSwitches.enabled("neiKeyModifiers"))
        .addClientMixins("controlling.MixinNeiKeyButton", "controlling.MixinNeiKeySearch")),
    CONTROL_CONFLICTS(new MixinBuilder("Check shortcut context in Controlling").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.CONTROLLING)
        .setApplyIf(() -> PatchSwitches.enabled("controlConflicts"))
        .addClientMixins("controlling.MixinKeyConflicts", "controlling.MixinConflictFilter")),
    CREATIVE_SEARCH_KEY(new MixinBuilder("Keep NEI shortcuts usable in Creative").setPhase(Phase.EARLY)
        .setApplyIf(() -> PatchSwitches.enabled("creativeSearchKey"))
        .addClientMixins("minecraft.MixinCreativeSearchKey")),
    NEI_ITEM_ZOOM_HINT(new MixinBuilder("Highlight the Item Zoom shortcut until the first toggle").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.NEI)
        .setApplyIf(() -> PatchSwitches.enabled("neiItemZoomHint"))
        .addClientMixins("nei.MixinItemZoom")),
    NEI_TOOLTIP_KEY(new MixinBuilder("Keep Item Zoom from paging NEI tooltips").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.NEI)
        .setApplyIf(() -> PatchSwitches.enabled("neiItemZoomKey"))
        .addClientMixins("nei.MixinTooltipPageKey")),
    CHROMATIC_TOOLTIP_KEY(new MixinBuilder("Keep Item Zoom from paging Chromatic Tooltips").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.NEI)
        .addRequiredMod(TargetMod.CHROMATIC_TOOLTIPS)
        .setApplyIf(() -> PatchSwitches.enabled("neiItemZoomKey"))
        .addClientMixins("chromatictooltips.MixinTooltipPageKey")),
    NEI_POTION_IDS(new MixinBuilder("Keep full potion IDs in NEI's potion editor").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.NEI)
        .setApplyIf(() -> PatchSwitches.enabled("neiPotionIds"))
        .addCommonMixins("nei.MixinPotionCreator")
        .addClientMixins("nei.MixinPotionList")),
    TOASTER_BREAD(new MixinBuilder("Toast the pack's breads in the toaster").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.COOKING_FOR_BLOCKHEADS)
        .addRequiredMod(TargetMod.HARVESTCRAFT)
        .setApplyIf(() -> PatchSwitches.enabled("toasterBread"))
        .addCommonMixins("cookingforblockheads.MixinToasterRecipes")),
    KITCHEN_SNEAK_TAKE(new MixinBuilder("Take cookware off the oven and bread out of the toaster with an empty hand")
        .setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.COOKING_FOR_BLOCKHEADS)
        .setApplyIf(() -> PatchSwitches.enabled("kitchenSneakTake"))
        .addCommonMixins(
            "cookingforblockheads.AccessorToaster",
            "cookingforblockheads.MixinOvenTakeTool",
            "cookingforblockheads.MixinToasterTakeBread")),
    TOASTER_LEVER(new MixinBuilder("Move the toaster's lever smoothly, with sounds, and share whether it runs")
        .setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.COOKING_FOR_BLOCKHEADS)
        .setApplyIf(() -> PatchSwitches.enabled("toasterLever"))
        .addCommonMixins("cookingforblockheads.MixinToasterLever")
        .addClientMixins("cookingforblockheads.AccessorModelToaster", "cookingforblockheads.MixinToasterLeverRender")),
    TOASTER_NO_EATING(new MixinBuilder("End a click that puts bread into the toaster, so it is not eaten")
        .setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.COOKING_FOR_BLOCKHEADS)
        .setApplyIf(() -> PatchSwitches.enabled("toasterNoEating"))
        .addCommonMixins("cookingforblockheads.AccessorCookingRegistry", "cookingforblockheads.MixinToasterNoEating")),
    TOASTER_SALTED_BREAD(
        new MixinBuilder("Draw salted bread in the toaster without its salt particles").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.COOKING_FOR_BLOCKHEADS)
            .addRequiredMod(TargetMod.SALTYMOD)
            .setApplyIf(() -> PatchSwitches.enabled("toasterSaltedBread"))
            .addClientMixins("cookingforblockheads.MixinToasterBreadLook", "saltymod.MixinSaltBreadToasterIcon")),
    RECIPE_LIST_SCROLL(
        new MixinBuilder("Scroll the recipe book's list only with the mouse over it").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.COOKING_FOR_BLOCKHEADS)
            .setApplyIf(() -> PatchSwitches.enabled("recipeListScroll"))
            .addClientMixins("cookingforblockheads.MixinRecipeListScroll")),

    SPECTATOR_COMPLETION(new MixinBuilder("Suggest Et Futurum spectator mode").setPhase(Phase.EARLY)
        .setApplyIf(() -> PatchSwitches.enabled("spectatorCompletion"))
        .addCommonMixins("minecraft.MixinSpectatorCompletion")),
    BARAKO_ATTACK_SOUND(new MixinBuilder("Restore Barako's second attack sound").setPhase(Phase.EARLY)
        .setApplyIf(() -> PatchSwitches.enabled("barakoAttackSound"))
        .addClientMixins("minecraft.MixinBarakoAttackSound")),
    RESUME_PAUSED_SOUNDS(
        new MixinBuilder("Resume only paused sounds, without replaying menu clicks").setPhase(Phase.EARLY)
            .setApplyIf(() -> PatchSwitches.enabled("resumePausedSounds"))
            .addClientMixins("minecraft.MixinSoundManagerPause")),
    CREATIVE_SWORD(new MixinBuilder("Give creative sword kills player credit").setPhase(Phase.EARLY)
        .setApplyIf(() -> PatchSwitches.enabled("creativeSword"))
        .addCommonMixins("minecraft.AccessorCreativeSwordKill")),
    CREATIVE_CLEAR_INVENTORY(
        new MixinBuilder("Label the creative Destroy Item slot Clear Inventory with shift held").setPhase(Phase.EARLY)
            .setApplyIf(() -> PatchSwitches.enabled("creativeClearInventory"))
            .addClientMixins("minecraft.MixinCreativeClearInventory")),
    GROWTHCRAFT_NATURA_FENCES(new MixinBuilder("Preserve Natura fence species under rope").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.GROWTHCRAFT)
        .setApplyIf(() -> PatchSwitches.enabled("growthcraftNaturaFences"))
        .addCommonMixins("growthcraft.MixinFenceRope")),
    NATURA_WOOD_NAMES(new MixinBuilder("Name Natura sticks and bookshelves by wood").setPhase(Phase.EARLY)
        .setApplyIf(() -> PatchSwitches.enabled("naturaWoodNames"))
        .addCommonMixins("minecraft.MixinNaturaWoodNames")),
    BOP_MAHOGANY_SLAB(new MixinBuilder("List Biomes O' Plenty mahogany slabs").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.BIOMES_O_PLENTY)
        .setApplyIf(() -> PatchSwitches.enabled("bopMahoganySlab"))
        .addClientMixins("biomesoplenty.MixinMahoganySlab")),
    GROWTHCRAFT_OPTIONAL_FORESTRY(
        new MixinBuilder("Make Growthcraft Forestry integration optional").setPhase(Phase.EARLY)
            .setApplyIf(() -> PatchSwitches.enabled("growthcraftWithoutForestry"))
            .addCommonMixins("fml.MixinFMLModContainer")),
    KEEP_FORGE_SPLASH(
        new MixinBuilder("Keep Forge from turning its splash screen off after a loading crash").setPhase(Phase.EARLY)
            .setApplyIf(() -> PatchSwitches.enabled("keepForgeSplash"))
            .addClientMixins("fml.MixinSplashProgressKeepEnabled")),
    MOB_REWIND_SEA_NAGA(new MixinBuilder("Name Mob Rewind MM's naga Sea Naga").setPhase(Phase.EARLY)
        .setApplyIf(() -> PatchSwitches.enabled("mobRewindSeaNaga"))
        .addClientMixins("minecraft.MixinSeaNagaNames")),
    BUTTON_TEXTURES(new MixinBuilder("Style buttons on the shared widget sheet").setPhase(Phase.EARLY)
        .addClientMixins("minecraft.MixinButtonTextures", "minecraft.MixinWaystoneEntryTexture")),
    PROJECT_ZULU_RIPPER_FIN(new MixinBuilder("Spawn RipperFins near the water surface").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.PROJECT_ZULU)
        .setApplyIf(() -> PatchSwitches.enabled("projectZuluRipperFinDepth"))
        .addCommonMixins("projectzulu.MixinRipperFinSpawn")),
    BAT_SPAWN_HEIGHT(new MixinBuilder("Spawn bats below the local surface").setPhase(Phase.EARLY)
        .setApplyIf(() -> PatchSwitches.enabled("batSpawnHeight"))
        .addCommonMixins("minecraft.MixinBatSpawn")),
    SQUID_SPAWN_DEPTH(new MixinBuilder("Spawn squid near the water surface").setPhase(Phase.EARLY)
        .setApplyIf(() -> PatchSwitches.enabled("squidSpawnDepth"))
        .addCommonMixins("minecraft.MixinSquidSpawn")),
    TWILIGHT_FOREST_FIREFLY_SPAWN(
        new MixinBuilder("Spawn mobile fireflies below the Overworld surface").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.TWILIGHT_FOREST)
            .setApplyIf(() -> PatchSwitches.enabled("twilightForestFireflySpawnHeight"))
            .addCommonMixins("twilightforest.MixinMobileFireflySpawn")),
    WILD_MOBS_JELLYFISH_DEPTH(new MixinBuilder("Spawn jellyfish in deep water").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.WILD_MOBS)
        .setApplyIf(() -> PatchSwitches.enabled("wildMobsJellyfishDepth"))
        .addCommonMixins("wildmobs.MixinJellyfishSpawn")),
    SWAMP_SLIME_SURFACE(new MixinBuilder("Spawn swamp slimes at the surface").setPhase(Phase.EARLY)
        .setApplyIf(() -> PatchSwitches.enabled("swampSlimeSurface"))
        .addCommonMixins("minecraft.MixinSwampSlimeSpawn")),
    BOP_SWAMP_SLIMES(new MixinBuilder("Use one swamp slime check in Biomes O' Plenty").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.BIOMES_O_PLENTY)
        .setApplyIf(() -> PatchSwitches.enabled("swampSlimeSurface"))
        .addCommonMixins("biomesoplenty.MixinSlimeSpawnEvent")),
    DISABLE_SLIME_CHUNKS(new MixinBuilder("Disable underground slime chunk spawns").setPhase(Phase.EARLY)
        .setApplyIf(() -> PatchSwitches.enabled("disableSlimeChunks"))
        .addCommonMixins("minecraft.MixinDisableSlimeChunks")),
    PROJECT_ZULU_CREEPER_BLOSSOM_TINT(
        new MixinBuilder("Tint Creeper Blossom stems and leaves like local grass").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.PROJECT_ZULU)
            .setApplyIf(() -> PatchSwitches.enabled("projectZuluCreeperBlossomTint"))
            .addClientMixins("projectzulu.MixinCreeperBlossomTint")),
    PROJECT_ZULU_HAMMER_PALM_SLABS(
        new MixinBuilder("Skip disabled palm slabs when breaking blocks with a hammer").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.PROJECT_ZULU)
            .setApplyIf(() -> PatchSwitches.enabled("projectZuluHammerPalmSlabs"))
            .addCommonMixins("projectzulu.MixinHammerPalmSlabs")),
    PROJECT_ZULU_UNIQUE_POTIONS(new MixinBuilder("Keep only Project Zulu's unique potions").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.PROJECT_ZULU)
        .setApplyIf(() -> PatchSwitches.enabled("projectZuluUniquePotions"))
        .addCommonMixins(
            "projectzulu.MixinPotionInputs",
            "projectzulu.MixinPotionRecipes",
            "projectzulu.AccessorSubItemPotion",
            "projectzulu.MixinPotionDuration")
        .addClientMixins("projectzulu.MixinPotionList")),
    PROJECT_ZULU_GAMERULES(
        new MixinBuilder("Keep Project Zulu from resetting keepInventory and its drop gamerules on world load")
            .setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.PROJECT_ZULU)
            .setApplyIf(() -> PatchSwitches.enabled("projectZuluGamerules"))
            .addCommonMixins("projectzulu.MixinDeathGamerulesKeep")),
    PROJECT_ZULU_PLAYSOUND(new MixinBuilder("Rename Project Zulu's /playsound to /zuluplaysound").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.PROJECT_ZULU)
        .setApplyIf(() -> PatchSwitches.enabled("projectZuluPlaySound"))
        .addCommonMixins("projectzulu.MixinZuluPlaySoundName")),
    PROJECT_ZULU_BOSS_BAR_CONFIG(
        new MixinBuilder("Read Project Zulu's boss health bar setting once").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.PROJECT_ZULU)
            .setApplyIf(() -> PatchSwitches.enabled("projectZuluBossBarConfig"))
            .addClientMixins("projectzulu.MixinBossHealthConfigOnce")),
    PROJECT_ZULU_BEETLE_GAIT(new MixinBuilder("Walk Project Zulu's beetles in a tripod gait").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.PROJECT_ZULU)
        .setApplyIf(() -> PatchSwitches.enabled("projectZuluBeetleGait"))
        .addClientMixins("projectzulu.MixinBeetleLegGait")),
    SPECIAL_MOBS_VANILLA_BIOMES(
        new MixinBuilder("Leave vanilla mobs to themselves in the specialMobsVanillaBiomes").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.SPECIAL_MOBS)
            .setApplyIf(() -> PatchSwitches.enabled("specialMobsVanillaBiomes"))
            .addCommonMixins("specialmobs.MixinReplacementKeepBiomes")),
    PROJECT_ZULU_LIZARD_SOUNDS(new MixinBuilder("Give Project Zulu's lizard a lizard's sounds").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.PROJECT_ZULU)
        .setApplyIf(() -> PatchSwitches.enabled("projectZuluLizardSounds"))
        .addCommonMixins("projectzulu.MixinLizardSounds")),
    PROJECT_ZULU_HAUNTED_ARMOR_SETS(
        new MixinBuilder("Dress Project Zulu's haunted armor in the hauntedArmorSets").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.PROJECT_ZULU)
            .setApplyIf(() -> PatchSwitches.enabled("projectZuluHauntedArmorSets"))
            .addCommonMixins("projectzulu.MixinHauntedArmorSets")),
    PROJECT_ZULU_PHARAOH_WIZARD(
        new MixinBuilder("Make Project Zulu's mummy pharaoh an Uralte Zauber wizard").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.PROJECT_ZULU)
            .setApplyIf(() -> PatchSwitches.enabled("projectZuluPharaohWizard"))
            .addCommonMixins("projectzulu.MixinMummyPharaohWizard")),
    NATURA_NO_CLOUDS(new MixinBuilder("Generate no Natura clouds").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.NATURA)
        .setApplyIf(() -> PatchSwitches.enabled("noNaturaClouds"))
        .addCommonMixins("natura.MixinNaturaNoClouds")),
    WILD_CROPS_STAY(new MixinBuilder("Keep HarvestCraft's crops where they grow wild").setPhase(Phase.EARLY)
        .setApplyIf(() -> PatchSwitches.enabled("wildCropsStay"))
        .addCommonMixins("minecraft.MixinBlockBushWildCrops")),
    PMP_LIST_WHEEL(new MixinBuilder("Scroll Plant Mega Pack lists with the mouse wheel").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.PLANTMEGAPACK)
        .setApplyIf(() -> PatchSwitches.enabled("scrollPlantMegaPack"))
        .addClientMixins(
            "plantmegapack.AccessorPmpListState",
            "plantmegapack.MixinPmpListScreen",
            "plantmegapack.MixinPmpListWheel")),
    PMP_LIST_BACKGROUND(new MixinBuilder("Use Clear My Background in Plant Mega Pack lists").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.PLANTMEGAPACK)
        .addRequiredMod(TargetMod.CLEAR_MY_BACKGROUND)
        .setApplyIf(() -> PatchSwitches.enabled("pmpListBackground"))
        .addClientMixins(
            "plantmegapack.MixinPmpListBackground",
            "plantmegapack.MixinPmpPlantDetails",
            "plantmegapack.MixinPmpDecoratorDetails")),
    PMP_OPTION_NAMES(new MixinBuilder("Read Plant Mega Pack's saved salve and Sky settings").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.PLANTMEGAPACK)
        .setApplyIf(() -> PatchSwitches.enabled("pmpOptionNames"))
        .addCommonMixins("plantmegapack.MixinPmpOptionNames")),
    CARBON_NEI(new MixinBuilder("Fit NEI bookmark and preset controls on small screens").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.NEI)
        .addRequiredMod(TargetMod.CARBON_CONFIG)
        .setApplyIf(() -> PatchSwitches.enabled("carbonConfig") && PatchSwitches.enabled("carbonNEI"))
        .addClientMixins("carbon.MixinNeiColumns", "nei.MixinPresetTitle")),
    CARBON_LLIBRARY(new MixinBuilder("Edit LLibrary preferences in Carbon").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.LLIBRARY)
        .addRequiredMod(TargetMod.CARBON_CONFIG)
        .setApplyIf(() -> PatchSwitches.enabled("carbonConfig") && PatchSwitches.enabled("carbonLLibrary"))
        .addClientMixins("llibrary.MixinLLibrarySettings")),
    CARBON_PLANT_MEGA_PACK(new MixinBuilder("Edit Plant Mega Pack options in Carbon").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.PLANTMEGAPACK)
        .addRequiredMod(TargetMod.CARBON_CONFIG)
        .setApplyIf(() -> PatchSwitches.enabled("carbonConfig") && PatchSwitches.enabled("carbonPlantMegaPack"))
        .addClientMixins("plantmegapack.MixinPmpSettings")),
    PMP_HARVESTCRAFT_BERRIES(
        new MixinBuilder("Give HarvestCraft's berries from Plant Mega Pack's bushes").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.PLANTMEGAPACK)
            .setApplyIf(() -> PatchSwitches.enabled("pmpHarvestCraftBerries"))
            .addCommonMixins("plantmegapack.MixinPmpBerryLinks")),
    SALTYMOD_BEE_NESTS(new MixinBuilder("Seed SaltyMod's bee nests per chunk").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.SALTYMOD)
        .setApplyIf(() -> PatchSwitches.enabled("saltyModBeeNests"))
        .addCommonMixins("saltymod.MixinSaltyBeeNestSeed")),
    SALTYMOD_ET_FUTURUM_SOUNDS(
        new MixinBuilder("Play SaltyMod's flattening and stripping sounds from Et Futurum").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.SALTYMOD_2_1_3)
            .addRequiredMod(TargetMod.ET_FUTURUM)
            .setApplyIf(() -> PatchSwitches.enabled("saltyModEtFuturumSounds"))
            .addCommonMixins("saltymod.MixinSaltyEtFuturumSounds")),
    TWILIGHT_FOREST_FIREFLY_COLORS(
        new MixinBuilder("Give Twilight Forest fireflies and jars green light in Supernova").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.TWILIGHT_FOREST)
            .addRequiredMod(TargetMod.SUPERNOVA)
            .setApplyIf(() -> PatchSwitches.enabled("twilightForestFireflyColors"))
            .addCommonMixins("supernova.MixinTwilightFireflyColors")),
    TWILIGHT_FOREST_FIREFLY_GLOW(
        new MixinBuilder("Draw Twilight Forest's firefly glows after water, without cutting holes in it")
            .setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.TWILIGHT_FOREST)
            .setApplyIf(() -> PatchSwitches.enabled("twilightForestFireflyGlow"))
            .addClientMixins(
                "twilightforest.MixinFireflyRenderPasses",
                "twilightforest.MixinFireflyRendererGlow",
                "twilightforest.MixinTinyFireflyPass",
                "twilightforest.MixinTinyFireflyDepth")),
    NATURA_BERRIES_STAND_DOWN(
        new MixinBuilder("Keep Natura's wild berries out of Biomic's overworld").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.NATURA)
            .setApplyIf(() -> PatchSwitches.enabled("naturaBerriesStandDown"))
            .addCommonMixins("natura.MixinNaturaBerryOwnership")),
    ANGELICA_DS_WEATHER(
        new MixinBuilder("Run Dynamic Surroundings' rain sounds, splashes and auroras beside Angelica's weather")
            .setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.ANGELICA)
            .addRequiredMod(TargetMod.DYNAMIC_SURROUNDINGS)
            .setApplyIf(() -> PatchSwitches.enabled("angelicaDsWeather"))
            .addClientMixins("angelica.MixinWeatherRenderer")),
    ANGELICA_SHADER_LOGO(new MixinBuilder("Show Angelica's logo on the shader pack screen").setPhase(Phase.EARLY)
        .addRequiredMod(TargetMod.ANGELICA)
        .setApplyIf(() -> PatchSwitches.enabled("angelicaShaderLogo"))
        .addClientMixins("angelica.MixinShaderPackLogo")),
    ANGELICA_DIMENSION_SHADER_OPTIONS(
        new MixinBuilder("Compile shader packs with a dimension's own option values there").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.ANGELICA)
            .setApplyIf(() -> PatchSwitches.enabled("angelicaDimensionShaderOptions"))
            .addClientMixins("angelica.MixinShaderPackDimensionOptions")),
    ARCTIC_WOLVES(new MixinBuilder("Give wolves born in snowy biomes Wild Mobs' arctic coat").setPhase(Phase.EARLY)
        .setApplyIf(() -> PatchSwitches.enabled("arcticWolves"))
        .addCommonMixins("minecraft.MixinWolfArcticCoat")
        .addClientMixins("minecraft.MixinRenderWolfArcticCoat")),
    COLORED_DYNAMIC_LIGHTS(
        new MixinBuilder("Color Angelica's dynamic lights as their items' light").setPhase(Phase.EARLY)
            .addRequiredMod(TargetMod.ANGELICA)
            .setApplyIf(() -> PatchSwitches.enabled("coloredDynamicLights"))
            .addClientMixins("minecraft.MixinEntityLightColor")),
    SUPERNOVA_COLOR_STRENGTH(
        new MixinBuilder("Keep as much of Supernova's light colors as coloredLightStrength says").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.SUPERNOVA)
            .setApplyIf(() -> PatchSwitches.enabled("supernovaColorStrength"))
            .addClientMixins("supernova.MixinSupernovaColorStrength")),
    ANGELICA_COLORED_LIGHT_DEBUG(
        new MixinBuilder("Trace colored light from the light engine to the vertex colors (/lightdebugblock)")
            .setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.ANGELICA)
            .setApplyIf(() -> PatchSwitches.enabled("coloredLightDebug"))
            .addClientMixins("angelica.MixinChunkBuildTintDebug")),
    ANGELICA_LIGHT_DEBUG_EMISSION(
        new MixinBuilder("Give a held or dropped item the dynamic light /lightdebughand sets").setPhase(Phase.EARLY)
            .addRequiredMod(TargetMod.ANGELICA)
            .setApplyIf(() -> PatchSwitches.enabled("coloredLightDebug"))
            .addClientMixins("angelica.MixinDynamicLightsEmission")),
    ANGELICA_SHADER_BLOCK_ALIASES(
        new MixinBuilder("Give aliased modded blocks the shader IDs of vanilla ones").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.ANGELICA)
            .setApplyIf(() -> PatchSwitches.enabled("angelicaShaderBlockAliases"))
            .addClientMixins("angelica.MixinShaderBlockAliases")),
    RUINS_ENDLESSIDS_STATS(new MixinBuilder("Size Ruins' biome statistics for EndlessIDs").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.RUINS)
        .addRequiredMod(TargetMod.ENDLESSIDS)
        .setApplyIf(() -> PatchSwitches.enabled("ruinsEndlessIdsStats"))
        .addCommonMixins("ruins.MixinRuinStats")),
    RUINS_WORLD_HANDLES(new MixinBuilder("Give each world its own Ruins records").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.RUINS)
        .setApplyIf(() -> PatchSwitches.enabled("ruinsWorldHandles"))
        .addCommonMixins("ruins.MixinRuinsWorldHandles")),
    DISTANT_HORIZONS_BLOCK_STATES(
        new MixinBuilder("Reuse Distant Horizons block states during chunk scans").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.DISTANT_HORIZONS)
            .setApplyIf(() -> PatchSwitches.enabled("distantHorizonsBlockStates"))
            .addCommonMixins("distanthorizons.MixinBlockStateWrapper")),
    DISTANT_HORIZONS_CHUNK_HASH(
        new MixinBuilder("Hash Distant Horizons chunk coordinates without allocations").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.DISTANT_HORIZONS)
            .setApplyIf(() -> PatchSwitches.enabled("distantHorizonsChunkHash"))
            .addCommonMixins("distanthorizons.MixinDhChunkPos")),
    DISTANT_HORIZONS_CHUNK_TASKS(
        new MixinBuilder("Generate Distant Horizons' chunks one server task each").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.DISTANT_HORIZONS)
            .setApplyIf(() -> PatchSwitches.enabled("distantHorizonsChunkTasks"))
            .addCommonMixins("distanthorizons.MixinDhInternalServerGenerator")),
    DISTANT_HORIZONS_QUICK_SHUTDOWN(
        new MixinBuilder("Cancel Distant Horizons' server tasks before its thread pools shut down").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.DISTANT_HORIZONS)
            .setApplyIf(() -> PatchSwitches.enabled("distantHorizonsQuickShutdown"))
            .addCommonMixins("distanthorizons.MixinThreadPoolUtil")),
    RECURRENT_COMPLEX_BEDROCK(
        new MixinBuilder("Place Recurrent Complex structures above Biomic's bedrock").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.RECURRENT_COMPLEX)
            .addRequiredMod(TargetMod.BIOMIC)
            .setApplyIf(() -> PatchSwitches.enabled("reccomplexBedrock"))
            .addCommonMixins("reccomplex.MixinGenericYSelector")),
    RECURRENT_COMPLEX_NATURAL_FILL(
        new MixinBuilder("Dedupe the columns of Recurrent Complex's natural fill").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.RECURRENT_COMPLEX)
            .setApplyIf(() -> PatchSwitches.enabled("reccomplexNaturalFill"))
            .addCommonMixins("reccomplex.MixinTransformerNatural")),
    RECURRENT_COMPLEX_VILLAGES(
        new MixinBuilder("Keep Recurrent Complex's natural structures out of villages").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.RECURRENT_COMPLEX)
            .setApplyIf(() -> PatchSwitches.enabled("reccomplexVillages"))
            .addCommonMixins("reccomplex.MixinStructureGeneratorVillages")),
    BETTER_SLEEPING_FIXES(new MixinBuilder("Fix Better Sleeping's sleep percentage, sleep message, bed and sleep bar")
        .setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.BETTER_SLEEPING)
        .setApplyIf(() -> PatchSwitches.enabled("betterSleepingFixes"))
        .addCommonMixins("bettersleeping.MixinBetterSleepingEvents", "bettersleeping.MixinAlternateSleep")
        .addClientMixins("bettersleeping.MixinSleepOverlay")),
    BETTER_SLEEPING_DASHBOARD(
        new MixinBuilder("Make Better Sleeping's sleep bar and Ring Watch time movable in Dashboard's HUD editor")
            .setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.BETTER_SLEEPING)
            .addRequiredMod(TargetMod.DASHBOARD)
            .setApplyIf(() -> PatchSwitches.enabled("betterSleepingDashboard"))
            .addClientMixins("bettersleeping.MixinSleepOverlayDashboard")),
    WAILA_CHROMATIC_GL_STATE(
        new MixinBuilder("Restore the GL state around WAILA's box when Chromatic Tooltips Compat draws it")
            .setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.WAILA)
            .addRequiredMod(TargetMod.CHROMATIC_TOOLTIPS_COMPAT)
            .setApplyIf(() -> PatchSwitches.enabled("wailaChromaticGlState"))
            .addClientMixins("waila.MixinOverlayRendererGlState")),
    WAILA_HIDE_LIVING(
        new MixinBuilder("Leave living entities to Vintage Damage Indicators in WAILA").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.WAILA)
            .addRequiredMod(TargetMod.VINTAGE_DAMAGE_INDICATORS)
            .setApplyIf(() -> PatchSwitches.enabled("wailaHideLiving"))
            .addClientMixins("waila.MixinRayTracingHideLiving")),
    WAILA_MOD_NAME_SNEAKING(new MixinBuilder("Show the mod name in WAILA only while sneaking").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.WAILA)
        .setApplyIf(() -> PatchSwitches.enabled("wailaModNameSneaking"))
        .addClientMixins("waila.MixinHUDHandlerBlocksModName", "waila.MixinHUDHandlerEntitiesModName")),
    WAWLA_LIGHT_LEVEL_SNEAKING(
        new MixinBuilder("Show Wawla's light level in WAILA only while sneaking").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.WAILA)
            .addRequiredMod(TargetMod.WAWLA)
            .setApplyIf(() -> PatchSwitches.enabled("wawlaLightLevelSneaking"))
            .addClientMixins("wawla.MixinAddonGenericTilesLightLevel")),
    HANG_GLIDER_NERF(new MixinBuilder("Make OpenBlocks' hang glider glide worse and wear out").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.OPENBLOCKS)
        .setApplyIf(() -> PatchSwitches.enabled("hangGliderNerf"))
        .addCommonMixins("openblocks.MixinEntityHangGlider", "openblocks.MixinItemHangGlider")),
    OPENBLOCKS_GRAVE_HEIGHT(
        new MixinBuilder("Let OpenBlocks place graves up to a taller world's top").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.OPENBLOCKS)
            .setApplyIf(() -> PatchSwitches.enabled("openBlocksGraveHeight"))
            .addCommonMixins("openblocks.MixinGraveHeight")),
    AETHER_SKYROOT_DOOR_BLOCK_ICON(
        new MixinBuilder("Show the Aether's Skyroot Door with its item icon in WAILA").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.AETHER)
            .setApplyIf(() -> PatchSwitches.enabled("aetherSkyrootDoorIcon") && !AetherBuild.fixesItself())
            .addClientMixins("aether.MixinSkyrootDoorBlockIcon")),
    AETHER_PARACHUTE_RIDER(
        new MixinBuilder("Drop the Aether's parachutes when their rider changes worlds").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.AETHER)
            .setApplyIf(() -> PatchSwitches.enabled("aetherParachuteRider") && !AetherBuild.fixesItself())
            .addCommonMixins("aether.MixinParachuteRider")),
    AETHER_GLOVE_ACCESSORIES(
        new MixinBuilder("Register the Aether's copper and netherite gloves under their own options")
            .setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.AETHER)
            .setApplyIf(() -> PatchSwitches.enabled("aetherGloveAccessories") && !AetherBuild.fixesItself())
            .addCommonMixins("aether.MixinGloveAccessories")),
    AETHER_WING_FLAP(new MixinBuilder("Flap each player's Aether wings with their own beat").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.AETHER)
        .setApplyIf(() -> PatchSwitches.enabled("aetherWingFlap") && !AetherBuild.fixesItself())
        .addCommonMixins("aether.MixinWingBeat")
        .addClientMixins("aether.AccessorPlayerAether", "aether.MixinWingFlap")),
    AETHER_JUMPING_FIELD(
        new MixinBuilder("Read whether players are jumping without an exception every tick").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.AETHER)
            .setApplyIf(() -> PatchSwitches.enabled("aetherJumpingField") && !AetherBuild.fixesItself())
            .addCommonMixins("aether.MixinJumpingField")),
    BOP_NO_WORLD_TYPE_SCREEN(new MixinBuilder("Skip Biomes O' Plenty's world type screen").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.BIOMES_O_PLENTY)
        .setApplyIf(() -> PatchSwitches.enabled("bopNoWorldTypeScreen"))
        .addClientMixins("biomesoplenty.MixinWorldTypeScreen")),
    DISTANT_HORIZONS_NO_DEV_BUILD_MESSAGE(
        new MixinBuilder("Skip Distant Horizons' unstable build message").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.DISTANT_HORIZONS)
            .setApplyIf(() -> PatchSwitches.enabled("distantHorizonsNoDevBuildMessage"))
            .addClientMixins("distanthorizons.MixinClientApiDevBuild")),
    ET_FUTURUM_NO_EXPERIMENTAL_MESSAGE(
        new MixinBuilder("Skip Et Futurum's experimental features message").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.ET_FUTURUM)
            .setApplyIf(() -> PatchSwitches.enabled("etFuturumNoExperimentalMessage"))
            .addClientMixins("etfuturum.MixinExperimentalWarning")),
    ET_FUTURUM_STICKY_CONTACT(new MixinBuilder("Bounce on full-height slime").setPhase(Phase.EARLY)
        .setApplyIf(() -> PatchSwitches.enabled("etFuturumStickyBlocks"))
        .addCommonMixins("minecraft.MixinSlimeLanding")),
    ET_FUTURUM_STICKY_SHAPES(new MixinBuilder("Use modern slime and honey collision boxes").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.ET_FUTURUM)
        .setApplyIf(() -> PatchSwitches.enabled("etFuturumStickyBlocks"))
        .addCommonMixins("etfuturum.MixinSlimeSurface", "etfuturum.MixinHoneySurface")),
    ET_FUTURUM_HONEY_DRIPS(new MixinBuilder("Let full Et Futurum bee nests drip honey less often").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.ET_FUTURUM)
        .setApplyIf(() -> PatchSwitches.enabled("etFuturumHoneyDrips"))
        .addClientMixins("etfuturum.MixinBeeHiveHoneyDrips")),
    GAIA_INTEGRATIONS(new MixinBuilder("Skip GaiaTweaks changes to other mods").setPhase(Phase.EARLY)
        .addRequiredMod(TargetMod.GAIA_TWEAKS)
        .setApplyIf(() -> PatchSwitches.enabled("gaiaSkipIntegrations"))
        .addCommonMixins("gaiablossom.MixinGaiaLateMixins")),
    GAIA_WOLF_SKIN(new MixinBuilder("Keep wolf coats when a wolf is named Alfredo").setPhase(Phase.EARLY)
        .addRequiredMod(TargetMod.GAIA_TWEAKS)
        .setApplyIf(() -> PatchSwitches.enabled("gaiaKeepWolfCoats"))
        .addClientMixins("gaiablossom.MixinGaiaWolfSkin")),
    GAIA_ACHIEVEMENT_KEY(new MixinBuilder("Leave GaiaTweaks' achievements key unbound").setPhase(Phase.EARLY)
        .addRequiredMod(TargetMod.GAIA_TWEAKS)
        .setApplyIf(() -> PatchSwitches.enabled("gaiaUnbindAchievements"))
        .addClientMixins("gaiablossom.MixinGaiaAchievementKey")),
    GOLEM_TWEAKS_HEALING(new MixinBuilder("Heal Et Futurum snow golems with snowballs").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.GOLEM_TWEAKS)
        .addRequiredMod(TargetMod.ET_FUTURUM)
        .setApplyIf(() -> PatchSwitches.enabled("golemTweaksHealing"))
        .addCommonMixins("golemtweaks.MixinSnowGolemHealing")),
    GOLEM_TWEAKS_SHEARING(new MixinBuilder("Leave snow golem shearing to Et Futurum").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.GOLEM_TWEAKS)
        .addRequiredMod(TargetMod.ET_FUTURUM)
        .setApplyIf(() -> PatchSwitches.enabled("golemTweaksShearing"))
        .addCommonMixins("golemtweaks.MixinSnowGolemShearing")),
    DIMDOORS_ENTITY_CHUNK_GEN(
        new MixinBuilder("Let mobs going through Dimensional Doors generate the pocket they enter").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.DIMENSIONAL_DOORS)
            .addRequiredMod(TargetMod.HODGEPODGE)
            .setApplyIf(() -> PatchSwitches.enabled("dimDoorsEntityChunkGen"))
            .addCommonMixins("dimdoors.MixinDDTeleporterChunkGen")),
    STRUCTURE_MEMORY_UNBIND_MARK(new MixinBuilder("Unbind Structure Memory's mark key").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.STRUCTURE_MEMORY)
        .setApplyIf(() -> PatchSwitches.enabled("structureMemoryUnbindMark"))
        .addClientMixins("structurememory.MixinStructureMemoryMarkKey")),
    STRUCTURE_MEMORY_PER_SAVE(
        new MixinBuilder("Give each save and server its own Structure Memory").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.STRUCTURE_MEMORY)
            .setApplyIf(() -> PatchSwitches.enabled("structureMemoryPerSave"))
            .addClientMixins("structurememory.MixinMemoryStoreWorldKey")),
    STRUCTURE_MEMORY_TRACKED_BLOCKS(
        new MixinBuilder("Look up the blocks Structure Memory's rules name in a table built once").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.STRUCTURE_MEMORY)
            .setApplyIf(() -> PatchSwitches.enabled("structureMemoryTrackedBlocks"))
            .addClientMixins(
                "structurememory.MixinStructureKindTracked",
                "structurememory.AccessorStructureKind",
                "structurememory.AccessorStructureRule",
                "structurememory.AccessorStructureRequirement")),
    BATTLE_TOWERS_TALL_WORLDS(
        new MixinBuilder("Let Battle Towers spawn in tall worlds, at a chance").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.BATTLE_TOWERS)
            .setApplyIf(() -> PatchSwitches.enabled("battleTowersTallWorlds"))
            .addCommonMixins("battletowers.MixinBattleTowersHandler", "battletowers.MixinBattleTowersGenerator")),
    BATTLE_TOWERS_SITES(
        new MixinBuilder("Keep Battle Towers' tower list per world and off other structures").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.BATTLE_TOWERS)
            .setApplyIf(() -> PatchSwitches.enabled("battleTowersSites"))
            .addCommonMixins("battletowers.MixinBattleTowersSites")),
    BATTLE_TOWERS_BIOMES(
        new MixinBuilder("Check Battle Towers' biome list where the tower would stand").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.BATTLE_TOWERS)
            .setApplyIf(() -> PatchSwitches.enabled("battleTowersBiomes"))
            .addCommonMixins("battletowers.MixinBattleTowersBiome")),
    BATTLE_TOWERS_UNDERGROUND_COLLAPSE(
        new MixinBuilder("Keep underground Battle Towers standing when their golem dies").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.BATTLE_TOWERS)
            .setApplyIf(() -> PatchSwitches.enabled("battleTowersUndergroundCollapse"))
            .addCommonMixins("battletowers.MixinBattleTowersGolem")),
    ET_FUTURUM_CONCRETE_IN_WATER(
        new MixinBuilder("Turn falling concrete powder into concrete from the falling block").setPhase(Phase.EARLY)
            .setApplyIf(() -> PatchSwitches.enabled("etFuturumConcreteTracking"))
            .addCommonMixins("minecraft.MixinFallingConcretePowder")),
    ET_FUTURUM_CONCRETE_TRACKING(
        new MixinBuilder("Switch off Et Futurum's tracking of falling concrete powder").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.ET_FUTURUM)
            .setApplyIf(() -> PatchSwitches.enabled("etFuturumConcreteTracking"))
            .addCommonMixins("etfuturum.MixinConcreteTracking")),
    ARROWS_CATCH_FIRE(new MixinBuilder("Light arrows that fly through fire, and let burning ones set off TNT minecarts")
        .setPhase(Phase.EARLY)
        .setApplyIf(() -> PatchSwitches.enabled("arrowsCatchFire"))
        .addCommonMixins(
            "minecraft.MixinArrowCatchesFire",
            "minecraft.AccessorMinecartTNT",
            "minecraft.MixinMinecartTNTBurningArrow")),
    VILLAGE_NAMES_FLAT_LOOKUP(new MixinBuilder("Give each village one name in tall worlds").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.VILLAGE_NAMES)
        .setApplyIf(() -> PatchSwitches.enabled("villageNamesFlatLookup"))
        .addCommonMixins("villagenames.MixinVillageNameLookup")),
    BIBLIOCRAFT_EASTER_EGG_DROPS(
        new MixinBuilder("Keep BiblioCraft's easter egg from dropping switched-off items").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.BIBLIOCRAFT)
            .setApplyIf(() -> PatchSwitches.enabled("biblioCraftEasterEggDrops"))
            .addCommonMixins("bibliocraft.MixinEasterEggDrops")),
    BIBLIOCRAFT_NO_READING_ENCHANT(
        new MixinBuilder("Make BiblioCraft's Reading enchant unobtainable").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.BIBLIOCRAFT)
            .setApplyIf(() -> PatchSwitches.enabled("biblioCraftNoReadingEnchant"))
            .addCommonMixins("bibliocraft.MixinReadingEnchant")),
    WILD_MOBS_SEA_SCORPION_SPAWN_CAP(
        new MixinBuilder("Count Wild Mobs' sea scorpions against the water creature cap").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.WILD_MOBS)
            .setApplyIf(() -> PatchSwitches.enabled("wildMobsSeaScorpionSpawnCap"))
            .addCommonMixins("wildmobs.MixinSeaScorpionSpawnCap")),
    WILD_MOBS_SKELETON_WOLF_CLIENT_SPAWN(
        new MixinBuilder("Keep clients from spawning Wild Mobs skeleton wolves of their own").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.WILD_MOBS)
            .setApplyIf(() -> PatchSwitches.enabled("wildMobsSkeletonWolfGhosts"))
            .addCommonMixins("wildmobs.MixinSkeletonWolfClientSpawn")),
    WILD_MOBS_CREATURE_BUCKET_AIM(
        new MixinBuilder("Keep Wild Mobs' creature buckets from crashing when used at nothing").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.WILD_MOBS)
            .setApplyIf(() -> PatchSwitches.enabled("wildMobsCreatureBucketAim"))
            .addCommonMixins("wildmobs.MixinCreatureBucketAim")),
    WILD_MOBS_NETHER_JELLYFISH_BUCKET_LIST(
        new MixinBuilder("List only the Nether Medusa Bucket for Wild Mobs' lava jellyfish bucket").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.WILD_MOBS)
            .setApplyIf(() -> PatchSwitches.enabled("wildMobsNetherJellyfishBucketList"))
            .addClientMixins("wildmobs.MixinNetherJellyfishBucketList")),
    MOWZIES_MOBS_FOLIAATH_SOIL(
        new MixinBuilder("Plant Mowzie's Mobs' Foliaath seeds on any grass or dirt").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.MOWZIES_MOBS)
            .setApplyIf(() -> PatchSwitches.enabled("mowziesMobsFoliaathSoil"))
            .addCommonMixins("mowziesmobs.MixinFoliaathSoil")),
    MOWZIES_MOBS_BLOWGUN_AIM(
        // Mods are not on the classpath yet in the early phase; without Mowzie's Mobs the blowgun is never found.
        new MixinBuilder("Hold Mowzie's Mobs' blowgun level from the mouth while it is blown").setPhase(Phase.EARLY)
            .setApplyIf(() -> PatchSwitches.enabled("mowziesMobsBlowgunAim"))
            .addClientMixins("minecraft.MixinBlowgunAim")),
    ADVENTURE_BACKPACK_TOOLS(
        new MixinBuilder("Recognize more tools in Adventure Backpack's tool slots").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.ADVENTURE_BACKPACK)
            .setApplyIf(() -> PatchSwitches.enabled("adventureBackpackTools"))
            .addCommonMixins("adventurebackpack.MixinBackpackTools")),
    ADVENTURE_BACKPACK_CONJURED_ITEMS(
        new MixinBuilder("Keep conjured items in the caster's inventory").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.ADVENTURE_BACKPACK)
            .addRequiredMod(TargetMod.URALTE_ZAUBER)
            .setApplyIf(() -> PatchSwitches.enabled("adventureBackpackConjuredItems"))
            .addCommonMixins("adventurebackpack.MixinBackpackConjuredItems")),
    ADVENTURE_BACKPACK_WORN_TANK_LIGHT(
        new MixinBuilder("Light the fluid in Adventure Backpack's worn tanks where the wearer is").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.ADVENTURE_BACKPACK)
            .setApplyIf(() -> PatchSwitches.enabled("adventureBackpackWornTankLight"))
            .addClientMixins("adventurebackpack.MixinWornTankLight")),
    NETHERLICIOUS_LANTERN_BAUBLES(new MixinBuilder("Wear Netherlicious' lanterns in a belt slot").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.NETHERLICIOUS)
        .addRequiredMod(TargetMod.BAUBLES_EXPANDED)
        .setApplyIf(() -> PatchSwitches.enabled("netherliciousLanternBaubles"))
        .addCommonMixins("netherlicious.MixinLanternBaubleItems", "netherlicious.MixinEfrineLanternBauble")),
    NETHERLICIOUS_LANTERN_COLORS(
        new MixinBuilder("Light Netherlicious' fire and redstone lanterns in their color").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.SUPERNOVA)
            .addRequiredMod(TargetMod.NETHERLICIOUS)
            .setApplyIf(() -> PatchSwitches.enabled("netherliciousLanternColors"))
            .addCommonMixins("supernova.MixinNetherliciousLanternColors")),
    REALISTIC_TORCHES_LIGHTERS(
        new MixinBuilder("Light Realistic Torches' torches with more lighters, each into its own torch")
            .setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.REALISTIC_TORCHES)
            .setApplyIf(() -> PatchSwitches.enabled("realisticTorchesLighters"))
            .addCommonMixins("realistictorches.MixinTorchLighting")),
    TORCH_CLOCK(new MixinBuilder("Burn Realistic Torches' torches on AAC's clock").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.REALISTIC_TORCHES)
        .setApplyIf(() -> PatchSwitches.enabled("torchClock"))
        .addCommonMixins("realistictorches.MixinTorchClock", "realistictorches.MixinTorchTileIdle")),
    PREFERRED_LOOT(new MixinBuilder("Use the preferred items in chests and trades").setPhase(Phase.EARLY)
        .setApplyIf(PreferredStacks::enabled)
        .addCommonMixins("minecraft.MixinPreferredChestLoot", "minecraft.MixinCanonicalTrades")),
    PREFERRED_MYRMEX(new MixinBuilder("Use the preferred materials in myrmex loot").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.MOB_REWIND_ICE_FIRE)
        .setApplyIf(() -> PatchSwitches.enabled("preferredMaterials"))
        .addCommonMixins("mobrewindiceandfire.MixinMyrmexLoot")),
    SEED_CROPS(new MixinBuilder("Allow the pack to choose the tomato plant").setPhase(Phase.EARLY)
        .setApplyIf(() -> PatchSwitches.enabled("preferredHarvests"))
        .addCommonMixins("minecraft.AccessorCropSeeds")),
    PREFERRED_TOMATO(new MixinBuilder("Grow Plant Mega Pack tomatoes from HarvestCraft seeds").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.HARVESTCRAFT)
        .addRequiredMod(TargetMod.PLANTMEGAPACK)
        .setApplyIf(() -> PatchSwitches.enabled("preferredHarvests"))
        .addCommonMixins(
            "harvestcraft.AccessorPamSeedFood",
            "plantmegapack.MixinPmpTomato",
            "harvestcraft.MixinGooseberryMarket")),
    PREFERRED_RICE(new MixinBuilder("Keep rice and peanut planting sites").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.HARVESTCRAFT)
        .setApplyIf(() -> PatchSwitches.enabled("preferredHarvests"))
        .addCommonMixins("harvestcraft.MixinPamRicePaddy")),
    HANGING_LAVENDER(new MixinBuilder("Use Biomes O' Plenty lavender in hanging baskets").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.PLANTMEGAPACK)
        .addRequiredMod(TargetMod.BIOMES_O_PLENTY)
        .setApplyIf(() -> PatchSwitches.enabled("preferredPlants"))
        .addClientMixins("plantmegapack.MixinPmpHangingLavender")),
    PROJECT_ZULU_MUTTON(new MixinBuilder("Leave sheep drops to Et Futurum").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.PROJECT_ZULU)
        .addRequiredMod(TargetMod.ET_FUTURUM)
        .setApplyIf(() -> PatchSwitches.enabled("projectZuluMutton"))
        .addCommonMixins("projectzulu.MixinSheepMutton")),
    HARVESTCRAFT_MEATS(new MixinBuilder("Use the pack's meats in HarvestCraft").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.HARVESTCRAFT)
        .setApplyIf(() -> PatchSwitches.enabled("pamMeats"))
        .addCommonMixins("harvestcraft.MixinPamOven", "harvestcraft.MixinPamTrap", "harvestcraft.MixinPamFishing")),
    HARVESTCRAFT_CANDLES(new MixinBuilder("Burn HarvestCraft's candles on AAC's torch clock").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.REALISTIC_TORCHES)
        .addRequiredMod(TargetMod.HARVESTCRAFT)
        .setApplyIf(() -> PatchSwitches.enabled("torchClock") && PatchSwitches.enabled("harvestCraftCandles"))
        .addCommonMixins("harvestcraft.MixinCandleClock")),
    NETHERLICIOUS_TORCH_CLOCK(new MixinBuilder("Burn Netherlicious' torches on AAC's clock").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.REALISTIC_TORCHES)
        .addRequiredMod(TargetMod.NETHERLICIOUS)
        .setApplyIf(() -> PatchSwitches.enabled("torchClock"))
        .addCommonMixins("netherlicious.MixinTorchClock", "netherlicious.MixinBoneTorchClock")),
    RESOURCE_PACK_HEADER(new MixinBuilder("Clip resource pack headings to the list").setPhase(Phase.EARLY)
        .addRequiredMod(TargetMod.CLEAR_MY_BACKGROUND)
        .setApplyIf(() -> PatchSwitches.enabled("resourcePackHeader"))
        .addClientMixins("minecraft.MixinResourcePackHeader")),
    ANGELICA_DRAG(new MixinBuilder("Track video settings drags until mouse release").setPhase(Phase.EARLY)
        .addRequiredMod(TargetMod.ANGELICA)
        .setApplyIf(
            () -> PatchSwitches.enabled("angelicaSliderDrag") || PatchSwitches.enabled("angelicaSliderPrecision")
                || PatchSwitches.enabled("angelicaScrollbar"))
        .addClientMixins("angelica.MixinAngelicaDrag")),
    ANGELICA_INPUT(new MixinBuilder("Collect Angelica wheel events from normal input ticks").setPhase(Phase.EARLY)
        .addRequiredMod(TargetMod.ANGELICA)
        .setApplyIf(() -> PatchSwitches.enabled("angelicaWheel"))
        .addClientMixins("minecraft.MixinAngelicaWheel", "angelica.MixinScrollableGuiScreen")),
    WORLD_LIST_SCROLLBAR(new MixinBuilder("Leave space after Wawel Auth's world faces").setPhase(Phase.EARLY)
        .addRequiredMod(TargetMod.WAWEL_AUTH)
        .setApplyIf(() -> PatchSwitches.enabled("worldListScrollbar"))
        .addClientMixins("minecraft.MixinWorldListScrollbar")),
    WORLD_LIST_TEXT(new MixinBuilder("Fit world descriptions before Wawel Auth's account faces").setPhase(Phase.EARLY)
        .addRequiredMod(TargetMod.WAWEL_AUTH)
        .setApplyIf(() -> PatchSwitches.enabled("worldListText"))
        .addClientMixins("minecraft.MixinWorldListText")),
    CARBON_LANGUAGE(new MixinBuilder("Refresh config translations with the language table").setPhase(Phase.EARLY)
        .addRequiredMod(TargetMod.CARBON_CONFIG)
        .setApplyIf(() -> PatchSwitches.enabled("carbonConfig") && PatchSwitches.enabled("carbonLabels"))
        .addClientMixins("minecraft.MixinConfigLanguage")),
    CARBON_BETTER_FOLIAGE_KEY(new MixinBuilder("Open Carbon from the BetterFoliage config key").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.CARBON_CONFIG)
        .addRequiredMod(TargetMod.BETTER_FOLIAGE)
        .setApplyIf(() -> PatchSwitches.enabled("carbonConfig") && PatchSwitches.enabled("carbonConfigKeys"))
        .addClientMixins("carbon.MixinBetterFoliageConfigKey")),
    CARBON_WAILA_KEY(new MixinBuilder("Open Carbon from the Waila config key").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.CARBON_CONFIG)
        .addRequiredMod(TargetMod.WAILA)
        .setApplyIf(() -> PatchSwitches.enabled("carbonConfig") && PatchSwitches.enabled("carbonConfigKeys"))
        .addClientMixins("carbon.MixinWailaConfigKey")),
    CARBON_VALIDATION(new MixinBuilder("Keep Forge input controls and limits in Carbon").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.CARBON_CONFIG)
        .setApplyIf(() -> PatchSwitches.enabled("carbonConfig") && PatchSwitches.enabled("carbonValidation"))
        .addClientMixins(
            "carbon.MixinForgeConstraints",
            "carbon.MixinCarbonDoubleSlider",
            "carbon.MixinForgeEmptyString",
            "carbon.MixinForgeArrayControls",
            "carbon.MixinForgeBlankRows",
            "carbon.MixinForgeArrayDelete")),
    CARBON_ARRAY_INDEX(new MixinBuilder("Save the selected Forge list row in Carbon").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.CARBON_CONFIG)
        .setApplyIf(() -> PatchSwitches.enabled("carbonConfig") && PatchSwitches.enabled("carbonArrayIndex"))
        .addClientMixins("carbon.MixinForgeArrayIndex")),
    CARBON_BATTLEGEAR(new MixinBuilder("Apply Battlegear HUD settings in Carbon").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.CARBON_CONFIG)
        .addRequiredMod(TargetMod.BATTLEGEAR)
        .setApplyIf(
            () -> PatchSwitches.enabled("carbonConfig") && PatchSwitches.enabled("carbonReload")
                && PatchSwitches.enabled("carbonBattlegear"))
        .addClientMixins("carbon.MixinBattlegearSettings")),
    CARBON_OLDER_PING(new MixinBuilder("Apply olderpingdisplay settings in Carbon").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.CARBON_CONFIG)
        .addRequiredMod(TargetMod.OLDER_PING)
        .setApplyIf(
            () -> PatchSwitches.enabled("carbonConfig") && PatchSwitches.enabled("carbonReload")
                && PatchSwitches.enabled("carbonOlderPing"))
        .addClientMixins("carbon.MixinOlderPingSettings")),
    CARBON_VRAP(new MixinBuilder("Apply vrap settings in Carbon").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.CARBON_CONFIG)
        .addRequiredMod(TargetMod.VRAP)
        .setApplyIf(
            () -> PatchSwitches.enabled("carbonConfig") && PatchSwitches.enabled("carbonReload")
                && PatchSwitches.enabled("carbonVrap"))
        .addClientMixins("carbon.MixinVrapSettings")),
    CARBON_SAVE(new MixinBuilder("Send Carbon config changes through FML").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.CARBON_CONFIG)
        .setApplyIf(() -> PatchSwitches.enabled("carbonConfig") && PatchSwitches.enabled("carbonReload"))
        .addClientMixins("carbon.MixinForgeSave")),
    CARBON_RESTARTS(new MixinBuilder("Respect category restart flags in Carbon").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.CARBON_CONFIG)
        .setApplyIf(() -> PatchSwitches.enabled("carbonConfig") && PatchSwitches.enabled("carbonRestarts"))
        .addClientMixins("carbon.MixinForgeRestarts")),
    CARBON_BACKUP_RETURN(
        new MixinBuilder("Close the Carbon backup selector when returning to the settings list").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.CARBON_CONFIG)
            .setApplyIf(() -> PatchSwitches.enabled("carbonConfig") && PatchSwitches.enabled("carbonBackupReturn"))
            .addClientMixins("carbon.MixinCarbonBackupReturn")),
    SCROLL_CARBON_CONFIG(new MixinBuilder("Animate wheel scrolling in Carbon Config").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.CARBON_CONFIG)
        .addRequiredMod(TargetMod.SCROLLING_EXTRAS)
        .setApplyIf(() -> PatchSwitches.enabled("scrollCarbon"))
        .addClientMixins("carbon.MixinAbstractScrollList", "carbon.MixinCarbonDynamicList")),
    SCROLL_CODE_CHICKEN_CORE(new MixinBuilder("Animate wheel scrolling in CodeChickenCore panes").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.CODE_CHICKEN_CORE)
        .addRequiredMod(TargetMod.SCROLLING_EXTRAS)
        .setApplyIf(() -> PatchSwitches.enabled("scrollCodeChickenCore"))
        .addClientMixins("codechickencore.MixinGuiScrollPane")),
    CATALOGUE_DH(new MixinBuilder("Open Distant Horizons settings from Catalogue").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.CATALOGUE)
        .addRequiredMod(TargetMod.DISTANT_HORIZONS)
        .setApplyIf(() -> PatchSwitches.enabled("catalogueDistantHorizons"))
        .addClientMixins("catalogue.MixinCatalogueDh")),
    CARBON_DH(new MixinBuilder("Edit Distant Horizons settings in Carbon").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.CARBON_CONFIG)
        .addRequiredMod(TargetMod.DISTANT_HORIZONS)
        .setApplyIf(() -> PatchSwitches.enabled("carbonConfig") && PatchSwitches.enabled("carbonDistantHorizons"))
        .addClientMixins("distanthorizons.MixinDistantHorizonsSettings")),
    CARBON_FILE_ICONS(new MixinBuilder("Reset Carbon file icon tint").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.CARBON_CONFIG)
        .setApplyIf(() -> PatchSwitches.enabled("carbonFileIcons"))
        .addClientMixins("carbon.MixinConfigFileIcon")),
    CATALOGUE_ICONS(new MixinBuilder("Load Catalogue list images off the render thread").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.CATALOGUE)
        .setApplyIf(() -> PatchSwitches.enabled("catalogueIcons"))
        .addClientMixins("catalogue.CatalogueCacheAccessor", "catalogue.MixinCatalogueEntry")),
    CATALOGUE_METADATA(new MixinBuilder("Fill missing Catalogue Vintage mod details").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.CATALOGUE)
        .setApplyIf(() -> PatchSwitches.enabled("catalogueMetadata"))
        .addClientMixins(
            "catalogue.MixinForgeModData",
            "catalogue.MixinImageType",
            "catalogue.MixinBuiltinLicenses",
            "catalogue.MixinCatalogueLicense")),
    CATALOGUE_LAYOUT(new MixinBuilder("Fit Catalogue Vintage headings in the details pane").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.CATALOGUE)
        .setApplyIf(() -> PatchSwitches.enabled("catalogueLayout"))
        .addClientMixins("catalogue.MixinCatalogueLayout")),
    SCROLL_CATALOGUE(new MixinBuilder("Animate wheel scrolling in Catalogue").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.CATALOGUE)
        .addRequiredMod(TargetMod.SCROLLING_EXTRAS)
        .setApplyIf(() -> PatchSwitches.enabled("scrollCatalogue"))
        .addClientMixins("catalogue.MixinCatalogueListExtended")),
    ANGELICA_SLIDERS(new MixinBuilder("Keep video sliders active and allow precise adjustments").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.ANGELICA)
        .setApplyIf(
            () -> PatchSwitches.enabled("angelicaSliderDrag") || PatchSwitches.enabled("angelicaSliderPrecision"))
        .addClientMixins("angelica.MixinSliderControlElement")),
    ANGELICA_SCROLLBAR(new MixinBuilder("Track video settings scrollbars per frame").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.ANGELICA)
        .setApplyIf(() -> PatchSwitches.enabled("angelicaScrollbar"))
        .addClientMixins("angelica.MixinVideoScrollbar")),
    SCROLL_ANGELICA(
        new MixinBuilder("Animate wheel scrolling in Angelica shader and lighting lists").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.ANGELICA)
            .setApplyIf(() -> PatchSwitches.enabled("angelicaWheel") || PatchSwitches.enabled("scrollIris"))
            .addClientMixins("angelica.MixinIrisGuiSlotScroll")),
    SCROLL_SERVER_UTILITIES(new MixinBuilder("Animate wheel scrolling in ServerUtilities").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.SERVER_UTILITIES)
        .addRequiredMod(TargetMod.SCROLLING_EXTRAS)
        .setApplyIf(() -> PatchSwitches.enabled("scrollServerUtilities"))
        .addClientMixins("serverutilities.MixinScrollBar")),
    SCROLL_STRUCTURE_MEMORY(new MixinBuilder("Animate wheel scrolling in Structure Memory").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.STRUCTURE_MEMORY)
        .addRequiredMod(TargetMod.SCROLLING_EXTRAS)
        .setApplyIf(() -> PatchSwitches.enabled("scrollStructureMemory"))
        .addClientMixins("structurememory.MixinMemoryScreen")),
    SCROLL_ANTIQUE_ATLAS(new MixinBuilder("Animate wheel scrolling in Antique Atlas marker lists").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.ANTIQUE_ATLAS)
        .addRequiredMod(TargetMod.SCROLLING_EXTRAS)
        .setApplyIf(() -> PatchSwitches.enabled("scrollAtlas"))
        .addClientMixins("antiqueatlas.MixinAtlasScrollbar")),
    SCROLL_WAILA(new MixinBuilder("Animate wheel scrolling in Waila tables").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.WAILA)
        .addRequiredMod(TargetMod.SCROLLING_EXTRAS)
        .setApplyIf(() -> PatchSwitches.enabled("scrollWaila"))
        .addClientMixins("waila.MixinViewportScrollable")),
    SCROLL_BATTLEGEAR(new MixinBuilder("Animate wheel scrolling in Battlegear lists").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.BATTLEGEAR)
        .addRequiredMod(TargetMod.SCROLLING_EXTRAS)
        .setApplyIf(() -> PatchSwitches.enabled("scrollBattlegear"))
        .addClientMixins("battlegear.MixinBattleList", "battlegear.MixinBattleListScreen")),
    SCROLL_PROJECT_ZULU(new MixinBuilder("Animate wheel scrolling in Project Zulu spawner lists").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.PROJECT_ZULU)
        .addRequiredMod(TargetMod.SCROLLING_EXTRAS)
        .setApplyIf(() -> PatchSwitches.enabled("scrollProjectZulu"))
        .addClientMixins("projectzulu.MixinSpawnerList", "projectzulu.MixinSpawnerListScreen")),
    CARBON_WHEEL(new MixinBuilder("Use lwjgl3ify wheel units on Carbon screens").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.CARBON_CONFIG)
        .addRequiredMod(TargetMod.LWJGL3IFY)
        .setApplyIf(() -> PatchSwitches.enabled("carbonConfig") && PatchSwitches.enabled("carbonWheel"))
        .addClientMixins("carbon.MixinCarbonWheel")),
    CARBON_HOVER(new MixinBuilder("Check only the hovered Carbon row for tooltips and wheel input").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.CARBON_CONFIG)
        .setApplyIf(() -> PatchSwitches.enabled("carbonConfig") && PatchSwitches.enabled("carbonListHover"))
        .addClientMixins("carbon.MixinCarbonListTooltips", "carbon.MixinCarbonListWheel")),
    CARBON_LOGO(new MixinBuilder("Remove the top left Carbon mod page button").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.CARBON_CONFIG)
        .setApplyIf(() -> PatchSwitches.enabled("carbonConfig") && PatchSwitches.enabled("carbonHideLogo"))
        .addClientMixins("carbon.MixinCarbonLogo")),
    CARBON_BACKGROUND(new MixinBuilder("Use Clear My Background behind Carbon settings").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.CARBON_CONFIG)
        .addRequiredMod(TargetMod.CLEAR_MY_BACKGROUND)
        .setApplyIf(() -> PatchSwitches.enabled("carbonConfig") && PatchSwitches.enabled("carbonBackground"))
        .addClientMixins("carbon.MixinCarbonBackground")),
    CARBON_PROMPTS(new MixinBuilder("Make Carbon confirmations legible").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.CARBON_CONFIG)
        .setApplyIf(() -> PatchSwitches.enabled("carbonConfig") && PatchSwitches.enabled("carbonPrompts"))
        .addClientMixins("carbon.MixinCarbonPrompt")),
    CARBON_COLUMNS(new MixinBuilder("Fit nested Carbon categories to the screen").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.CARBON_CONFIG)
        .setApplyIf(() -> PatchSwitches.enabled("carbonConfig") && PatchSwitches.enabled("carbonColumns"))
        .addClientMixins("carbon.MixinCarbonColumns")),
    CARBON_DASHBOARD_WIDGETS(
        new MixinBuilder("Hide UZ stats and the sleep bar behind Carbon settings").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.CARBON_CONFIG)
            .addRequiredMod(TargetMod.DASHBOARD)
            .setApplyIf(() -> PatchSwitches.enabled("carbonConfig") && PatchSwitches.enabled("carbonDashboardWidgets"))
            .addClientMixins("carbon.MixinDashboardWidgets")),
    CARBON_COLOR_PICKER(new MixinBuilder("Keep AngelLib colour pickers in Carbon").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.CARBON_CONFIG)
        .setApplyIf(() -> PatchSwitches.enabled("carbonConfig") && PatchSwitches.enabled("carbonColorPicker"))
        .addClientMixins("carbon.MixinForgeColor", "carbon.MixinColorButton")),
    CARBON_SLOT_GRIDS(new MixinBuilder("Pick slot positions in Carbon").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.CARBON_CONFIG)
        .setApplyIf(() -> PatchSwitches.enabled("carbonConfig") && PatchSwitches.enabled("carbonSlotGrids"))
        .addClientMixins("carbon.MixinSlotGrid")),
    CARBON_ROWS(new MixinBuilder("Wrap long Carbon setting names").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.CARBON_CONFIG)
        .setApplyIf(() -> PatchSwitches.enabled("carbonConfig") && PatchSwitches.enabled("carbonWrapLabels"))
        .addClientMixins("carbon.MixinCarbonRows")),
    CARBON_TOOLTIP(new MixinBuilder("Separate setting names from keys and hide redundant keys").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.CARBON_CONFIG)
        .setApplyIf(() -> PatchSwitches.enabled("carbonConfig") && PatchSwitches.enabled("carbonTooltips"))
        .addClientMixins("carbon.MixinCarbonTooltip")),
    CARBON_SOUNDS(new MixinBuilder("Edit Dynamic Surroundings sounds in Carbon").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.CARBON_CONFIG)
        .addRequiredMod(TargetMod.DYNAMIC_SURROUNDINGS)
        .setApplyIf(() -> PatchSwitches.enabled("carbonConfig") && PatchSwitches.enabled("carbonTools"))
        .addClientMixins("carbon.MixinSoundEditor", "carbon.MixinSoundSearch")),
    CARBON_ORIGINAL(new MixinBuilder("Keep original Forge screens accessible from Carbon").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.CARBON_CONFIG)
        .setApplyIf(
            () -> PatchSwitches.enabled("carbonConfig")
                && (PatchSwitches.enabled("carbonOriginalSettings") || PatchSwitches.enabled("carbonTools")))
        .addClientMixins("carbon.MixinConfigListScreen")),
    CARBON_LABELS(new MixinBuilder("Organize Carbon Forge settings").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.CARBON_CONFIG)
        .setApplyIf(
            () -> PatchSwitches.enabled("carbonConfig")
                && (PatchSwitches.enabled("carbonLabels") || PatchSwitches.enabled("carbonVisibility")))
        .addClientMixins("carbon.MixinForgeConfig")),
    CARBON_CONFIG(new MixinBuilder("Let Carbon see Forge configs loaded after Angelica").setPhase(Phase.EARLY)
        .addRequiredMod(TargetMod.CARBON_CONFIG)
        .setApplyIf(() -> PatchSwitches.enabled("carbonConfig"))
        .addClientMixins("minecraft.MixinCarbonConfig", "carbon.MixinEventHandler")),
    MAIN_MENU_INFO(new MixinBuilder("Show Forge branding on the menu info button").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.CUSTOM_MAIN_MENU)
        .setApplyIf(() -> PatchSwitches.enabled("mainMenuInfo"))
        .addClientMixins("custommainmenu.MixinInfoButton")),
    FLUX_LOADING_PAUSE(new MixinBuilder("Hold controls until FluxLoading fades out").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.FLUX_LOADING)
        .setApplyIf(() -> PatchSwitches.enabled("fluxLoadingPause"))
        .addClientMixins("fluxloading.MixinLoadingPause")),
    FLUX_LOADING_GAME_PAUSE(new MixinBuilder("Pause private worlds during FluxLoading").setPhase(Phase.EARLY)
        .addRequiredMod(TargetMod.FLUX_LOADING)
        .setApplyIf(() -> PatchSwitches.enabled("fluxLoadingPause"))
        .addClientMixins(
            "minecraft.MixinLoadingClient",
            "minecraft.MixinLoadingCamera",
            "minecraft.MixinLoadingPlayer",
            "minecraft.MixinLoadingWorld",
            "minecraft.MixinLoadingWorldClient",
            "minecraft.MixinLoadingServerTick",
            "minecraft.MixinLoadingEntities",
            "minecraft.MixinLoadingDamage")),
    FLUX_LOADING_PROGRESS(new MixinBuilder("Draw Et Futurum's loading bar over FluxLoading").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.FLUX_LOADING)
        .addRequiredMod(TargetMod.ET_FUTURUM)
        .setApplyIf(() -> PatchSwitches.enabled("fluxLoadingProgress"))
        .addClientMixins(
            "fluxloading.AccessorWorldLoadingScreen",
            "etfuturum.MixinLoadingScreenRenderer",
            "etfuturum.MixinLoadingScreenHooks")),
    WORLD_PROGRESS(new MixinBuilder("Track world startup and spawn chunks").setPhase(Phase.EARLY)
        .addRequiredMod(TargetMod.FLUX_LOADING)
        .setApplyIf(() -> PatchSwitches.enabled("worldLoadingInfo") && PatchSwitches.enabled("fluxLoadingProgress"))
        .addClientMixins(
            "minecraft.MixinDimensionProgress",
            "minecraft.MixinWorldSpawnProgress",
            "minecraft.MixinJoinProgress")),
    SHADER_PROGRESS(new MixinBuilder("Track Angelica shader preparation").setPhase(Phase.EARLY)
        .addRequiredMod(TargetMod.ANGELICA)
        .addRequiredMod(TargetMod.FLUX_LOADING)
        .setApplyIf(() -> PatchSwitches.enabled("worldLoadingInfo") && PatchSwitches.enabled("fluxLoadingProgress"))
        .addClientMixins("angelica.MixinShaderProgress", "angelica.MixinShaderPassProgress")),
    SPAWN_SETTINGS_PROGRESS(new MixinBuilder("Show Just Another Spawner startup tasks").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.JUST_ANOTHER_SPAWNER)
        .addRequiredMod(TargetMod.FLUX_LOADING)
        .addRequiredMod(TargetMod.ET_FUTURUM)
        .setApplyIf(() -> PatchSwitches.enabled("worldLoadingInfo") && PatchSwitches.enabled("fluxLoadingProgress"))
        .addClientMixins("justanotherspawner.MixinSpawnSettingsProgress")),
    FLUX_LOADING_INFO(new MixinBuilder("Show world progress until terrain is ready").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.FLUX_LOADING)
        .addRequiredMod(TargetMod.ET_FUTURUM)
        .setApplyIf(() -> PatchSwitches.enabled("worldLoadingInfo") && PatchSwitches.enabled("fluxLoadingProgress"))
        .addClientMixins("fluxloading.MixinLoadingInfo")),
    PANORAMA_PREVIEW(new MixinBuilder("Keep the loading skybox moving through client world setup").setPhase(Phase.EARLY)
        .addRequiredMod(TargetMod.PANORAMAXXING)
        .addRequiredMod(TargetMod.FLUX_LOADING)
        .setApplyIf(
            () -> PatchSwitches.enabled("panoramaPreview") && PatchSwitches.enabled("panoramaFrameRate")
                && PanoramaSupport.available())
        .addClientMixins(
            "panoramaxxing.AccessorPanoramaRenderer",
            "panoramaxxing.MixinLoadingPreview",
            "minecraft.MixinPanoramaPreview")),
    PANORAMA_FRAME_RATE(new MixinBuilder("Pace moving panoramas during integrated server startup").setPhase(Phase.EARLY)
        .addRequiredMod(TargetMod.PANORAMAXXING)
        .addRequiredMod(TargetMod.FLUX_LOADING)
        .setApplyIf(() -> PatchSwitches.enabled("panoramaFrameRate"))
        .addClientMixins("panoramaxxing.AccessorLoadingPanorama", "minecraft.MixinPanoramaFrameRate")),
    FLUX_LOADING_TERRAIN(
        new MixinBuilder("Wait for visible terrain before fading the loading screenshot").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.FLUX_LOADING)
            .addRequiredMod(TargetMod.ANGELICA)
            .setApplyIf(() -> PatchSwitches.enabled("fluxLoadingTerrain"))
            .addClientMixins("fluxloading.MixinInitialTerrain")),
    FLUX_LOADING_DISTANT_TERRAIN(new MixinBuilder("Check the first Distant Horizons terrain pass").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.FLUX_LOADING)
        .addRequiredMod(TargetMod.ANGELICA)
        .addRequiredMod(TargetMod.DISTANT_HORIZONS)
        .setApplyIf(() -> PatchSwitches.enabled("fluxLoadingTerrain"))
        .addClientMixins("distanthorizons.MixinLoadingTerrain")),
    FLUX_LOADING_TRANSITION(
        new MixinBuilder("Keep FluxLoading input and hotbar in sync with the screenshot").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.FLUX_LOADING)
            .setApplyIf(() -> PatchSwitches.enabled("fluxLoadingTransition"))
            .addClientMixins("fluxloading.MixinLoadingTransition")),
    FLUX_LOADING_THUMBNAILS(
        new MixinBuilder("Honor FluxLoading's thumbnail switch when saving icons").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.FLUX_LOADING)
            .setApplyIf(() -> PatchSwitches.enabled("fluxLoadingThumbnails"))
            .addClientMixins("fluxloading.AccessorFluxLoadingConfig", "fluxloading.MixinWorldThumbnails")),
    FLUX_LOADING_RESIZE(new MixinBuilder("Fit FluxLoading screenshots to the current window").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.FLUX_LOADING)
        .setApplyIf(() -> PatchSwitches.enabled("fluxLoadingResize"))
        .addClientMixins("fluxloading.MixinWorldLoadingScreenOverhaul")),
    BETTER_FOLIAGE_SHORT_GRASS(
        new MixinBuilder("Give Better Foliage's short grass the shader material of tall grass").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.BETTER_FOLIAGE)
            .addRequiredMod(TargetMod.ANGELICA)
            .setApplyIf(() -> PatchSwitches.enabled("betterFoliageShortGrass") && BetterFoliageBuild.filtersMoved())
            .addClientMixins("betterfoliage.v2.MixinGrassRenderer")),
    BETTER_FOLIAGE_SALT_GRASS(new MixinBuilder("Match short grass to SaltyMod's grass overlay").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.BETTER_FOLIAGE)
        .addRequiredMod(TargetMod.SALTYMOD)
        .setApplyIf(() -> PatchSwitches.enabled("betterFoliageSaltGrass") && BetterFoliageBuild.filtersMoved())
        .addClientMixins("betterfoliage.v2.MixinSaltGrassTint")),
    BETTER_FOLIAGE_FILTER_CACHE(new MixinBuilder(
        "Keep Better Foliage's block filter cache safe across Angelica's chunk threads, without garbage")
            .setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.BETTER_FOLIAGE)
            .setApplyIf(() -> PatchSwitches.enabled("betterFoliageFilterCache") && !BetterFoliageBuild.filtersMoved())
            .addClientMixins("betterfoliage.MixinBlockFilterCache", "betterfoliage.AccessorBlockFilterRule")),
    BETTER_FOLIAGE_2_FILTER_CACHE(
        new MixinBuilder("The same for Better Foliage 2.0's rewritten block filters").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.BETTER_FOLIAGE)
            .setApplyIf(() -> PatchSwitches.enabled("betterFoliageFilterCache") && BetterFoliageBuild.filtersMoved())
            .addClientMixins("betterfoliage.v2.MixinBlockFilterCache", "betterfoliage.v2.AccessorBlockFilterRule")),
    AETHER_TORCH_CLOCK(
        new MixinBuilder("Burn the Aether's torches on AAC's clock, drawn as vanilla's torch").setPhase(Phase.LATE)
            .addRequiredMod(TargetMod.REALISTIC_TORCHES)
            .addRequiredMod(TargetMod.AETHER)
            .setApplyIf(() -> PatchSwitches.enabled("torchClock"))
            .addCommonMixins("aether.MixinAetherTorchClock")
            .addClientMixins("aether.MixinAetherTorchLook")),
    CHEST_SNEAK_PLACING(new MixinBuilder("Pair chests placed while sneaking only on purpose").setPhase(Phase.EARLY)
        .addRequiredMod(TargetMod.ADJACHEST)
        .setApplyIf(() -> PatchSwitches.enabled("chestSneakPlacing"))
        .addCommonMixins(
            "minecraft.MixinItemStackPlaceClick",
            "minecraft.MixinTileEntityChestPairs",
            "minecraft.MixinBlockChestSneakPlace")),
    AETHER_CHEST_PAIRS(new MixinBuilder("Pair the Aether's chests as AdjaChest pairs vanilla ones").setPhase(Phase.LATE)
        .addRequiredMod(TargetMod.AETHER)
        .addRequiredMod(TargetMod.ADJACHEST)
        .setApplyIf(() -> PatchSwitches.enabled("aetherChestPairs"))
        .addCommonMixins("aether.MixinAetherChestPairs", "aether.MixinAetherChestBlocks"));

    private final MixinBuilder builder;

    Mixins(MixinBuilder builder) {
        this.builder = builder;
    }

    @Override
    public MixinBuilder getBuilder() {
        return builder;
    }
}
