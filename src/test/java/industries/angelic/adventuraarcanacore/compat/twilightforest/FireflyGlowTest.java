package industries.angelic.adventuraarcanacore.compat.twilightforest;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class FireflyGlowTest {

    @Test
    public void lightFollowsTheTailOnAllSixFaces() {
        double lift = 5.85 / 16, tail = 2.75 / 16;
        check(1, 0, -lift, -tail, 0);
        check(2, 0, lift, -tail, 0);
        check(3, 0, 0, -tail, -lift);
        check(4, 0, 0, -tail, lift);
        check(5, 0, 0, -lift, tail);
        check(6, 0, 0, lift, -tail);
    }

    @Test
    public void yawTurnsAroundTheMountingNormal() {
        double lift = 5.85 / 16, tail = 2.75 / 16;
        check(1, 90, -lift, 0, -tail);
        check(2, 90, lift, 0, tail);
        check(3, 90, tail, 0, -lift);
        check(4, 90, -tail, 0, lift);
        check(5, 90, tail, -lift, 0);
        check(6, 90, tail, lift, 0);
    }

    private static void check(int face, float yaw, double dx, double dy, double dz) {
        FireflyGlow.Glow glow = FireflyGlow.onBody(-2, 3, 7, face, yaw, 1);
        assertEquals(-2 + dx, glow.x, 1e-6);
        assertEquals(3 + dy, glow.y, 1e-6);
        assertEquals(7 + dz, glow.z, 1e-6);
    }

    @Test
    public void pulseStaysInRangeWhenTheTileStepsPastEitherEnd() {
        FireflyGlow.Glow dim = FireflyGlow.onBody(0, 0, 0, 5, 0, -0.05F);
        FireflyGlow.Glow peak = FireflyGlow.onBody(0, 0, 0, 5, 0, 1.05F);
        assertTrue(dim.intensity > 0 && dim.intensity < peak.intensity);
        assertEquals(1, peak.intensity, 1e-6);
        assertTrue(dim.radius < peak.radius);
    }
}
