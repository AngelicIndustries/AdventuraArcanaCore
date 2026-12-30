package industries.angelic.adventuraarcanacore.compat.catalogue;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Set;

import javax.imageio.ImageIO;

import org.junit.Test;

import industries.angelic.adventuraarcanacore.compat.catalogue.LicenseIcons.Icon;

public class LicenseIconsTest {

    @Test
    public void aliasesRetainVersionAndGrant() {
        assertTrue(LicenseIcons.matches("lgplv3", "LGPL-3.0-only"));
        assertTrue(LicenseIcons.matches("GPL v3+", "GPL-3.0-or-later"));
        assertFalse(LicenseIcons.matches("GPLv3", "GPL-3.0-or-later"));
        assertFalse(LicenseIcons.matches("LGPLv3", "LGPL-2.1-only"));
        assertFalse(LicenseIcons.matches("GPLv3", "LGPLv3"));
        assertFalse(LicenseIcons.matches(null, "GPLv3"));
    }

    @Test
    public void scopeCustomArtToExplicitOverrides() {
        assertEquals(":minemoticon/license: LGPLv3", LicenseIcons.withToken("LGPLv3", "minemoticon"));
        assertEquals(":aaclicenses/lgpl: LGPLv3", LicenseIcons.withToken("LGPLv3", null));
        assertEquals(":aaclicenses/angelic_mit: MIT", LicenseIcons.withToken("MIT", "angelic_mit"));
        assertEquals(":aaclicenses/mit: MIT", LicenseIcons.withToken("MIT", "bad_path"));
        assertEquals(":mod/their_art: MIT", LicenseIcons.withToken(":mod/their_art: MIT", "angelic_mit"));
        assertEquals("  ", LicenseIcons.withToken("  ", null));
        assertEquals("MIT", LicenseIcons.decorate("MIT", "angelic_mit"));
    }

    @Test
    public void recognizeThirdPartyLabels() {
        assertEquals(Icon.LGPL, LicenseIcons.select("LGPL-3.0-or-later (GTNH changes)", null));
        assertEquals(Icon.LGPL_LEGACY, LicenseIcons.select("LGPL-2.1-only", null));
        assertEquals(Icon.AGPL, LicenseIcons.select("AGPLv3", null));
        assertEquals(Icon.GPL, LicenseIcons.select("GNU General Public License v3", null));
        assertEquals(Icon.BSD, LicenseIcons.select("BSD-3-Clause", null));
        assertEquals(Icon.APACHE, LicenseIcons.select("Apache 2.0", null));
        assertEquals(Icon.MPL, LicenseIcons.select("MPL-2.0", null));
        assertEquals(Icon.CC, LicenseIcons.select("CC-BY-NC-SA-4.0", null));
        assertEquals(Icon.CC0, LicenseIcons.select("CC0-1.0", null));
        assertEquals(
            Icon.COPYRIGHT,
            LicenseIcons.select("All Rights Reserved (https://www.minecraft.net/en-us/eula)", null));
        assertEquals(Icon.SCROLL, LicenseIcons.select("Custom", null));
    }

    @Test
    public void hiddenIconsHaveDistinctResources() throws IOException {
        Set<String> paths = new HashSet<>();
        for (Icon icon : Icon.values()) {
            String path = "/assets/adventuraarcanacore/" + icon.path();
            assertTrue(path, paths.add(path));
            try (InputStream stream = LicenseIcons.class.getResourceAsStream(path)) {
                assertNotNull(path, stream);
                java.awt.image.BufferedImage image = ImageIO.read(stream);
                assertNotNull(path, image);
                assertEquals(path, (float) image.getWidth() / image.getHeight(), icon.aspect * icon.uv[3], 0.001f);
            }
        }
    }
}
