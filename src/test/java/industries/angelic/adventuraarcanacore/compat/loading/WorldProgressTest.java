package industries.angelic.adventuraarcanacore.compat.loading;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import org.junit.After;
import org.junit.Test;

import industries.angelic.adventuraarcanacore.compat.loading.WorldProgress.Stage;

public class WorldProgressTest {

    @After
    public void cleanup() {
        WorldProgress.stop();
    }

    @Test
    public void ignoreUnrelatedTasksAfterLeaving() {
        WorldProgress.start();
        WorldProgress.stop();
        WorldProgress.stage(Stage.CLIENT);
        assertNull(WorldProgress.snapshot());
    }

    @Test
    public void spawnIsOnlyOneStage() {
        WorldProgress.start();
        WorldProgress.task(Stage.SPAWN, "Spawn", WorldProgress.SPAWN_CHUNKS);
        for (int i = 0; i < 630; i++) WorldProgress.advance(Stage.SPAWN);
        WorldProgress p = WorldProgress.snapshot();
        assertEquals(625, p.completed);
        assertEquals(Stage.SPAWN, p.stage);
        WorldProgress.stage(Stage.CLIENT);
        WorldProgress.stage(Stage.SPAWN);
        assertEquals(Stage.CLIENT, WorldProgress.snapshot().stage);
    }

    @Test
    public void specificActionBelongsOnlyToTheCurrentServerCallback() {
        WorldProgress.start();
        WorldProgress.stage(Stage.MODS);
        WorldProgress.serverTask("Just Another Spawner", "Loading biome spawn lists");
        WorldProgress progress = WorldProgress.snapshot();
        WorldProgress active = progress.forgeTask("ServerStarting", "Just Another Spawner", 196, 196);
        assertEquals("Just Another Spawner", active.owner);
        assertEquals("Loading biome spawn lists", active.task);
        assertEquals(195, active.completed);
        assertEquals(196, active.total);
        WorldProgress next = progress.forgeTask("ServerStarting", "Other Mod", 1, 2);
        assertEquals("Other Mod", next.owner);
        assertEquals("Starting on the server", next.task);
        assertEquals(0, next.completed);
        assertNull(progress.forgeTask("Unknown", "Other Mod", 1, 2));
    }

    @Test
    public void serverCallbacksCannotInterruptClientSetup() {
        WorldProgress.start();
        WorldProgress.task(Stage.CLIENT, "Angelica", "Mapping shader passes", 32);
        WorldProgress.serverTask("Just Another Spawner", "Saving spawn settings");
        WorldProgress.advance(Stage.CLIENT);
        WorldProgress p = WorldProgress.snapshot();
        assertEquals("Angelica", p.owner);
        assertEquals("Mapping shader passes", p.task);
        assertEquals(1, p.completed);
    }

    @Test
    public void countCompletedTransformsEvenOutOfOrder() {
        WorldProgress.start();
        WorldProgress.stage(Stage.CLIENT);
        Map<String, CompletableFuture<?>> jobs = new LinkedHashMap<>();
        CompletableFuture<Void> first = new CompletableFuture<>();
        jobs.put("first", first);
        jobs.put("second", CompletableFuture.completedFuture(null));
        WorldProgress.transforms(jobs);
        jobs.clear();
        assertEquals(1, WorldProgress.snapshot().completed);
        assertEquals(2, WorldProgress.snapshot().total);
        first.complete(null);
        assertEquals(0, WorldProgress.snapshot().total);
        assertEquals(Stage.CLIENT, WorldProgress.snapshot().stage);
    }

    @Test
    public void repeatedShaderBuildsNeverResetWorldProgress() {
        WorldProgress.start();
        WorldProgress.task(Stage.CLIENT, "Mapping", 200);
        WorldProgress.advance(Stage.CLIENT);
        WorldProgress.task(Stage.CLIENT, "Mapping", 200);
        assertEquals(0, WorldProgress.snapshot().completed);
        WorldProgress.stage(Stage.TERRAIN);
        WorldProgress.task(Stage.CLIENT, "Mapping", 200);
        assertEquals(Stage.TERRAIN, WorldProgress.snapshot().stage);
        WorldProgress.stage(Stage.DONE);
        assertEquals(WorldProgress.STAGES, WorldProgress.snapshot().stage.ordinal());
    }
}
