package industries.angelic.adventuraarcanacore.wood.antiquities;

import static org.junit.Assert.assertEquals;

import java.awt.image.BufferedImage;

import org.junit.Test;

public class FurniturePaintTest {

    @Test
    public void changesOnlyWoodAndPreservesHardwareGlassAndAlpha() {
        BufferedImage oak = row(0xFFA6824D, 0xFF534126, 0x99665544, 0x00737373, 0xFF888888);
        BufferedImage spruce = row(0xFF422212, 0xFF221109, 0x99665544, 0x00AAAAAA, 0xFF888888);
        FurniturePaint.apply(oak, spruce, row(0xFF406080));
        assertEquals(0xFF406080, oak.getRGB(0, 0));
        assertEquals(0xFF1F2F3F, oak.getRGB(1, 0));
        assertEquals(0x99665544, oak.getRGB(2, 0));
        assertEquals(0x00737373, oak.getRGB(3, 0));
        assertEquals(0xFF888888, oak.getRGB(4, 0));
    }

    @Test
    public void doesNotMixMismatchedResourcePackSheets() {
        BufferedImage oak = row(0xFFA6824D);
        FurniturePaint.apply(oak, row(0xFF422212, 0xFF221109), row(0xFF406080));
        assertEquals(0xFFA6824D, oak.getRGB(0, 0));
    }

    private static BufferedImage row(int... pixels) {
        BufferedImage result = new BufferedImage(pixels.length, 1, BufferedImage.TYPE_INT_ARGB);
        result.setRGB(0, 0, pixels.length, 1, pixels, 0, pixels.length);
        return result;
    }
}
