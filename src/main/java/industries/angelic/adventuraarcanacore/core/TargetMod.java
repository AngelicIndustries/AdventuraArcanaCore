package industries.angelic.adventuraarcanacore.core;

import com.gtnewhorizon.gtnhmixins.builders.ITargetMod;
import com.gtnewhorizon.gtnhmixins.builders.TargetModBuilder;

/** Optional targets, identified by mod ID or coremod class without loading their classes. */
public enum TargetMod implements ITargetMod {

    /** Found by class, as its mixins change vanilla's chests before mods load. */
    ADJACHEST(new TargetModBuilder().setModId("adjachest")
        .setTargetClass("invalid.myask.adjachest.AdjaChest")),
    ADVENTURE_BACKPACK(new TargetModBuilder().setModId("adventurebackpack")
        .setTargetClass("com.darkona.adventurebackpack.AdventureBackpack")),
    AETHER(new TargetModBuilder().setModId("aether_legacy")
        .setTargetClass("com.gildedgames.the_aether.Aether")),
    /** Found by its coremod too, for early patches to the classes it changes. */
    ANGELICA(new TargetModBuilder().setModId("angelica")
        .setCoreModClass("com.gtnewhorizons.angelica.loading.AngelicaTweaker")),
    BATTLE_TOWERS(new TargetModBuilder().setModId("AS_BattleTowers")
        .setTargetClass("atomicstryker.battletowers.common.WorldGenHandler")),
    BAUBLES_EXPANDED(new TargetModBuilder().setModId("Baubles|Expanded")),
    /** The Better Sleeping build the patches are written against. */
    BETTER_SLEEPING(new TargetModBuilder().setModId("bettersleeping")
        .setTargetClass("cz.ondraster.bettersleeping.BetterSleeping")
        .testModVersion("bettersleeping", "1.7.10-1.2.27")),
    DASHBOARD(new TargetModBuilder().setModId("dashboard")
        .setTargetClass("com.gtnewhorizons.dashboard.Dashboard")),
    BATTLEGEAR(new TargetModBuilder().setModId("battlegear2")
        .setTargetClass("mods.battlegear2.utils.BattlegearConfig")),
    BETTER_FOLIAGE(new TargetModBuilder().setModId("BetterFoliage")
        .setTargetClass("mods.betterfoliage.BetterFoliageMod")),
    BIOMIC(new TargetModBuilder().setModId("biomic")
        .setTargetClass("industries.angelic.biomic.world.TallWorlds")),
    BIBLIOCRAFT(new TargetModBuilder().setModId("BiblioCraft")
        .setTargetClass("jds.bibliocraft.BiblioCraft")),
    BIOMES_O_PLENTY(new TargetModBuilder().setModId("BiomesOPlenty")),
    CLEAR_MY_BACKGROUND(new TargetModBuilder().setModId("clearmybackground")
        .setTargetClass("com.clear.clearmybackground.ClearMyBackground")),
    OLDER_PING(new TargetModBuilder().setModId("olderpingdisplay")
        .setTargetClass("industries.angelic.olderpingdisplay.Config")),
    VRAP(new TargetModBuilder().setModId("vrap")
        .setTargetClass("industries.angelic.vrap.VrapConfig")),
    SCROLLING_EXTRAS(new TargetModBuilder().setModId("scrollingextras")),
    CODE_CHICKEN_CORE(new TargetModBuilder().setModId("CodeChickenCore")),
    CATALOGUE(new TargetModBuilder().setModId("catalogue")),
    SALUTATION(new TargetModBuilder().setModId("salutation")),
    SERVER_UTILITIES(new TargetModBuilder().setModId("serverutilities")),
    ANTIQUE_ATLAS(new TargetModBuilder().setModId("antiqueatlas")),
    CARBON_CONFIG(new TargetModBuilder().setModId("carbonconfig")
        .setCoreModClass("carbonconfiglib.impl.internal.CarbonConfigHooks")),
    CONTROLLING(new TargetModBuilder().setModId("controlling")),
    CHROMATIC_TOOLTIPS(new TargetModBuilder().setModId("chromatictooltips")),
    CHROMATIC_TOOLTIPS_COMPAT(new TargetModBuilder().setModId("chromatictooltipscompat")),
    COOKING_FOR_BLOCKHEADS(new TargetModBuilder().setModId("cookingforblockheads")
        .setTargetClass("net.blay09.mods.cookingforblockheads.registry.CookingRegistry")),
    HARVESTCRAFT(new TargetModBuilder().setModId("harvestcraft")),
    CUSTOM_MAIN_MENU(new TargetModBuilder().setModId("custommainmenu")
        .setTargetClass("lumien.custommainmenu.gui.GuiCustomButton")),
    DIMENSIONAL_DOORS(new TargetModBuilder().setModId("dimdoors")
        .setTargetClass("org.dimdev.dimdoors.core.DDTeleporter")),
    DISTANT_HORIZONS(new TargetModBuilder().setModId("distanthorizons")),
    DYNAMIC_SURROUNDINGS(new TargetModBuilder().setModId("dsurround")),
    ENDLESSIDS(new TargetModBuilder().setModId("endlessids")),
    ET_FUTURUM(new TargetModBuilder().setModId("etfuturum")),
    FLUX_LOADING(new TargetModBuilder().setModId("fluxloading")
        .setCoreModClass("com.tttsaurus.fluxloading.FluxLoadingCoremod")),
    PANORAMAXXING(new TargetModBuilder().setModId("panoramaxxing")
        .setCoreModClass("industries.angelic.panoramaxxing.core.EarlyMixinLoader")),
    JUST_ANOTHER_SPAWNER(new TargetModBuilder().setModId("JustAnotherSpawner")),
    GAIA_TWEAKS(new TargetModBuilder().setModId("gaiablossom")
        .setCoreModClass("henrykado.gaiablossom.asm.GaiaCore")),
    GROWTHCRAFT(new TargetModBuilder().setModId("Growthcraft")),
    GOLEM_TWEAKS(new TargetModBuilder().setModId("GolemTweaks")),
    /** Hodgepodge builds with the chunk generation guard (preventEntityChunkLoading). */
    HODGEPODGE(new TargetModBuilder().setModId("hodgepodge")
        .setTargetClass("com.mitchej123.hodgepodge.mixins.hooks.ChunkGenScheduler")),
    /** Natura builds whose classes the patches are written against. */
    LWJGL3IFY(new TargetModBuilder().setModId("lwjgl3ify")),
    NATURA(new TargetModBuilder().setModId("Natura")
        .setTargetClass("mods.natura.Natura")
        .testModVersion("Natura", version -> "2.8.19".equals(version) || "2.8.24".equals(version))),
    NEI(new TargetModBuilder().setModId("NotEnoughItems")
        .setTargetClass("codechicken.nei.NEIModContainer")),
    NETHERLICIOUS(new TargetModBuilder().setModId("netherlicious")
        .setTargetClass("DelirusCrux.Netherlicious.Netherlicious")),
    OPENBLOCKS(new TargetModBuilder().setModId("OpenBlocks")
        .setTargetClass("openblocks.OpenBlocks")),
    LLIBRARY(new TargetModBuilder().setModId("llibrary")),
    PLANTMEGAPACK(new TargetModBuilder().setModId("plantmegapack")),
    REALISTIC_TORCHES(new TargetModBuilder().setModId("RealisticTorches")
        .setTargetClass("com.chaosthedude.realistictorches.handler.TorchHandler")),
    PROJECT_ZULU(new TargetModBuilder().setModId("ProjectZulu|Core")
        .setTargetClass("com.stek101.projectzulu.common.DeathGamerules")),
    RECURRENT_COMPLEX(new TargetModBuilder().setModId("reccomplex")
        .setTargetClass("ivorius.reccomplex.RecurrentComplex")),
    RUINS(new TargetModBuilder().setModId("AS_Ruins")
        .setTargetClass("atomicstryker.ruins.common.RuinsMod")),
    /** Found by its coremod, as its mixins change vanilla's worlds before mods load. */
    SPECIAL_MOBS(new TargetModBuilder().setModId("SpecialMobs")
        .setTargetClass("toast.specialMobs.ReplacementEntry")),
    SUPERNOVA(new TargetModBuilder().setModId("supernova")
        .setCoreModClass("com.mitchej123.supernova.core.SupernovaCore")),
    WAWEL_AUTH(new TargetModBuilder().setModId("wawelauth")
        .setCoreModClass("industries.angelic.wawelauth.core.EarlyMixinLoader")),
    TWILIGHT_FOREST(new TargetModBuilder().setModId("TwilightForest")
        .setTargetClass("twilightforest.TwilightForestMod")),
    URALTE_ZAUBER(new TargetModBuilder().setModId("uraltezauber")),
    VILLAGE_NAMES(new TargetModBuilder().setModId("VillageNames")
        .setTargetClass("astrotibs.villagenames.village.StructureVillageVN")),
    VINTAGE_DAMAGE_INDICATORS(new TargetModBuilder().setModId("vintagedamageindicators")),
    WAILA(new TargetModBuilder().setModId("Waila")),
    WAWLA(new TargetModBuilder().setModId("wawla")),
    WILD_MOBS(new TargetModBuilder().setModId("wildmobsmod")
        .setTargetClass("com.wildmobsmod.main.WildMobsMod")),
    MOB_REWIND_ICE_FIRE(new TargetModBuilder().setModId("mobrewindiceandfire")),
    MOWZIES_MOBS(new TargetModBuilder().setModId("mowziesmobs")
        .setTargetClass("com.bobmowzie.mowziesmobs.MowziesMobs")),
    STRUCTURE_MEMORY(new TargetModBuilder().setModId("structurememory")
        .setTargetClass("xsoras.structurememory.memory.MemoryStore")),
    /**
     * SaltyMod 2.1.3, the first build with the Salt Grass flattening and Bee Burrow stripping sounds. No mod ID: with
     * one, the late loader counts the mod as present and never runs the version test.
     */
    SALTYMOD_2_1_3(new TargetModBuilder().setTargetClass("darkbum.saltymod.SaltyMod")
        .testModVersion("saltymod", "2.0.0-master.164+575583cf7f")),
    /** The SaltyMod builds the patches are written against, 2.1.2 and 2.1.3 (their runtime version strings). */
    SALTYMOD(new TargetModBuilder().setTargetClass("darkbum.saltymod.SaltyMod")
        .testModVersion(
            "saltymod",
            version -> "2.0.0-master.162+2a8955c302-dirty".equals(version)
                || "2.0.0-master.164+575583cf7f".equals(version)));

    private final TargetModBuilder builder;

    TargetMod(TargetModBuilder builder) {
        this.builder = builder;
    }

    @Override
    public TargetModBuilder getBuilder() {
        return builder;
    }
}
