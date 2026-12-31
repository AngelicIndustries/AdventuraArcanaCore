package industries.angelic.adventuraarcanacore.compat.biomic;

import java.lang.reflect.Method;

import net.minecraft.block.Block;

import cpw.mods.fml.common.Loader;
import industries.angelic.adventuraarcanacore.AdventuraArcanaCore;

/** Biomic API 3. Look it up once at registration while the published dependency still has API 2. */
public final class GeneratedBlocks {

    private static final Method REGISTER = hook();

    private GeneratedBlocks() {}

    private static Method hook() {
        if (!Loader.isModLoaded("biomic")) return null;
        try {
            return Class.forName("industries.angelic.biomic.api.BlockSubstitutes")
                .getMethod("registerGenerated", Block.class, int.class, Block.class, int.class);
        } catch (ClassNotFoundException | NoSuchMethodException oldVersion) {
            AdventuraArcanaCore.LOG.warn("Biomic API 3 is needed to replace generated block variants");
            return null;
        }
    }

    public static void register(Block from, int metadata, Block to, int targetMetadata) {
        if (REGISTER == null) return;
        try {
            REGISTER.invoke(null, from, metadata, to, targetMetadata);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Could not register a Biomic generation substitute", error);
        }
    }
}
