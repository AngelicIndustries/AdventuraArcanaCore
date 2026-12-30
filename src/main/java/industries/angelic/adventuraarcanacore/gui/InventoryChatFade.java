package industries.angelic.adventuraarcanacore.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.Tessellator;

import org.lwjgl.opengl.GL11;

/** Fade the whole chat layer, including backgrounds, player faces and emoji, in screen space. */
public final class InventoryChatFade {

    private static int texture;
    private static int textureWidth;
    private static int textureHeight;

    private InventoryChatFade() {}

    static int fadeWidth(int right) {
        return Math.min(36, right / 3);
    }

    public static void draw(Minecraft mc, GuiContainer screen, int right, Runnable chat) {
        ScaledResolution resolution = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight);
        int scale = resolution.getScaleFactor();
        float chatScale = mc.gameSettings.chatScale;
        int rows = InventoryChat.rowsBelowCards(mc, screen, chatScale, Integer.MAX_VALUE);
        int top = rows == Integer.MAX_VALUE ? 0 : Math.max(0, Math.round(screen.height - 28 - rows * 9.0F * chatScale));
        int clipHeight = Math.max(0, mc.displayHeight - top * scale);
        int width = fadeWidth(right);
        int left = right - width;
        GL11.glPushAttrib(GL11.GL_SCISSOR_BIT);
        try {
            if (width > 0) capture(left * scale, width * scale, mc.displayHeight);
            GL11.glEnable(GL11.GL_SCISSOR_TEST);
            GL11.glScissor(0, 0, right * scale, clipHeight);
            chat.run();
            if (width > 0) restoreGradient(left, right, resolution.getScaledHeight_double());
        } finally {
            GL11.glPopAttrib();
        }
    }

    // Keep only the narrow strip under the fade on the GPU. Reuse it until the window or GUI scale changes.
    private static void capture(int x, int width, int height) {
        int previous = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        try {
            if (texture == 0) texture = GL11.glGenTextures();
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
            if (width != textureWidth || height != textureHeight) {
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
                GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
                GL11.glCopyTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGB, x, 0, width, height, 0);
                textureWidth = width;
                textureHeight = height;
            } else {
                GL11.glCopyTexSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, x, 0, width, height);
            }
        } finally {
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, previous);
        }
    }

    private static void restoreGradient(int left, int right, double height) {
        GL11.glPushAttrib(
            GL11.GL_CURRENT_BIT | GL11.GL_ENABLE_BIT
                | GL11.GL_COLOR_BUFFER_BIT
                | GL11.GL_DEPTH_BUFFER_BIT
                | GL11.GL_LIGHTING_BIT
                | GL11.GL_TEXTURE_BIT);
        GL11.glPushMatrix();
        try {
            // Undo the Forge/Dashboard chat translation while retaining Minecraft's GUI projection.
            GL11.glLoadIdentity();
            GL11.glTranslatef(0, 0, -2000);
            GL11.glDisable(GL11.GL_ALPHA_TEST);
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glEnable(GL11.GL_TEXTURE_2D);
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
            GL11.glShadeModel(GL11.GL_SMOOTH);
            Tessellator t = Tessellator.instance;
            t.startDrawingQuads();
            t.setColorRGBA(255, 255, 255, 0);
            t.addVertexWithUV(left, 0, 0, 0, 1);
            t.addVertexWithUV(left, height, 0, 0, 0);
            t.setColorRGBA(255, 255, 255, 255);
            t.addVertexWithUV(right, height, 0, 1, 0);
            t.addVertexWithUV(right, 0, 0, 1, 1);
            t.draw();
        } finally {
            GL11.glPopMatrix();
            GL11.glPopAttrib();
        }
    }
}
