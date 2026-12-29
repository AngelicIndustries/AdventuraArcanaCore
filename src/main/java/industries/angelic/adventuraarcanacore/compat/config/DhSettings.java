package industries.angelic.adventuraarcanacore.compat.config;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Predicate;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;

import com.seibel.distanthorizons.common.wrappers.gui.classicConfig.ClassicConfigGUI;
import com.seibel.distanthorizons.core.config.ConfigHandler;
import com.seibel.distanthorizons.core.config.types.AbstractConfigBase;
import com.seibel.distanthorizons.core.config.types.ConfigCategory;
import com.seibel.distanthorizons.core.config.types.ConfigEntry;
import com.seibel.distanthorizons.core.config.types.ConfigUiLinkedEntry;

import carbonconfiglib.api.ConfigType;
import carbonconfiglib.gui.api.IModConfig;
import carbonconfiglib.gui.api.background.BackgroundTexture;
import carbonconfiglib.gui.api.node.IConfigFolderNode;
import carbonconfiglib.gui.api.node.IConfigNode;
import carbonconfiglib.gui.base.helpers.Align;
import carbonconfiglib.gui.base.widgets.CarbonButton;
import carbonconfiglib.gui.screens.ConfigScreen;
import carbonconfiglib.impl.internal.BackupManager;
import industries.angelic.adventuraarcanacore.core.PatchSwitches;

/** A per-screen view of DH's live registry. DH owns the file and the setting change listeners. */
public final class DhSettings implements IModConfig {

    private final Map<ConfigEntry<?>, DhValue<?>> values = new IdentityHashMap<>();
    private final Folder root = new Folder("client", new ChatComponentText(getConfigName()));
    private final Path file = ConfigHandler.INSTANCE.configFileHandler.configPath;

    public static GuiScreen open(GuiScreen parent) {
        return new Screen(new DhSettings(), parent);
    }

    private DhSettings() {
        populate(root, "client", new HashSet<>());
        if (values.isEmpty()) throw new IllegalStateException("Distant Horizons settings are unavailable");
    }

    private void populate(Folder folder, String path, Set<String> ancestors) {
        if (!ancestors.add(path)) return;
        for (AbstractConfigBase<?> item : ConfigHandler.INSTANCE.configBaseList) {
            if (!path.equals(item.getCategory()) || !item.getAppearance().showInGui) continue;
            if (item instanceof ConfigUiLinkedEntry) item = ((ConfigUiLinkedEntry) item).get();
            if (item instanceof ConfigCategory) {
                Folder child = new Folder(item.getName(), DhValue.label(item));
                populate(child, ((ConfigCategory) item).getDestination(), ancestors);
                if (!child.children.isEmpty()) folder.children.add(child);
            } else if (item instanceof ConfigEntry<?>) {
                ConfigEntry<?> entry = (ConfigEntry<?>) item;
                if (!DhValue.supported(entry.getDefaultValue()) || entry.mcVersionOverridePresent()
                    || entry.apiIsOverriding()) continue;
                // Quick links and their advanced counterparts must share drafts and undo history.
                folder.children.add(values.computeIfAbsent(entry, key -> new DhValue<>(key, this)));
            }
        }
        ancestors.remove(path);
    }

    boolean enabled(ConfigEntry<Boolean> condition) {
        if (condition == null) return true;
        DhValue<?> draft = values.get(condition);
        return draft == null ? condition.get() : Boolean.parseBoolean(draft.get());
    }

    @Override
    public void save(boolean backup) {
        if (!root.isUnsaved()) return;
        if (backup) BackupManager.createBackup(this);
        // DH normally applies presets on navigation. Flush them before applying individual overrides.
        boolean preset = false;
        for (DhValue<?> value : values.values()) {
            if (value.isPreset()) preset |= value.apply();
        }
        if (preset) flushChanges();
        boolean changed = false;
        for (DhValue<?> value : values.values()) {
            if (!value.isPreset()) changed |= value.apply();
        }
        if (changed) flushChanges();
        if (preset || changed) ConfigHandler.INSTANCE.configFileHandler.saveToFile();
        values.values()
            .forEach(DhValue::refresh);
    }

