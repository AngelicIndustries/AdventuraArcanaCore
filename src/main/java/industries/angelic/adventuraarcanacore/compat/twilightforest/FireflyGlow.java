package industries.angelic.adventuraarcanacore.compat.twilightforest;

import java.util.ArrayList;
import java.util.List;

import net.irisshaders.iris.api.v0.IrisApi;
import net.minecraft.client.renderer.Tessellator;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.common.MinecraftForge;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

import com.gtnewhorizons.angelica.config.AngelicaConfig;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import twilightforest.tileentity.TileEntityTFFirefly;

/** Collect just the glows that Twilight Forest renders. Draw them together after water, outside entity batching. */
public final class FireflyGlow {

    private static final List<Glow> LIGHTS = new ArrayList<>();
    private static boolean enabled;

    private FireflyGlow() {}

    public static void register() {
        FireflyGlow renderer = new FireflyGlow();
        MinecraftForge.EVENT_BUS.register(renderer);
        FMLCommonHandler.instance()
            .bus()
            .register(renderer);
        enabled = true;
    }

    private static boolean active() {
        return enabled && AngelicaConfig.enableIris
            && IrisApi.getInstance()
                .isShaderPackInUse()
            && FireflyShader.available();
    }

    /** Center the light over the yellow pixels on the back, just clear of the model. */
    public static boolean placed(TileEntityTFFirefly tile, double x, double y, double z) {
        if (!active()) return false;
        if (!IrisApi.getInstance()
            .isRenderingShadowPass()) {
            LIGHTS.add(onBody(x + 0.5, y + 0.5, z + 0.5, tile.getBlockMetadata(), tile.currentYaw, tile.glowIntensity));
        }
        return true;
    }

    static Glow onBody(double x, double y, double z, int facing, float yaw, float brightness) {
        double angle = Math.toRadians(yaw);
        double tail = 2.75 / 16, down = 5.85 / 16;
        double side = Math.sin(angle) * tail, back = Math.cos(angle) * tail;
        // Apply the same yaw and mounting rotations as TileEntityTFFireflyRenderer.
        float pulse = Math.min(1, Math.max(0, brightness));
        float radius = 0.30F + 0.14F * pulse, intensity = 0.36F + 0.64F * pulse;
        return switch (facing) {
            case 1 -> new Glow(x - down, y - back, z - side, radius, intensity);
            case 2 -> new Glow(x + down, y - back, z + side, radius, intensity);
            case 3 -> new Glow(x + side, y - back, z - down, radius, intensity);
            case 4 -> new Glow(x - side, y - back, z + down, radius, intensity);
            case 6 -> new Glow(x + side, y + down, z - back, radius, intensity);
            default -> new Glow(x + side, y - down, z + back, radius, intensity);
        };
    }

    /** Both ambient fireflies and the short flashes by jars use RenderTFTinyFirefly's half-block offset. */
    public static boolean flying(double x, double y, double z, float brightness, float size) {
        if (!active()) return false;
        if (brightness > 0 && !IrisApi.getInstance()
            .isRenderingShadowPass()) LIGHTS.add(new Glow(x, y + 0.5, z, 0.32F * size, Math.min(1, brightness)));
        return true;
    }

    @SubscribeEvent
    public void onFrame(TickEvent.RenderTickEvent event) {
        // A canceled render may never have reached RenderWorldLastEvent.
        if (event.phase == TickEvent.Phase.START) LIGHTS.clear();
    }

    @SubscribeEvent
    public void draw(RenderWorldLastEvent event) {
        if (LIGHTS.isEmpty()) return;
        int previous = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
        GL11.glPushAttrib(
            GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_CURRENT_BIT);
        try {
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glDepthMask(false);
            GL11.glDisable(GL11.GL_ALPHA_TEST);
            GL11.glDisable(GL11.GL_CULL_FACE);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE);
            GL11.glColorMask(true, true, true, false);
            FireflyShader.bind();
            Tessellator tess = Tessellator.instance;
            tess.startDrawingQuads();
            for (Glow light : LIGHTS) light.emit(tess);
            tess.draw();
        } finally {
            GL11.glPopAttrib();
            GL20.glUseProgram(previous);
            LIGHTS.clear();
        }
    }

    static final class Glow {

        final double x, y, z;
        final float radius, intensity;

        Glow(double x, double y, double z, float radius, float intensity) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.radius = radius;
            this.intensity = intensity;
        }

        // The vertex shader expands each center into a camera-facing quad, in view space.
        void emit(Tessellator tess) {
            tess.setColorRGBA_F(radius, intensity, 0, 1);
            tess.addVertexWithUV(x, y, z, 0, 0);
            tess.addVertexWithUV(x, y, z, 1, 0);
            tess.addVertexWithUV(x, y, z, 1, 1);
            tess.addVertexWithUV(x, y, z, 0, 1);
        }
    }
}
