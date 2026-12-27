package industries.angelic.adventuraarcanacore.core;

public final class PanoramaSupport {

    private PanoramaSupport() {}

    public static boolean available() {
        ClassLoader loader = PanoramaSupport.class.getClassLoader();
        return loader.getResource("org/lwjgl/sdl/SDLVideo.class") != null
            && loader.getResource("org/lwjglx/opengl/SharedDrawable.class") != null;
    }
}
