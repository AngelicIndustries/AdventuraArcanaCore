package industries.angelic.adventuraarcanacore;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.world.World;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.common.MinecraftForge;

import cpw.mods.fml.client.config.GuiConfigEntries;
import cpw.mods.fml.client.event.ConfigChangedEvent;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import industries.angelic.adventuraarcanacore.compartment.Compartments;
import industries.angelic.adventuraarcanacore.compartment.TileCompartment;
import industries.angelic.adventuraarcanacore.compartment.client.CompartmentRenderer;
import industries.angelic.adventuraarcanacore.compartment.client.GuiCompartment;
import industries.angelic.adventuraarcanacore.compat.aether.AetherSkyrootDoor;
import industries.angelic.adventuraarcanacore.compat.angelica.AngelicaDSWeather;
import industries.angelic.adventuraarcanacore.compat.angelica.ColoredLightDebug;
import industries.angelic.adventuraarcanacore.compat.angelica.ShaderPackLogo;
import industries.angelic.adventuraarcanacore.compat.angelica.ShaderTuning;
import industries.angelic.adventuraarcanacore.compat.bettersleeping.BetterSleepingDashboard;
import industries.angelic.adventuraarcanacore.compat.catalogue.LicenseIcons;
import industries.angelic.adventuraarcanacore.compat.controls.ShortcutInfo;
import industries.angelic.adventuraarcanacore.compat.cookingforblockheads.ToasterBreadLook;
import industries.angelic.adventuraarcanacore.compat.jars.BlockPixieJar;
import industries.angelic.adventuraarcanacore.compat.jars.FireflyJarItemRenderer;
import industries.angelic.adventuraarcanacore.compat.jars.PixieJarRenderer;
import industries.angelic.adventuraarcanacore.compat.jars.PixieJars;
import industries.angelic.adventuraarcanacore.compat.jars.TilePixieJar;
import industries.angelic.adventuraarcanacore.compat.supernova.LightColorCommand;
import industries.angelic.adventuraarcanacore.compat.twilightforest.FireflyGlow;
import industries.angelic.adventuraarcanacore.core.AetherBuild;
import industries.angelic.adventuraarcanacore.core.PatchSwitches;
import industries.angelic.adventuraarcanacore.gui.ButtonTextures;
import industries.angelic.adventuraarcanacore.gui.MenuHud;
import industries.angelic.adventuraarcanacore.sounds.CaveMoodFilter;
import industries.angelic.adventuraarcanacore.wood.WoodFinishes;
import industries.angelic.adventuraarcanacore.wood.bench.WoodBenches;
import industries.angelic.adventuraarcanacore.worktable.TileWorktable;
import industries.angelic.adventuraarcanacore.worktable.client.GuiWorktable;
import twilightforest.block.TFBlocks;

public class ClientProxy extends CommonProxy {

    private PixieJarRenderer pixieJars;

