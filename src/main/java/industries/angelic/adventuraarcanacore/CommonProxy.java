package industries.angelic.adventuraarcanacore;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.adventuraarcanacore.compartment.Compartments;
import industries.angelic.adventuraarcanacore.compartment.TileCompartment;
import industries.angelic.adventuraarcanacore.compat.baubles.BaubleSlots;
import industries.angelic.adventuraarcanacore.compat.biomic.BiomicIntegration;
import industries.angelic.adventuraarcanacore.compat.cookingforblockheads.Toasts;
import industries.angelic.adventuraarcanacore.compat.jars.PixieJars;
import industries.angelic.adventuraarcanacore.compat.mobrewindmm.SeaNaga;
import industries.angelic.adventuraarcanacore.compat.netherlicious.NetherliciousDuplicates;
import industries.angelic.adventuraarcanacore.compat.netherlicious.NetherliciousLanterns;
import industries.angelic.adventuraarcanacore.compat.realistictorches.TorchClock;
import industries.angelic.adventuraarcanacore.compat.realistictorches.Torches;
import industries.angelic.adventuraarcanacore.compat.uraltezauber.UralteZauberCompat;
import industries.angelic.adventuraarcanacore.core.PatchSwitches;
import industries.angelic.adventuraarcanacore.food.BambooShoots;
import industries.angelic.adventuraarcanacore.food.FoodBlocks;
import industries.angelic.adventuraarcanacore.food.FoodLinks;
import industries.angelic.adventuraarcanacore.food.PamFood;
import industries.angelic.adventuraarcanacore.food.PamMeats;
import industries.angelic.adventuraarcanacore.food.TomatoCrop;
import industries.angelic.adventuraarcanacore.gui.GuiHandler;
import industries.angelic.adventuraarcanacore.item.ItemCreativeSword;
import industries.angelic.adventuraarcanacore.sounds.WolfHowls;
import industries.angelic.adventuraarcanacore.unify.PreferredStacks;
import industries.angelic.adventuraarcanacore.util.BrokenRecipes;
import industries.angelic.adventuraarcanacore.util.RemovedSpawns;
import industries.angelic.adventuraarcanacore.wood.WoodTab;
import industries.angelic.adventuraarcanacore.wood.bench.WoodBenches;
import industries.angelic.adventuraarcanacore.wood.slab.WoodSlabs;
import industries.angelic.adventuraarcanacore.worktable.TileWorktable;
import industries.angelic.adventuraarcanacore.worktable.Worktables;

public class CommonProxy {

    public void preInit(FMLPreInitializationEvent event) {
        Config.loadConfig(event.getSuggestedConfigurationFile());
        WoodTab.init();
        WoodBenches.register();
        WoodSlabs.register();
        Toasts.register();
        industries.angelic.adventuraarcanacore.giraffe.Giraffes.preInit();
        if (PatchSwitches.enabled("creativeSword"))
            GameRegistry.registerItem(new ItemCreativeSword(), "creative_sword");
        if (Config.enableCompartments) Compartments.preInit();
        if (Config.enableWorktable) Worktables.preInit();
        if (Config.enableWildFood) FoodBlocks.register();
        if (Config.enableBambooShoots) BambooShoots.register();
        if (Loader.isModLoaded("biomic")) BiomicIntegration.preInit();
        if (Loader.isModLoaded("RealisticTorches")) Torches.preInit();
        if (Loader.isModLoaded("uraltezauber") && Loader.isModLoaded("ProjectZulu|Core")
            && PatchSwitches.enabled("projectZuluPharaohWizard")) UralteZauberCompat.preInit();
        PixieJars.preInit();
        if (Config.extraBaubleSlots && Loader.isModLoaded("Baubles|Expanded")) BaubleSlots.requestShared();
        NetworkRegistry.INSTANCE.registerGuiHandler(AdventuraArcanaCore.instance, new GuiHandler());
        MinecraftForge.EVENT_BUS.register(new WolfHowls());
    }

    public void init(FMLInitializationEvent event) {
        if (event.getSide()
            .isServer() && Loader.isModLoaded("mobrewindmm")
            && PatchSwitches.enabled("mobRewindSeaNaga")) SeaNaga.installServerNames();
        if (Loader.isModLoaded("harvestcraft") && PatchSwitches.enabled("pamMeats")) PamMeats.register();
        PixieJars.init();
        // Before spawn managers such as JustAnotherSpawner copy the biome spawn lists in postInit
        industries.angelic.adventuraarcanacore.giraffe.Giraffes.init();
        RemovedSpawns.apply(Config.removedSpawns);
        if (Loader.isModLoaded("netherlicious") && Loader.isModLoaded("Baubles|Expanded")
            && PatchSwitches.enabled("netherliciousLanternBaubles")) NetherliciousLanterns.registerWithMoBends();
    }

    public void postInit(FMLPostInitializationEvent event) {
        PreferredStacks.register();
        if (PatchSwitches.enabled("preferredHarvests") && Loader.isModLoaded("plantmegapack") && PamFood.installed())
            TomatoCrop.register();
        Toasts.configure();
        PixieJars.registerRecipes();
        if (Config.enableCompartments) Compartments.registerRecipes();
        if (Config.enableWorktable) Worktables.registerRecipes();
        if (Config.foodLinks && PamFood.installed()) FoodLinks.register();
        if (Loader.isModLoaded("biomic")) BiomicIntegration.postInit();
        if (Config.dropBrokenRecipes) BrokenRecipes.drop();
        if (Config.netherliciousDuplicates && Loader.isModLoaded("netherlicious") && Loader.isModLoaded("etfuturum"))
            NetherliciousDuplicates.apply();
        if (Loader.isModLoaded("RealisticTorches")) {
            Torches.postInit();
            if (PatchSwitches.enabled("torchClock")) TorchClock.register();
        }
    }

    public void serverStarting(FMLServerStartingEvent event) {}

    public Object createCompartmentGui(EntityPlayer player, TileCompartment tile) {
        return null;
    }

    public Object createWoodBenchGui(EntityPlayer player, World world, int x, int y, int z) {
        return null;
    }

    public Object createWorktableGui(EntityPlayer player, TileWorktable tile) {
        return null;
    }

    public void onConfigReload() {}
}
