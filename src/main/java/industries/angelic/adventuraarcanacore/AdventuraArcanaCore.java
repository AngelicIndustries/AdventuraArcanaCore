package industries.angelic.adventuraarcanacore;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLConstructionEvent;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLInterModComms;
import cpw.mods.fml.common.event.FMLLoadCompleteEvent;
import cpw.mods.fml.common.event.FMLModIdMappingEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.adventuraarcanacore.compat.config.CarbonTools;
import industries.angelic.adventuraarcanacore.compat.cookingforblockheads.Toasts;
import industries.angelic.adventuraarcanacore.compat.etfuturum.ModernAssets;
import industries.angelic.adventuraarcanacore.core.PatchSwitches;
import industries.angelic.adventuraarcanacore.unify.PreferredStacks;
import industries.angelic.adventuraarcanacore.wood.WoodFamilies;
import industries.angelic.adventuraarcanacore.wood.WoodJoinery;
import industries.angelic.adventuraarcanacore.wood.WoodTab;
import industries.angelic.adventuraarcanacore.wood.antiquities.AntiquitiesWood;
import industries.angelic.adventuraarcanacore.wood.bench.WoodBenches;
import industries.angelic.adventuraarcanacore.wood.biblio.BiblioFurniture;
import industries.angelic.adventuraarcanacore.wood.drawers.WoodDrawers;
import industries.angelic.adventuraarcanacore.wood.slab.WoodSlabs;

@Mod(
    modid = AdventuraArcanaCore.MODID,
    name = "Adventura Arcana Core",
    version = Tags.VERSION,
    acceptedMinecraftVersions = "[1.7.10]",
    dependencies = "required-after:unimixins@[0.3.1,);after:biomic;after:etfuturum;after:netherlicious;after:cookingforblockheads;after:harvestcraft;after:plantmegapack;after:saltymod;after:dashboard@[1.0.2,);after:behavioral;after:salamander;after:depensurer;after:antiquities",
    guiFactory = "industries.angelic.adventuraarcanacore.gui.GuiFactory",
    customProperties = { @Mod.CustomProperty(k = "license", v = "LGPLv3"),
        @Mod.CustomProperty(
            k = "issueTrackerUrl",
            v = "https://github.com/AngelicIndustries/AdventuraArcanaCore/issues"),
        @Mod.CustomProperty(k = "iconFile", v = "assets/adventuraarcanacore/logo.png"),
        @Mod.CustomProperty(k = "backgroundFile", v = "assets/adventuraarcanacore/background.png") })
public class AdventuraArcanaCore {

    public static final String MODID = "adventuraarcanacore";
    public static final String MODGROUP = "industries.angelic";
    public static final Logger LOG = LogManager.getLogger(MODID);
    public static final boolean DEBUG_MODE = System.getenv("MCMODDING_DEBUG_MODE") != null;

    @Mod.Instance(MODID)
    public static AdventuraArcanaCore instance;

    @SidedProxy(
        clientSide = MODGROUP + "." + MODID + ".ClientProxy",
        serverSide = MODGROUP + "." + MODID + ".CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void construction(FMLConstructionEvent event) {
        ModernAssets.register(
            Loader.instance()
                .getConfigDir());
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        proxy.preInit(event);
        WoodJoinery.register();
        if (Loader.isModLoaded("antiquities")) AntiquitiesWood.register();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init(event);
        // Dimensional Doors' 6.x traps shoot arrows through fire when arrows catch fire, fire charges otherwise
        if (PatchSwitches.enabled("arrowsCatchFire")) FMLInterModComms.sendMessage("dimdoors", "arrowsCatchFire", "");
    }

    @Mod.EventHandler
    @SideOnly(Side.CLIENT)
    public void registerConfigTools(FMLInterModComms.IMCEvent event) {
        if (Loader.isModLoaded("carbonconfig") && PatchSwitches.enabled("carbonConfig")
            && PatchSwitches.enabled("carbonTools")) {
            CarbonTools.register(event);
        }
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        proxy.postInit(event);
    }

    @Mod.EventHandler
    public void loadComplete(FMLLoadCompleteEvent event) {
        Toasts.removeOtherRecipes();
        PreferredStacks.finish();
        if (PatchSwitches.enabled("woodFamilies")) WoodFamilies.install();
        WoodBenches.install();
        if (PatchSwitches.enabled("woodSlabs")) WoodSlabs.install();
        WoodJoinery.install();
        if (Loader.isModLoaded("antiquities") && PatchSwitches.enabled("antiquitiesWood")) AntiquitiesWood.install();
        if (Loader.isModLoaded("BiblioCraft") && PatchSwitches.enabled("woodFurniture")) BiblioFurniture.install();
        if (Loader.isModLoaded("StorageDrawers") && PatchSwitches.enabled("woodDrawers")) WoodDrawers.register();
        WoodTab.collectNative();
    }

    @Mod.EventHandler
    public void remapDrawerMaterials(FMLModIdMappingEvent event) {
        if (Loader.isModLoaded("StorageDrawers") && PatchSwitches.enabled("woodDrawers")) WoodDrawers.remap();
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        proxy.serverStarting(event);
    }

    public static void debug(String message) {
        if (DEBUG_MODE || Config.debugMode) {
            LOG.info("DEBUG: {}", message);
        }
    }
}
