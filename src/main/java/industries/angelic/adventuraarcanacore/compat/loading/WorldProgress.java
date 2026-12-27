package industries.angelic.adventuraarcanacore.compat.loading;

import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import cpw.mods.fml.common.ProgressManager;

/** A snapshot can be read by the renderer without touching a world, a shader pipeline or its GL context. */
public final class WorldProgress {

    public enum Stage {

        START("Minecraft", "Starting the local server"),
        SPAWN("Minecraft", "Preparing spawn chunks"),
        MODS("Forge", "Starting server mods"),
        LOGIN("Minecraft", "Joining the world"),
        CLIENT("Minecraft", "Setting up the client world"),
        TERRAIN("Minecraft", "Drawing terrain"),
        DONE("Minecraft", "Entering the world");

        final String owner, label;

        Stage(String owner, String label) {
            this.owner = owner;
            this.label = label;
        }
    }

    public static final int STAGES = Stage.DONE.ordinal();
    public static final int SPAWN_CHUNKS = 25 * 25;
    private static volatile WorldProgress current;
    public final Stage stage;
    public final String task, owner;
    public final int completed, total;
    private final CompletableFuture<?>[] transforms;

    private WorldProgress(Stage stage, String task, String owner, int completed, int total,
        CompletableFuture<?>[] transforms) {
        this.stage = stage;
        this.task = task;
        this.owner = owner;
        this.completed = completed;
        this.total = total;
        this.transforms = transforms;
    }

    public static synchronized void start() {
        current = new WorldProgress(Stage.START, Stage.START.label, Stage.START.owner, 0, 0, null);
    }

    public static synchronized void stop() {
        current = null;
    }

    public static boolean active() {
        return current != null;
    }

    public static void stage(Stage stage) {
        task(stage, stage.label, 0);
    }

    public static void task(Stage stage, String text, int total) {
        task(stage, stage.owner, text, total);
    }

    public static synchronized void task(Stage stage, String owner, String text, int total) {
        if (current != null && stage.ordinal() >= current.stage.ordinal())
            current = new WorldProgress(stage, text, owner, 0, total, null);
    }

    public static synchronized void advance(Stage stage) {
        WorldProgress p = current;
        if (p != null && p.stage == stage && p.completed < p.total && p.transforms == null)
            current = new WorldProgress(stage, p.task, p.owner, p.completed + 1, p.total, null);
    }

    public static synchronized void transforms(Map<?, ?> jobs) {
        if (current == null || current.stage != Stage.CLIENT || jobs.isEmpty()) return;
        CompletableFuture<?>[] batch = new CompletableFuture<?>[jobs.size()];
        int i = 0;
        for (Object job : jobs.values()) {
            if (!(job instanceof CompletableFuture<?>)) return;
            batch[i++] = (CompletableFuture<?>) job;
        }
        current = new WorldProgress(Stage.CLIENT, "Transforming shaders", "Angelica", 0, batch.length, batch);
    }

    @SuppressWarnings("deprecation")
    public static WorldProgress snapshot() {
        WorldProgress p = current;
        if (p == null) return null;
        if (p.transforms != null) {
            int done = 0;
            for (CompletableFuture<?> job : p.transforms) if (job.isDone()) done++;
            if (done == p.total) return new WorldProgress(p.stage, "Building shader programs", p.owner, 0, 0, null);
            return new WorldProgress(p.stage, p.task, p.owner, done, p.total, null);
        }
        if (p.stage == Stage.START || p.stage == Stage.MODS || p.stage == Stage.LOGIN) {
            Iterator<ProgressManager.ProgressBar> bars = ProgressManager.barIterator();
            while (bars.hasNext()) {
                ProgressManager.ProgressBar bar = bars.next();
                WorldProgress event = p.forgeTask(bar.getTitle(), bar.getMessage(), bar.getStep(), bar.getSteps());
                if (event != null) return event;
            }
        }
        return p;
    }

    // Optional mod hooks can describe a long callback, but only Forge knows which mod is being dispatched.
    public static synchronized void serverTask(String mod, String action) {
        if (current != null && current.stage == Stage.MODS) task(Stage.MODS, mod, action, 0);
    }

    WorldProgress forgeTask(String event, String mod, int step, int steps) {
        if (steps <= 0) return null;
        String action = switch (event) {
            case "ServerAboutToStart" -> "Preparing server startup";
            case "ServerStarting" -> stage == Stage.MODS && owner.equals(mod) ? task : "Starting on the server";
            case "ServerStarted" -> "Finishing server startup";
            case "ModIdMapping" -> "Mapping registry IDs";
            default -> null;
        };
        if (action == null) return null;
        // Forge announces an item immediately before dispatching it.
        String name = mod == null || mod.isEmpty() ? "Forge" : mod;
        return new WorldProgress(stage, action, name, Math.max(0, step - 1), steps, null);
    }
}
