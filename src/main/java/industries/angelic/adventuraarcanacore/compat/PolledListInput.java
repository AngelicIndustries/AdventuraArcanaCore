package industries.angelic.adventuraarcanacore.compat;

/** These screens also poll Mouse.next in drawScreen. The normal input loop often gets there first. */
public interface PolledListInput {

    int adventuraarcanacore$takeWheel();
}
