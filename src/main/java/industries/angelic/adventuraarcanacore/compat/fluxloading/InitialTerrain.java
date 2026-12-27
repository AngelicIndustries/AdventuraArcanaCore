package industries.angelic.adventuraarcanacore.compat.fluxloading;

import java.util.concurrent.TimeUnit;

/** One world entry on the client render thread. Time starts at the first in-world HUD frame. */
public final class InitialTerrain {

    public static InitialTerrain pending;

    private static final long MAX_WAIT = TimeUnit.SECONDS.toNanos(5);
    private static final long DISTANT_WAIT = TimeUnit.MILLISECONDS.toNanos(1500);

    private long firstFrame;
    private long firstTerrain;
    private boolean started;
    private boolean nearby;
    private boolean distantPass;
    private boolean distantTerrain;

    public boolean waitingForDistantTerrain() {
        return nearby && distantPass && !distantTerrain;
    }

    public void distantPass(boolean populated) {
        distantPass = true;
        distantTerrain |= populated;
    }

    public boolean ready(long now, boolean chunksCounted, boolean visible) {
        if (!started) {
            firstFrame = now;
            started = true;
        }
        if (now - firstFrame >= MAX_WAIT) return true;
        if (!chunksCounted || !visible) return false;
        if (!nearby) {
            firstTerrain = now;
            nearby = true;
        }
        return !distantPass || distantTerrain || now - firstTerrain >= DISTANT_WAIT;
    }
}
