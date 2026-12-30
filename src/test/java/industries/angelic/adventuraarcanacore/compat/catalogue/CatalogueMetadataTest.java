package industries.angelic.adventuraarcanacore.compat.catalogue;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import javax.imageio.ImageIO;

import org.junit.Test;

public class CatalogueMetadataTest {

    @Test
    public void keepUsableLinksAndRepairOldMetadata() {
        String custom = "https://example.org/project?tab=home";
        assertEquals(custom, CatalogueMetadata.link("biomic", "website", custom));
        assertEquals(custom, CatalogueMetadata.link("biomic", "website", "\u00a77" + custom + "\u00a7r"));
        assertEquals(custom, CatalogueMetadata.link("biomic", "website", custom.substring(8)));
        assertEquals("https://github.com/AngelicIndustries/Biomic", CatalogueMetadata.link("biomic", "website", " "));
        assertEquals(
            "https://github.com/AngelicIndustries/Biomic/issues",
            CatalogueMetadata.link("biomic", "issues", "See readme"));
        assertNull(CatalogueMetadata.link("unknown", "issues", null));
        assertNull(CatalogueMetadata.get("unknown", "license"));
    }

    @Test
    public void overrideOnlyKnownBrokenFields() {
        assertEquals("1.0.2", CatalogueMetadata.version("salutation", "${version}", "1.0.0"));
        assertEquals("1.0.3", CatalogueMetadata.version("salutation", "1.0.3", "1.0.3"));
        assertEquals("All Rights Reserved", CatalogueMetadata.get("harvestcraft", "license"));
        assertEquals(
            "https://web.archive.org/web/20180427172405/http://10paksmods.net/",
            CatalogueMetadata.link("plantmegapack", "website", "http://10paksmods.net"));
        assertEquals("https://example.org", CatalogueMetadata.link("plantmegapack", "website", "https://example.org"));
    }

    @Test
    public void letterboxOnlyTheListIcon() {
        BufferedImage banner = new BufferedImage(128, 64, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 64; y++) {
            for (int x = 0; x < 128; x++) banner.setRGB(x, y, 0xffabcd12);
        }
        assertTrue(banner == CatalogueImages.fit(banner, false));
        BufferedImage icon = CatalogueImages.fit(banner, true);
        assertEquals(64, icon.getWidth());
        assertEquals(64, icon.getHeight());
        assertEquals(0, icon.getRGB(32, 15));
        assertEquals(0xffabcd12, icon.getRGB(0, 16));
        assertEquals(0xffabcd12, icon.getRGB(63, 47));
        assertEquals(0, icon.getRGB(32, 48));
    }

    @Test
    public void metadataUsesKnownFieldsAndUnambiguousModIds() throws IOException {
        Set<String> used = new HashSet<>();
        Set<String> images = new HashSet<>();
        Set<String> keys = new HashSet<>(
            Arrays.asList("license", "website", "issues", "icon", "logo", "imageIcon", "version"));
        for (String file : CatalogueMetadata.FILES) {
            Map<String, Map<String, String>> entries = CatalogueMetadata.read(file);
            assertFalse(file, entries.isEmpty());
            for (Map.Entry<String, Map<String, String>> mod : entries.entrySet()) {
                String id = mod.getKey();
                assertFalse(
                    id.trim()
                        .isEmpty());
                assertFalse(
                    id,
                    mod.getValue()
                        .isEmpty());
                for (Map.Entry<String, String> field : mod.getValue()
                    .entrySet()) {
                    String key = field.getKey();
                    String value = field.getValue();
                    String label = id + "/" + key;
                    assertTrue(label, used.add(label));
                    assertTrue(label, keys.contains(key));
                    assertFalse(
                        label,
                        value.trim()
                            .isEmpty());
                    assertEquals(label, value, CatalogueMetadata.get(id, key));
                    if ("website".equals(key) || "issues".equals(key))
                        assertTrue(label, CatalogueMetadata.webLink(value));
                    if (value.startsWith("adventuraarcanacore:") && images.add(value)) {
                        String path = "/assets/" + value.replace(':', '/');
                        try (InputStream image = getClass().getResourceAsStream(path)) {
                            assertTrue(label, image != null && ImageIO.read(image) != null);
                        }
                    }
                    if ("icon".equals(key) && !"minemoticon".equals(value)) {
                        assertEquals(label, value, LicenseIcons.select("", value).name);
                    }
                }
            }
        }
    }
}
