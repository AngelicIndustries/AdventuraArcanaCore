package industries.angelic.adventuraarcanacore.compat.fluxloading;

import static org.lwjgl.opengl.GL30C.*;
import static org.lwjgl.sdl.SDLVideo.*;

import java.io.IOException;
import java.util.concurrent.locks.LockSupport;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;

import org.lwjglx.opengl.Display;
import org.lwjglx.opengl.SharedDrawable;

import industries.angelic.adventuraarcanacore.AdventuraArcanaCore;
import industries.angelic.adventuraarcanacore.compat.loading.PreviewText;
import industries.angelic.adventuraarcanacore.compat.loading.WorldProgress;
import me.eigenraven.lwjgl3ify.api.Lwjgl3Aware;

/** Sample the actual menu skybox on the client. Only the immutable preview is read by the presentation thread. */
@Lwjgl3Aware
public final class PanoramaPreview implements Runnable {

    // Angelica redirects calls on LWJGL owners into the main context's global state cache.
    // Use the raw LWJGL entry points for this isolated context and its balanced framebuffer copies.
    @Lwjgl3Aware
    private static final class ContextGL extends org.lwjgl.opengl.GL30C {

        private ContextGL() {}
    }

    // A rolling 12 seconds of the menu's own skybox. Hardware trilinear filtering blends
    // consecutive samples, including across the last slice back to the first.
    private static final int FRAMES = 48;
    private static final int STEP = 250;
    private static PanoramaPreview current;
    private static volatile boolean disabled;

    private final long mainContext = SDL_GL_GetCurrentContext();
    private final long window = SDL_GL_GetCurrentWindow();
    private final int width, height, w, h;
    private final long period, origin;
    private final SharedDrawable context;
    private final long startNanos = System.nanoTime();
    private int texture, fbo, samples;
    private PreviewText overlay;
    private float scale = 1;
    private Thread thread;
    private volatile boolean finished;

    private PanoramaPreview(int width, int height, int limit, long origin) throws Exception {
        this.width = width;
        this.height = height;
        this.origin = origin;
        w = Math.max(1, width * 320 / Math.max(width, height));
        h = Math.max(1, height * 320 / Math.max(width, height));
        period = 1_000_000_000L / (limit > 0 ? Math.min(limit, 60) : 60);

        context = new SharedDrawable(Display.getDrawable());
    }

    public static void prepare(int width, int height, int limit, long origin) {
        if (disabled || current != null || width <= 0 || height <= 0) return;
        try {
            current = new PanoramaPreview(width, height, limit, origin);
            current.allocate();
        } catch (Exception | LinkageError e) {
            disabled = true;
            close();
            AdventuraArcanaCore.LOG.warn("Loading preview unavailable", e);
        }
    }

