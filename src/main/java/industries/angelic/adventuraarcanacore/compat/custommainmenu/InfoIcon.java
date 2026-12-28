package industries.angelic.adventuraarcanacore.compat.custommainmenu;

import net.minecraft.client.renderer.Tessellator;

import org.lwjgl.opengl.GL11;

/** A white i on a blue disc with a stepped rim like the language button. */
public final class InfoIcon {

    private InfoIcon() {}

    public static void draw(int centerX, int centerY) {
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        Tessellator tess = Tessellator.instance;
        tess.startDrawingQuads();
        disc(tess, centerX, centerY, 7, 0xF7F7FF);
        disc(tess, centerX, centerY, 6, 0x252534);
        disc(tess, centerX, centerY, 5, 0x244BBB);
        tess.setColorOpaque_I(0x5885EB);
        bar(tess, centerX - 3, centerY - 4, 6, 1);
        bar(tess, centerX - 4, centerY - 3, 2, 2);
        tess.setColorOpaque_I(0xFFFFFF);
        bar(tess, centerX - 1, centerY - 4, 2, 2);
        bar(tess, centerX - 2, centerY - 1, 3, 1);
        bar(tess, centerX - 1, centerY, 2, 3);
        bar(tess, centerX - 2, centerY + 3, 4, 1);
        tess.draw();
        GL11.glEnable(GL11.GL_TEXTURE_2D);
    }

    private static void disc(Tessellator tess, int x, int y, int radius, int color) {
        tess.setColorOpaque_I(color);
        int size = 2 * radius;
        bar(tess, x - radius + 2, y - radius, size - 4, size);
        bar(tess, x - radius + 1, y - radius + 1, size - 2, size - 2);
        bar(tess, x - radius, y - radius + 2, size, size - 4);
    }

    private static void bar(Tessellator tess, int x, int y, int width, int height) {
        tess.addVertex(x, y + height, 0);
        tess.addVertex(x + width, y + height, 0);
        tess.addVertex(x + width, y, 0);
        tess.addVertex(x, y, 0);
    }
}
