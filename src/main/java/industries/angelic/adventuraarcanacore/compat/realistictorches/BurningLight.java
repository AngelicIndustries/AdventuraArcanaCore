package industries.angelic.adventuraarcanacore.compat.realistictorches;

import net.minecraft.block.Block;

import industries.angelic.adventuraarcanacore.Config;

/** The three blocks the clock switches between, and their shared settings. */
public interface BurningLight {

    Block lit();

    Block smoldering();

    Block unlit();

    String id();

    Torches.Flame flame();

    default int burnout() {
        return Config.torchBurnout.getOrDefault(id(), 72000);
    }

    default boolean rain() {
        return Config.torchRain.getOrDefault(id(), flame() != Torches.Flame.SOUL && flame() != Torches.Flame.COLD);
    }

    default boolean goesOut() {
        return burnout() > 0 || rain();
    }

    default long smolderTicks() {
        return Math.max(1, burnout() / 10);
    }

    default long litTicks() {
        return burnout() - smolderTicks();
    }
}
