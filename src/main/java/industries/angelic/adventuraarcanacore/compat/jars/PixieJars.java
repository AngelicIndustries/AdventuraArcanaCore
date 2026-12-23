package industries.angelic.adventuraarcanacore.compat.jars;

import java.lang.reflect.Method;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.event.FMLInterModComms;
import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.adventuraarcanacore.AdventuraArcanaCore;
import industries.angelic.adventuraarcanacore.core.PatchSwitches;
import industries.angelic.adventuraarcanacore.util.RemovedSpawns;

/**
 * Critter jars that act alike. Biomes O' Plenty's pixie jar can be set down (pixieJarPlacing). Sneak-using it, or
 * Twilight Forest's firefly jar (fireflyJarRelease), lets the critter out, uncorked. BOP is reached by reflection;
 * Twilight Forest is a compile dependency.
 */
public final class PixieJars {

    /** BOP's filled jar is jarFilled; meta 2 holds a pixie. */
    static final int PIXIE_META = 2;
    static final String UNCORK = AdventuraArcanaCore.MODID + ":block.jar.uncork";
    /**
     * Biomes O' Plenty's own pixie sound, by reference (its license allows no altered copy), muffled by the glass at
     * play time with Sound Physics.
     */
    static final String PIXIE_SOUND = AdventuraArcanaCore.MODID + ":block.jar.pixie";

    public static BlockPixieJar pixieJar;
    private static Item bopJarFilled;
    private static final String REWIND = "mobrewindiceandfire";
    private static final String EYES = "eyesintheshadows";
    static Item sharedEmpty;
    static Item eyeEmpty;
    private static boolean fireflies;
    static boolean preferRewind;
    static Block rewindJar;
    static int rewindRenderId = -1;

    static EntityLivingBase rewindPixie(World world, int variant) {
        if (!(EntityList.createEntityByName(REWIND + ".pixie", world) instanceof EntityLivingBase pixie)) return null;
        NBTTagCompound tag = new NBTTagCompound();
        pixie.writeEntityToNBT(tag);
        tag.setInteger("Variant", variant);
        pixie.readEntityFromNBT(tag);
        return pixie;
    }

    private PixieJars() {}

    public static void preInit() {
        boolean pixies = Loader.isModLoaded("BiomesOPlenty") && PatchSwitches.enabled("pixieJarPlacing");

        if (pixies) {
            pixieJar = new BlockPixieJar();
            GameRegistry.registerBlock(pixieJar, (Class<? extends ItemBlock>) null, "pixie_jar");
            GameRegistry.registerTileEntity(TilePixieJar.class, AdventuraArcanaCore.MODID + ":pixie_jar");
        }
    }

    private static boolean rewindEnabled(Block jar, String method) {
        try {
            return (boolean) jar.getClass()
                .getMethod(method)
                .invoke(jar);
        } catch (NoSuchMethodException olderVersion) {
            return true;
        } catch (ReflectiveOperationException | LinkageError e) {
            AdventuraArcanaCore.LOG.warn("Could not check Ice and Fire's " + method, e);
            return false;
        }
    }

    public static void init() {
        Block jar = Loader.isModLoaded(REWIND) ? GameRegistry.findBlock(REWIND, "pixie_jar") : null;
        if (jar != null && rewindEnabled(jar, "pixiesEnabled")) {
            if (PatchSwitches.enabled("iceAndFirePixieJars") && rewindEnabled(jar, "critterJarsEnabled")) {
                rewindJar = jar;
                NBTTagCompound style = new NBTTagCompound();
                style.setInteger("renderId", rewindRenderId);
                FMLInterModComms.sendMessage(REWIND, "critterJar", style);
            }
            if (Loader.isModLoaded("BiomesOPlenty") && PatchSwitches.enabled("preferIceAndFirePixies")) {
                preferRewind = true;
                RemovedSpawns.apply(new String[] { "BiomesOPlenty.Pixie" });
                MinecraftForge.EVENT_BUS.register(new DisableBopPixies());
            }
        }
        if (Loader.isModLoaded("BiomesOPlenty") && PatchSwitches.enabled("sharedCritterJar")) {
            sharedEmpty = GameRegistry.findItem("BiomesOPlenty", "jarEmpty");
            if (sharedEmpty != null) {
                eyeEmpty = GameRegistry.findItem(EYES, "empty_jar");
                if (eyeEmpty != null)
                    FMLInterModComms.sendMessage(EYES, "sharedCritterJar", new ItemStack(sharedEmpty));
                if (rewindJar != null)
                    FMLInterModComms.sendMessage(REWIND, "sharedCritterJar", new ItemStack(sharedEmpty));
            }
        }
        fireflies = Loader.isModLoaded("TwilightForest") && PatchSwitches.enabled("fireflyJarRelease");
        if (pixieJar != null || fireflies || rewindJar != null || preferRewind || eyeEmpty != null)
            MinecraftForge.EVENT_BUS.register(new JarReleases(pixieJar != null, fireflies));
        if (pixieJar == null || !Loader.isModLoaded("supernova")) return;
        try {
            Method register = Class.forName("com.mitchej123.supernova.api.LightColorRegistry")
                .getMethod("register", Block.class, int.class, int.class, int.class);
            // At the jar's light (8): Supernova only scales a color up to a block's light, never down
            register.invoke(null, pixieJar, 8, 4, 7);
        } catch (ReflectiveOperationException | LinkageError e) {
            AdventuraArcanaCore.LOG.warn("Couldn't color the pixie jar's light with Supernova", e);
        }
    }

