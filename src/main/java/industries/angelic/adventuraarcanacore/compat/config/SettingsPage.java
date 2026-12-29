package industries.angelic.adventuraarcanacore.compat.config;

import net.minecraft.client.resources.I18n;
import net.minecraftforge.common.config.Configuration;

import carbonconfiglib.gui.api.node.IConfigNode;
import carbonconfiglib.gui.impl.forge.ForgeConfig;
import cpw.mods.fml.common.Loader;

/** A mod-owned settings model. Only the owner knows how to persist its non-Forge file. */
final class SettingsPage extends ForgeConfig {

    private final Configuration model;
    private final String label;

    SettingsPage(String mod, String label, Configuration model) {
        super(
            Loader.instance()
                .getIndexedModList()
                .get(mod),
            model);
        this.model = model;
        this.label = label;
    }

    @Override
    public String getConfigName() {
        return I18n.format(label);
    }

    @Override
    public IConfigNode getRootNode() {
        IConfigNode root = super.getRootNode();
        return root.getChildren()
            .size() == 1 ? root.getChildren()
                .get(0) : root;
    }

    @Override
    public void save(boolean backup) {
        model.save();
    }
}
