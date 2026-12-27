package industries.angelic.adventuraarcanacore.compat.fluxloading;

/** Size of the full screenshot when scaled uniformly to cover the loading screen. */
public final class ScreenshotFit {

    private final int sourceWidth;
    private final int sourceHeight;
    public int width;
    public int height;

    public ScreenshotFit(int sourceWidth, int sourceHeight) {
        this.sourceWidth = sourceWidth;
        this.sourceHeight = sourceHeight;
    }

    public void cover(int viewWidth, int viewHeight) {
        width = viewWidth;
        height = viewHeight;
        if (viewWidth <= 0 || viewHeight <= 0) return;
        double scale = Math.max((double) viewWidth / sourceWidth, (double) viewHeight / sourceHeight);
        width = (int) Math.round(sourceWidth * scale);
        height = (int) Math.round(sourceHeight * scale);
    }
}
