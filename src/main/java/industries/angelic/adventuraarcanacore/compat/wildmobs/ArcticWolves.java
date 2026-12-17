package industries.angelic.adventuraarcanacore.compat.wildmobs;

import net.minecraft.util.ResourceLocation;

import cpw.mods.fml.common.Loader;

/**
 * Vanilla wolves born in snowy biomes wear Wild Mobs' arctic coat, as Wild Mobs' own wolves did, so the pack can leave
 * wolves to vanilla.
 */
public final class ArcticWolves {

    /**
     * The wolf's DataWatcher slot for its coat. Vanilla's go up to 20, and Wild Mobs' wolf, Twilight Forest's winter
     * wolf and Uralte Zauber's spirit wolf all take 21.
     */
    public static final int WATCHER = 23;
    public static final String NBT = "AdventuraArcanaArctic";
    public static final ResourceLocation TEXTURE = new ResourceLocation(
        "wildmobsmod",
        "textures/entity/wolf/wolf_arctic.png");
    /** The coat is Wild Mobs' texture, so without Wild Mobs wolves look as vanilla's. */
    public static final boolean TEXTURE_PRESENT = Loader.isModLoaded("wildmobsmod");

    private ArcticWolves() {}

    /** Implemented on EntityWolf by MixinWolfArcticCoat. */
    public interface Coat {

        boolean adventuraarcanacore$isArctic();
    }
}