    private static void registerColorPickers() {
        if (!PatchSwitches.enabled("configColorPicker") || !Loader.isModLoaded("angellib")) return;
        try {
            Class<? extends GuiConfigEntries.IConfigEntry> entry = Class
                .forName("industries.angelic.angellib.gui.ColorEntry$Rgb")
                .asSubclass(GuiConfigEntries.IConfigEntry.class);
            Config.getRawConfig()
                .getCategory(Config.Categories.BUTTONS)
                .get("hoverColor")
                .setConfigEntryClass(entry);
            Config.getRawConfig()
                .getCategory(Config.Categories.LOADING_WIDGET)
                .get("barColor")
                .setConfigEntryClass(entry);
        } catch (ClassNotFoundException | LinkageError unavailable) {
            // Older AngelLib versions keep the original hex fields.
        }
    }

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        WoodFinishes.install();
        registerColorPickers();
        if (Loader.isModLoaded("catalogue") && PatchSwitches.enabled("catalogueMetadata")) LicenseIcons.register();
        // Its own class, so nothing of Salamander's is loaded when the giraffe is off or Salamander is missing
        if (industries.angelic.adventuraarcanacore.giraffe.Giraffes.enabled())
            industries.angelic.adventuraarcanacore.giraffe.client.GiraffeClient.preInit();
        if (Loader.isModLoaded("minemoticon") && Loader.isModLoaded("controlling")
            && PatchSwitches.enabled("controlHints")) ShortcutInfo.register();
        if (Loader.isModLoaded("minemoticon") && Loader.isModLoaded("angelica")
            && PatchSwitches.enabled("angelicaShaderLogo")) ShaderPackLogo.register();
        if (Config.enableCompartments) {
            CompartmentRenderer renderer = new CompartmentRenderer();
            ClientRegistry.bindTileEntitySpecialRenderer(TileCompartment.class, renderer);
            MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(Compartments.BLOCK), renderer);
        }
        PixieJarRenderer.prepareRewind();
        if (PixieJars.pixieJar != null) {
            pixieJars = new PixieJarRenderer();
            BlockPixieJar.renderId = RenderingRegistry.getNextAvailableRenderId();
            RenderingRegistry.registerBlockHandler(BlockPixieJar.renderId, pixieJars);
            ClientRegistry.bindTileEntitySpecialRenderer(TilePixieJar.class, pixieJars);
        }
        MenuHud.register();
        MinecraftForge.EVENT_BUS.register(new CaveMoodFilter());
        if (Loader.isModLoaded("cookingforblockheads") && Loader.isModLoaded("saltymod")
            && PatchSwitches.enabled("toasterSaltedBread")) MinecraftForge.EVENT_BUS.register(new ToasterBreadLook());
        // Before Dashboard's postInit, as its API asks
        if (Loader.isModLoaded("dashboard") && Loader.isModLoaded("bettersleeping")
            && PatchSwitches.enabled("betterSleepingDashboard")) BetterSleepingDashboard.register();
        FMLCommonHandler.instance()
            .bus()
            .register(this);
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        super.postInit(event);
        if (Loader.isModLoaded("angelica") && Loader.isModLoaded("dsurround")
            && PatchSwitches.enabled("angelicaDsWeather")) AngelicaDSWeather.verify();
        if (Loader.isModLoaded("aether_legacy") && PatchSwitches.enabled("aetherSkyrootDoorIcon")
            && !AetherBuild.fixesItself()) AetherSkyrootDoor.fixIcon();
        if (Loader.isModLoaded("angelica") && PatchSwitches.enabled("angelicaDimensionShaderOptions"))
            ShaderTuning.register();
        if (Loader.isModLoaded("angelica") && PatchSwitches.enabled("coloredLightDebug")) ColoredLightDebug.register();
        if (Loader.isModLoaded("supernova") || Loader.isModLoaded("angelica")) LightColorCommand.register();
        if (Loader.isModLoaded("TwilightForest") && Loader.isModLoaded("angelica")
            && PatchSwitches.enabled("twilightForestFireflyGlow")
            && PatchSwitches.enabled("twilightForestFireflyShader")) FireflyGlow.register();
        // The critter jars' items, once their mods have made them
        PixieJarRenderer.registerRewind();
        if (PixieJars.pixieJar != null && PixieJars.bopJarFilled() != null)
            MinecraftForgeClient.registerItemRenderer(PixieJars.bopJarFilled(), pixieJars);
        if (PixieJars.pixieJar != null && Loader.isModLoaded("soundphysics")) PixieJars.muffleSound();
        if (Loader.isModLoaded("TwilightForest") && PatchSwitches.enabled("fireflyJarRelease")) MinecraftForgeClient
            .registerItemRenderer(Item.getItemFromBlock(TFBlocks.fireflyJar), new FireflyJarItemRenderer());
    }

    @Override
    public Object createCompartmentGui(EntityPlayer player, TileCompartment tile) {
        return new GuiCompartment(player, tile);
    }

    @Override
    public Object createWoodBenchGui(EntityPlayer player, World world, int x, int y, int z) {
        return WoodBenches.gui(player, world, x, y, z);
    }

    @Override
    public Object createWorktableGui(EntityPlayer player, TileWorktable tile) {
        return new GuiWorktable(player, tile);
    }

    @SubscribeEvent
    public void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
        if (AdventuraArcanaCore.MODID.equals(event.modID)) {
            Config.sync();
            ButtonTextures.reload();
            onConfigReload();
        }
    }
}
