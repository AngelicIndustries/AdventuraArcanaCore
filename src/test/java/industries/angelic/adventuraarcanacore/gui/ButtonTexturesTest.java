package industries.angelic.adventuraarcanacore.gui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.awt.image.BufferedImage;

import org.junit.Test;

public class ButtonTexturesTest {

    @Test
    public void spruceAndHoney() {
        ButtonStyle style = ButtonStyle.DEFAULT;
        assertTrue(style.enabled);
        assertEquals("minecraft:textures/blocks/planks_spruce.png", style.texture);
        assertEquals(0xF5AB42, style.hoverColor);
        assertEquals(30, style.hoverOpacity);
        BufferedImage tile = new BufferedImage(16, 32, BufferedImage.TYPE_INT_ARGB);
        tile.setRGB(1, 1, 0xFF684E2F);
        tile.setRGB(1, 17, 0xFFFFFFFF);
        BufferedImage sheet = new BufferedImage(256, 256, BufferedImage.TYPE_BYTE_INDEXED);
        BufferedImage out = ButtonTextures.render(sheet, tile, style);
        assertEquals(0xFF684E2F, out.getRGB(2, 68));
        assertEquals(0xFF684E2F, out.getRGB(18, 68));
        assertEquals(0xFF936A35, out.getRGB(2, 88));
        assertTrue((out.getRGB(2, 48) & 255) < 0x2F);
        assertEquals(0xFF0B0B0B, out.getRGB(199, 66));
        assertEquals(sheet.getRGB(200, 66), out.getRGB(200, 66));
        assertEquals(sheet.getRGB(10, 10), out.getRGB(10, 10));
    }

    @Test
    public void preservesGlobeAndScalesButtonRegions() {
        BufferedImage sheet = new BufferedImage(512, 512, BufferedImage.TYPE_INT_ARGB);
        sheet.setRGB(20, 232, 0xFFAABBCC);
        BufferedImage tile = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        tile.setRGB(0, 0, 0xFF112233);
        BufferedImage out = ButtonTextures.render(sheet, tile, new ButtonStyle(true, "", "46BE99", 100));
        assertEquals(0xFFAABBCC, out.getRGB(20, 232));
        assertEquals(0xFF112233, out.getRGB(5, 232));
        assertEquals(0xFF46BE99, out.getRGB(5, 272));
        assertEquals(0, out.getRGB(5, 292));
        assertEquals(0, out.getRGB(41, 272));
        assertEquals(0, sheet.getRGB(5, 232));
        assertEquals(
            0xFF112233,
            ButtonTextures.render(sheet, tile, new ButtonStyle(true, "", "#FFFFFF", 0))
                .getRGB(5, 272));
    }

    @Test
    public void invalidSettings() {
        assertEquals(0xF5AB42, new ButtonStyle(true, "", "bad", -1).hoverColor);
        assertEquals(0, new ButtonStyle(true, "", "#112233", -1).hoverOpacity);
        assertEquals(100, new ButtonStyle(true, "", "#112233", 150).hoverOpacity);
    }
}
