package industries.angelic.adventuraarcanacore.compat.fluxloading;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.concurrent.TimeUnit;

import org.junit.Test;

public class InitialTerrainTest {

    private final InitialTerrain terrain = new InitialTerrain();

    @Test
    public void emptyPassesDoNotStartTheFade() {
        assertFalse(terrain.ready(0, true, false));
        assertFalse(terrain.ready(1, false, true));
        assertTrue(terrain.ready(2, true, true));
    }

    @Test
    public void distantGeometryCannotReplaceLocalTerrain() {
        terrain.distantPass(true);
        assertFalse(terrain.ready(0, true, false));
        assertTrue(terrain.ready(1, true, true));
    }

    @Test
    public void activeDistantRendererCanCatchUp() {
        terrain.distantPass(false);
        assertFalse(terrain.ready(0, true, true));
        terrain.distantPass(true);
        assertTrue(terrain.ready(1, true, true));
    }

    @Test
    public void missingDistantDataGetsLimitedTimeAfterNearbyTerrain() {
        terrain.distantPass(false);
        assertFalse(terrain.ready(0, true, false));
        assertFalse(terrain.ready(TimeUnit.SECONDS.toNanos(2), true, true));
        assertFalse(terrain.ready(TimeUnit.MILLISECONDS.toNanos(3499), true, true));
        assertTrue(terrain.ready(TimeUnit.MILLISECONDS.toNanos(3500), true, true));
    }

    @Test
    public void emptyWorldOrMissingCallbackCannotBlockForever() {
        assertFalse(terrain.ready(0, false, false));
        assertTrue(terrain.ready(TimeUnit.SECONDS.toNanos(5), false, false));
    }

    @Test
    public void distantWaitDoesNotExtendTheOverallLimit() {
        terrain.distantPass(false);
        assertFalse(terrain.ready(0, true, false));
        assertFalse(terrain.ready(TimeUnit.SECONDS.toNanos(4), true, true));
        assertTrue(terrain.ready(TimeUnit.SECONDS.toNanos(5), true, true));
    }
}