    private void allocate() {
        int old = ContextGL.glGetInteger(GL_TEXTURE_BINDING_3D);
        texture = ContextGL.glGenTextures();
        ContextGL.glBindTexture(GL_TEXTURE_3D, texture);
        ContextGL.glTexImage3D(GL_TEXTURE_3D, 0, GL_RGBA8, w, h, FRAMES, 0, GL_RGBA, GL_UNSIGNED_BYTE, 0L);
        ContextGL.glTexParameteri(GL_TEXTURE_3D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
        ContextGL.glTexParameteri(GL_TEXTURE_3D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
        ContextGL.glTexParameteri(GL_TEXTURE_3D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
        ContextGL.glTexParameteri(GL_TEXTURE_3D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
        ContextGL.glBindTexture(GL_TEXTURE_3D, old);
        fbo = ContextGL.glGenFramebuffers();
    }

    public static long nextSample(long now) {
        PanoramaPreview p = current;
        if (p == null || p.thread != null) return -1;
        long time = now - p.origin;
        // Spread the initial capture out instead of rendering the full sequence on the first frame.
        if (time < p.samples * 80L && p.samples < FRAMES) return -1;
        long offset = p.samples * (long) STEP - time;
        return offset > (FRAMES - 1) * STEP ? -1 : Math.max(0, offset);
    }

    public static void capture(int scene, int width, int height) {
        PanoramaPreview p = current;
        int read = ContextGL.glGetInteger(GL_READ_FRAMEBUFFER_BINDING);
        int draw = ContextGL.glGetInteger(GL_DRAW_FRAMEBUFFER_BINDING);
        try {
            ContextGL.glBindFramebuffer(GL_DRAW_FRAMEBUFFER, p.fbo);
            ContextGL
                .glFramebufferTextureLayer(GL_DRAW_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, p.texture, 0, p.samples % FRAMES);
            if (ContextGL.glCheckFramebufferStatus(GL_DRAW_FRAMEBUFFER) != GL_FRAMEBUFFER_COMPLETE) {
                disabled = true;
                close();
                return;
            }
            ContextGL.glBindFramebuffer(GL_READ_FRAMEBUFFER, scene);
            ContextGL.glBlitFramebuffer(0, 0, width, height, 0, 0, p.w, p.h, GL_COLOR_BUFFER_BIT, GL_LINEAR);
            p.samples++;
        } finally {
            ContextGL.glBindFramebuffer(GL_DRAW_FRAMEBUFFER, draw);
            ContextGL.glBindFramebuffer(GL_READ_FRAMEBUFFER, read);
        }
    }

    public static void play() {
        PanoramaPreview p = current;
        if (p == null || p.thread != null) return;
        if (p.samples < 2 || System.nanoTime() - p.startNanos >= (p.samples - 1L) * STEP * 1_000_000L) {
            close();
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.displayWidth != p.width || mc.displayHeight != p.height) {
            close();
            return;
        }
        if (WorldProgress.active()) {
            try {
                ScaledResolution size = new ScaledResolution(mc, p.width, p.height);
                p.overlay = new PreviewText(mc, size);
                p.scale = size.getScaleFactor() * p.overlay.scale;
            } catch (IOException e) {
                AdventuraArcanaCore.LOG.warn("Cannot read preview font", e);
            }
        }
        // EGL permits one current context per surface. Move the game context to the hidden
        // drawable first. It keeps its own shaders, state and framebuffer objects throughout.
        ContextGL.glFinish();
        if (!SDL_GL_MakeCurrent(p.context.getContext().sdlWindow, p.mainContext)) {
            AdventuraArcanaCore.LOG.warn("Loading preview unavailable: {}", org.lwjgl.sdl.SDLError.SDL_GetError());
            close();
            return;
        }
        p.thread = new Thread(p, "Loading panorama");
        p.thread.setDaemon(true);
        p.thread.start();
    }

    public static void beforePresent() {
        if (!presenting()) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (InitialTerrain.pending == null || !current.thread.isAlive()
            || mc.currentScreen != null
            || mc.displayWidth != current.width
            || mc.displayHeight != current.height) close();
    }

    public static boolean presenting() {
        return current != null && current.thread != null;
    }

    public static void close() {
        PanoramaPreview p = current;
        if (p == null) return;
        current = null;
        p.finished = true;
        boolean interrupted = false;
        if (p.thread != null) {
            LockSupport.unpark(p.thread);
            while (p.thread.isAlive()) {
                try {
                    p.thread.join();
                } catch (InterruptedException e) {
                    interrupted = true;
                }
            }
        }
        // The presenter has detached. Do not destroy the hidden surface until the main
        // context is current on the real window again.
        if (p.thread != null && !SDL_GL_MakeCurrent(p.window, p.mainContext)) {
            Display.makeCurrent();
            if (SDL_GL_GetCurrentWindow() != p.window) throw new IllegalStateException(
                "Could not restore the Minecraft window: " + org.lwjgl.sdl.SDLError.SDL_GetError());
        }
        ContextGL.glDeleteFramebuffers(p.fbo);
        ContextGL.glDeleteTextures(p.texture);
        p.context.destroy();
        if (interrupted) Thread.currentThread()
            .interrupt();
    }

    @Override
    public void run() {
        try {
            if (!SDL_GL_MakeCurrent(window, context.getContext().sdlContext))
                throw new IllegalStateException(org.lwjgl.sdl.SDLError.SDL_GetError());
            try {
                org.lwjgl.opengl.GL.createCapabilities();
                render();
            } finally {
                org.lwjgl.opengl.GL.setCapabilities(null);
                SDL_GL_MakeCurrent(window, 0);
            }
        } catch (Exception | LinkageError e) {
            disabled = true;
            AdventuraArcanaCore.LOG.warn("Cannot present the loading preview", e);
        }
    }

    private void render() {
        int program = ContextGL.glCreateProgram();
        int array = ContextGL.glGenVertexArrays();
        int hud = ContextGL.glGenTextures();
        try {
            shader(
                program,
                GL_VERTEX_SHADER,
                "#version 150\nout vec2 uv; void main(){uv=vec2((gl_VertexID<<1)&2,gl_VertexID&2);gl_Position=vec4(uv*2.-1.,0.,1.);}");
            shader(
                program,
                GL_FRAGMENT_SHADER,
                "#version 150\nin vec2 uv; uniform sampler3D frames; uniform sampler2D hud; uniform vec3 panel; uniform float t; out vec4 frag;"
                    + "void main(){frag=texture(frames,vec3(uv,t)); vec2 p=vec2(uv.x,1.-uv.y)*panel.xy-vec2(0.,panel.z);"
                    + "if(all(greaterThanEqual(p,vec2(0))) && all(lessThan(p,vec2(1)))){vec4 label=texture(hud,p);frag=mix(frag,label,label.a);}}");
            ContextGL.glLinkProgram(program);
            if (ContextGL.glGetProgrami(program, GL_LINK_STATUS) == 0)
                throw new IllegalStateException(ContextGL.glGetProgramInfoLog(program));
            ContextGL.glUseProgram(program);
            ContextGL.glBindVertexArray(array);
            ContextGL.glViewport(0, 0, width, height);
            ContextGL.glBindTexture(GL_TEXTURE_3D, texture);
            ContextGL.glActiveTexture(GL_TEXTURE1);
            ContextGL.glBindTexture(GL_TEXTURE_2D, hud);
            ContextGL.glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_NEAREST);
            ContextGL.glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_NEAREST);
            int hudWidth = overlay == null ? 1 : overlay.screenWidth;
            int hudHeight = overlay == null ? 1 : overlay.rows;
            int[] data = overlay == null ? new int[1] : overlay.pixels;
            ContextGL.glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA8, hudWidth, hudHeight, 0, GL_BGRA, GL_UNSIGNED_BYTE, data);
            ContextGL.glUniform1i(ContextGL.glGetUniformLocation(program, "hud"), 1);
            ContextGL.glUniform3f(
                ContextGL.glGetUniformLocation(program, "panel"),
                width / (scale * hudWidth),
                height / (scale * hudHeight),
                overlay == null ? 0 : (float) overlay.offset / hudHeight);
            long refreshed = 0;
            int position = ContextGL.glGetUniformLocation(program, "t");
            while (!finished) {
                long now = System.nanoTime();
                double frame = (now - startNanos) / (STEP * 1E6);
                if (frame >= samples - 1) break;
                if (overlay != null && now - refreshed >= 50_000_000L) {
                    overlay.draw();
                    ContextGL
                        .glTexSubImage2D(GL_TEXTURE_2D, 0, 0, 0, hudWidth, hudHeight, GL_BGRA, GL_UNSIGNED_BYTE, data);
                    refreshed = now;
                }
                ContextGL.glUniform1f(position, (float) ((frame + 0.5) / FRAMES));
                ContextGL.glDrawArrays(GL_TRIANGLES, 0, 3);
                if (!SDL_GL_SwapWindow(window)) throw new IllegalStateException(org.lwjgl.sdl.SDLError.SDL_GetError());
                LockSupport.parkNanos(period - (System.nanoTime() - now));
            }
        } finally {
            ContextGL.glUseProgram(0);
            ContextGL.glDeleteProgram(program);
            ContextGL.glDeleteVertexArrays(array);
            ContextGL.glDeleteTextures(hud);
        }
    }

    private static void shader(int program, int type, String source) {
        int shader = ContextGL.glCreateShader(type);
        try {
            ContextGL.glShaderSource(shader, source);
            ContextGL.glCompileShader(shader);
            if (ContextGL.glGetShaderi(shader, GL_COMPILE_STATUS) == 0)
                throw new IllegalStateException(ContextGL.glGetShaderInfoLog(shader));
            ContextGL.glAttachShader(program, shader);
        } finally {
            ContextGL.glDeleteShader(shader);
        }
    }
}