    /** Keep both crafting patterns and the old empty items. Never convert filled jars. */
    public static void registerRecipes() {
        if (sharedEmpty == null) return;
        List<IRecipe> recipes = CraftingManager.getInstance()
            .getRecipeList();
        if (eyeEmpty != null) {
            if (recipes.removeIf(recipe -> recipe instanceof ShapelessOreRecipe && emptyRecipe(recipe, eyeEmpty)))
                GameRegistry.addRecipe(new ShapelessOreRecipe(sharedEmpty, Items.glass_bottle, "slabWood"));
            GameRegistry.addShapelessRecipe(new ItemStack(sharedEmpty), new ItemStack(eyeEmpty));
        }
        if (rewindJar != null) {
            Item empty = Item.getItemFromBlock(rewindJar);
            if (recipes.removeIf(recipe -> recipe instanceof ShapedOreRecipe && emptyRecipe(recipe, empty)))
                GameRegistry.addRecipe(
                    new ShapedOreRecipe(
                        new ItemStack(sharedEmpty),
                        "GPG",
                        "G G",
                        "GGG",
                        'G',
                        Blocks.glass,
                        'P',
                        "plankWood"));
            GameRegistry.addShapelessRecipe(new ItemStack(sharedEmpty), new ItemStack(empty, 1, 0));
        }
        if (fireflies) FireflyJars.replaceBottle(recipes, sharedEmpty);
    }

    private static boolean emptyRecipe(IRecipe recipe, Item empty) {
        ItemStack out = recipe.getRecipeOutput();
        return out != null && out.getItem() == empty && out.getItemDamage() == 0;
    }

    /** Muffles the pixie in a jar with Sound Physics, as heard through the glass. Client only. */
    public static void muffleSound() {
        try {
            Class.forName("com.sonicether.soundphysics.SoundPhysics")
                .getMethod("muffleSound", String.class, float.class)
                .invoke(null, PIXIE_SOUND, 0.9F);
        } catch (ReflectiveOperationException | LinkageError e) {
            AdventuraArcanaCore.LOG.warn("Couldn't muffle pixie jars with Sound Physics", e);
        }
    }

    /** BOP's filled jar item, looked up once it exists. */
    public static Item bopJarFilled() {
        if (bopJarFilled == null) bopJarFilled = GameRegistry.findItem("BiomesOPlenty", "jarFilled");
        return bopJarFilled;
    }

    /** A BOP jar with a pixie in it, or null without BOP. */
    static ItemStack filledJar() {
        Item jar = bopJarFilled();
        return jar == null ? null : new ItemStack(jar, 1, PIXIE_META);
    }

    /**
     * A pixie's sparkle trail, through BOP's proxy. Its spawnParticle compares the name with ==, which works because
     * string literals are interned across the whole game.
     */
    static void trail(double x, double y, double z) {
        try {
            Object proxy = Class.forName("biomesoplenty.BiomesOPlenty")
                .getField("proxy")
                .get(null);
            proxy.getClass()
                .getMethod("spawnParticle", String.class, double.class, double.class, double.class, Object[].class)
                .invoke(proxy, "pixietrail", x, y, z, new Object[0]);
        } catch (ReflectiveOperationException | LinkageError ignored) {
            // No sparkle then
        }
    }
}
