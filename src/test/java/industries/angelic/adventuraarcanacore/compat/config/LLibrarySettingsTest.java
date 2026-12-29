package industries.angelic.adventuraarcanacore.compat.config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.config.Property;

import org.junit.Test;

public class LLibrarySettingsTest {

    @Test
    public void keepsNativeDefaultsAndRoundTripsArgbAndUnrelatedTags() {
        Preferences source = new Preferences();
        source.data.setInteger("accentColor", 0x00123456);
        source.data.setBoolean("versionCheck", false);
        source.data.setString("extra", "untouched");
        LLibrarySettings view = new LLibrarySettings(source);
        Property color = view.getCategory("theme")
            .get("accentColor");
        assertEquals("00123456", color.getString());
        assertEquals("FF038288", color.getDefault());
        Property updates = view.getCategory("general")
            .get("versionCheck");
        assertFalse(updates.getBoolean());
        assertEquals("true", updates.getDefault());

        color.set(" ffaa8800 ");
        view.getCategory("theme")
            .get("darkMode")
            .set(true);
        view.save();
        assertEquals(0xFFAA8800, source.data.getInteger("accentColor"));
        assertEquals("dark", source.data.getString("colorMode"));
        assertEquals("untouched", source.data.getString("extra"));
        assertTrue(source.saved);

        color.set("bad input");
        view.getCategory("theme")
            .get("darkMode")
            .set(false);
        view.save();
        assertEquals(0xFFAA8800, source.data.getInteger("accentColor"));
        assertEquals("light", source.data.getString("colorMode"));
    }

    private static final class Preferences implements LLibrarySettings.Source {

        private NBTTagCompound data = new NBTTagCompound();
        private boolean saved;

        @Override
        public NBTTagCompound aac$serialize() {
            return (NBTTagCompound) data.copy();
        }

        @Override
        public void aac$deserialize(NBTTagCompound data) {
            this.data = data;
        }

        @Override
        public void aac$load() {
            throw new AssertionError();
        }

        @Override
        public void aac$save() {
            saved = true;
        }
    }
}
