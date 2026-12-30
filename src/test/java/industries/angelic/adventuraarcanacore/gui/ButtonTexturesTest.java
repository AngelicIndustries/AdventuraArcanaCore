package industries.angelic.adventuraarcanacore.gui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.awt.image.BufferedImage;

import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.config.Configuration;

import org.junit.Test;

public class ButtonTexturesTest {

    @Test
    public void disabledNeiColorsFollowButtonSettings() {
        for (String key : new String[] { "enabled", "nei", "neiDisabledContrast" }) {
            Configuration config = new Configuration();
            assertTrue(
                ButtonStyle.read(config)
                    .improveNeiContrast());
            config.get("buttons", key, true)
                .set(false);
            assertFalse(
                ButtonStyle.read(config)
                    .improveNeiContrast());
        }
    }

    @Test
    public void spruceAndHoney() {
        ButtonStyle style = ButtonStyle.DEFAULT;
        assertTrue(style.enabled);
        assertTrue(style.stoneWaystoneEntries);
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
    public void customIconArtworkAndRowPreference() {
        BufferedImage custom = new BufferedImage(32, 16, BufferedImage.TYPE_INT_ARGB);
        custom.setRGB(3, 5, 0xFF44CCFF);
        BufferedImage tile = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        BufferedImage result = ButtonTextures.icons(custom, tile, ButtonStyle.DEFAULT, false);
        assertEquals(0xFF44CCFF, result.getRGB(3, 5));
        assertEquals(0, result.getRGB(23, 12));
        Configuration config = new Configuration();
        config.get("buttons", "stoneWaystoneEntries", true)
            .set(false);
        ButtonStyle style = ButtonStyle.read(config);
        assertTrue(style.enabled);
        assertFalse(style.stoneWaystoneEntries);
    }

    @Test
    public void leaveResourcePackButtonFacesAndOtherSpritesAlone() {
        BufferedImage sheet = new BufferedImage(256, 256, BufferedImage.TYPE_INT_ARGB);
        BufferedImage tile = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        tile.setRGB(0, 0, 0xFF123456);
        for (int y : new int[] { 4, 24, 44, 64 }) sheet.setRGB(10, y, 0xFFCCCCCC);
        BufferedImage styled = ButtonTextures.modButtons(
            new ResourceLocation("serverutilities:textures/gui/widgets.png"),
            sheet,
            tile,
            ButtonStyle.DEFAULT);
        for (int y : new int[] { 4, 24, 44, 64 }) assertEquals(0xFFCCCCCC, styled.getRGB(10, y));
        sheet.setRGB(201, 47, 0xFF123456);
        assertEquals(
            0xFF123456,
            ButtonTextures.cookingButtons(sheet, tile, ButtonStyle.DEFAULT)
                .getRGB(201, 47));
        BufferedImage nei = sheet.getSubimage(0, 0, 24, 96);
        ResourceLocation keyNei = new ResourceLocation("nei:textures/gui/widgets/button.png");
        assertEquals(
            0xFFCCCCCC,
            ButtonTextures.modButtons(keyNei, nei, tile, ButtonStyle.DEFAULT)
                .getRGB(10, 4));
        BufferedImage catalogue = sheet.getSubimage(0, 0, 200, 20);
        for (String suffix : new String[] { "", "_highlighted", "_disabled" }) {
            ResourceLocation key = new ResourceLocation(
                "catalogue:textures/gui/sprites/widget/button" + suffix + ".png");
            assertEquals(
                0xFFCCCCCC,
                ButtonTextures.modButtons(key, catalogue, tile, ButtonStyle.DEFAULT)
                    .getRGB(10, 4));
        }
    }

    @Test
    public void modButtonSettingsAreIndependent() {
        Configuration config = new Configuration();
        assertTrue(ButtonStyle.read(config).catalogue);
        assertTrue(ButtonStyle.read(config).serverUtilities);
        assertTrue(ButtonStyle.read(config).nei);
        config.get("buttons", "nei", true)
            .set(false);
        assertFalse(ButtonStyle.read(config).nei);
        assertTrue(ButtonStyle.read(config).cookingForBlockheads);
        config.get("buttons", "serverUtilities", true)
            .set(false);
        ButtonStyle style = ButtonStyle.read(config);
        assertTrue(style.catalogue);
        assertFalse(style.serverUtilities);
        assertTrue(style.cookingForBlockheads);
        config.get("buttons", "cookingForBlockheads", true)
            .set(false);
        assertFalse(ButtonStyle.read(config).cookingForBlockheads);
        assertTrue(style.enabled);
    }

    @Test
    public void invalidSettings() {
        assertEquals(0xF5AB42, new ButtonStyle(true, "", "bad", -1).hoverColor);
        assertEquals(0, new ButtonStyle(true, "", "#112233", -1).hoverOpacity);
        assertEquals(100, new ButtonStyle(true, "", "#112233", 150).hoverOpacity);
    }
}
