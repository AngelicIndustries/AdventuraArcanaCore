package industries.angelic.adventuraarcanacore.compat.config;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraftforge.common.config.ConfigCategory;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

import org.blockartistry.mod.DynSurround.ModOptions;
import org.blockartistry.mod.DynSurround.data.SoundRegistry;
import org.blockartistry.mod.DynSurround.util.ConfigProcessor;

import carbonconfiglib.gui.api.background.BackgroundTexture.BackgroundHolder;
import carbonconfiglib.gui.api.node.ConfigPath;
import carbonconfiglib.gui.api.node.IConfigNode;
import carbonconfiglib.gui.impl.forge.ForgeConfig;
import carbonconfiglib.gui.impl.forge.ForgeFolder;
import carbonconfiglib.gui.impl.forge.ForgeLeaf;
import carbonconfiglib.gui.screens.ConfigScreen;
import cpw.mods.fml.common.Loader;

/** The mod builds temporary per-sound properties, then writes one compact list per category. */
public final class SoundPage extends ForgeConfig {

    public interface Editor {

        ForgeConfig aac$soundPage(boolean volumes);
    }

    public static final class Screen extends ConfigScreen {

        public Screen(ForgeConfig page, BackgroundHolder holder, GuiScreen parent) {
            super(page, holder, parent);
        }
    }

    private final Configuration source;
    private final ConfigCategory sounds;
    private final Runnable store;
    private final String label;

    public SoundPage(Configuration source, ConfigCategory sounds, Runnable store, String label) {
        super(
            Loader.instance()
                .getIndexedModList()
                .get("dsurround"),
            source);
        this.source = source;
        this.sounds = sounds;
        this.store = store;
        this.label = label;
    }

    @Override
    public String getConfigName() {
        return I18n.format(label);
    }

    @Override
    public IConfigNode getRootNode() {
        ConfigPath path = new ConfigPath(getModId(), getFileName()).append(sounds.getName());
        List<IConfigNode> entries = new ArrayList<>(sounds.size());
        Map<String, String> labels = new HashMap<>();
        Map<String, Integer> pickups = new HashMap<>();
        for (String id : sounds.keySet()) {
            String name = ConfigLabels.soundName(id);
            labels.put(id, name);
            if (ConfigLabels.pickupMod(id) != null) pickups.merge(name.toLowerCase(Locale.ROOT), 1, Integer::sum);
        }
        for (Property sound : sounds.values()) {
            String id = sound.getName();
            String label = labels.get(id);
            String mod = ConfigLabels.pickupMod(id);
            String name = mod != null && pickups.get(label.toLowerCase(Locale.ROOT)) > 1 ? label + " (" + mod + ")"
                : label;
            entries.add(new ForgeLeaf(sound, path.append(id)) {

                @Override
                public IChatComponent getName() {
                    return new ChatComponentText(name);
                }
            });
        }
        return new ForgeFolder(sounds, path) {

            @Override
            public List<IConfigNode> getChildren() {
                return entries;
            }
        };
    }

    @Override
    public void save(boolean backup) {
        store.run();
        super.save(backup);
        ConfigProcessor.process(source, ModOptions.class);
        SoundRegistry.initialize();
    }
}