    private static void flushChanges() {
        new ArrayList<>(ClassicConfigGUI.CONFIG_CORE_INTERFACE.onScreenChangeListenerList).forEach(Runnable::run);
    }

    @Override
    public String getModId() {
        return "distanthorizons";
    }

    @Override
    public String getConfigName() {
        return new ChatComponentTranslation("options.title").getUnformattedText();
    }

    @Override
    public String getFileName() {
        return file.getFileName()
            .toString();
    }

    @Override
    public ConfigType getConfigType() {
        return ConfigType.SHARED;
    }

    @Override
    public IConfigNode getRootNode() {
        return root;
    }

    @Override
    public boolean isDefault() {
        return root.isDefault();
    }

    @Override
    public void restoreDefault() {
        root.setDefault();
    }

    @Override
    public boolean isLocalConfig() {
        return true;
    }

    @Override
    public boolean isDynamicConfig() {
        return false;
    }

    @Override
    public boolean canCreateConfigs() {
        return false;
    }

    @Override
    public List<IConfigTarget> getPotentialFiles() {
        return Collections.emptyList();
    }

    @Override
    public boolean createConfig(Path path) {
        return false;
    }

    @Override
    public IModConfig loadFromFile(Path path) {
        return null;
    }

    @Override
    public IModConfig loadFromNetworking(UUID id, Consumer<Predicate<PacketBuffer>> network) {
        return null;
    }

    @Override
    public byte[] createBackup() {
        try {
            return Files.readAllBytes(file);
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    @Override
    public void loadBackup(byte[] data) {
        try {
            Files.write(file, data);
            ConfigHandler.INSTANCE.configFileHandler.loadFromFile();
            values.values()
                .forEach(DhValue::refresh);
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    private static final class Folder implements IConfigFolderNode {

        private final List<IConfigNode> children = new ArrayList<>();
        private final String key;
        private final IChatComponent label;

        Folder(String key, IChatComponent label) {
            this.key = key;
            this.label = label;
        }

        @Override
        public boolean isRoot() {
            return "client".equals(key);
        }

        @Override
        public String getNodeName() {
            return key;
        }

        @Override
        public IChatComponent getName() {
            return label;
        }

        @Override
        public List<IConfigNode> getChildren() {
            return children;
        }

        // ConfigScreen calls IModConfig.save immediately afterwards. Commit the entire tree there.
        @Override
        public void save() {}
    }

    private static final class Screen extends ConfigScreen {

        private final DhSettings model;
        private final GuiScreen caller;
        private CarbonButton original;

        Screen(DhSettings model, GuiScreen caller) {
            super(model, BackgroundTexture.DEFAULT.asHolder(), caller);
            this.model = model;
            this.caller = caller;
        }

        @Override
        public void initGui() {
            super.initGui();
            if (!PatchSwitches.enabled("carbonOriginalSettings")) return;
            original = iconButton(
                -29,
                (int) (height * 0.15F) - 20,
                18,
                18,
                Align.END,
                Align.START,
                ForgeIcon.get(),
                button -> setScreen(ClassicConfigGUI.getScreen(caller, "client")));
            original.setPadding(1)
                .withTooltip(
                    button -> new ChatComponentTranslation(
                        model.root.isUnsaved() ? "adventuraarcanacore.gui.dhSaveFirst"
                            : "adventuraarcanacore.gui.dhOriginalSettings"));
        }

        @Override
        public void renderBackground(int x, int y, float partialTicks) {
            super.renderBackground(x, y, partialTicks);
            if (original != null) original.setActive(!model.root.isUnsaved());
        }
    }
}
