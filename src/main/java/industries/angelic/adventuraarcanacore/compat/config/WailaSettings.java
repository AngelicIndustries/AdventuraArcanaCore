package industries.angelic.adventuraarcanacore.compat.config;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;
import net.minecraftforge.common.config.ConfigCategory;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

import carbonconfiglib.gui.api.node.ConfigPath;
import carbonconfiglib.gui.api.node.IConfigNode;
import carbonconfiglib.gui.api.node.INode;
import carbonconfiglib.gui.api.types.DataType;
import carbonconfiglib.gui.impl.forge.ForgeLeaf;
import carbonconfiglib.gui.impl.forge.ForgeValue;
import carbonconfiglib.gui.nodes.BooleanElement;
import carbonconfiglib.utils.ParseResult;
import industries.angelic.adventuraarcanacore.AdventuraArcanaCore;

final class WailaSettings {

    private static final DataType LOCKED = new DataType("false", node -> new BooleanElement(node) {

        @Override
        protected boolean showControls() {
            return false;
        }
    });

    private WailaSettings() {}

    static void bind(Configuration config) {
        Runnable update = () -> updateHud(config.getCategory(Configuration.CATEGORY_GENERAL));
        for (String name : new String[] { "posx", "posy", "scale", "alpha", "bgcolor", "gradient1", "gradient2",
            "fontcolor", "heartsperline", "maxhpbeforetext" }) {
            ConfigChanges.bind(config, Configuration.CATEGORY_GENERAL, "waila.cfg." + name, update);
        }
    }

    // Waila's own HUD editor replaces Property objects. Resolve the current ones after a save or restore.
    private static void updateHud(ConfigCategory general) {
        try {
            Class<?> overlay = Class.forName("mcp.mobius.waila.overlay.OverlayConfig");
            Class<?> entities = Class.forName("mcp.mobius.waila.handlers.HUDHandlerEntities");
            overlay.getField("posX")
                .setInt(
                    null,
                    general.get("waila.cfg.posx")
                        .getInt());
            overlay.getField("posY")
                .setInt(
                    null,
                    general.get("waila.cfg.posy")
                        .getInt());
            overlay.getField("scale")
                .setFloat(
                    null,
                    general.get("waila.cfg.scale")
                        .getInt() / 100.0F);
            overlay.getMethod("updateColors")
                .invoke(null);
            entities.getField("nhearts")
                .setInt(
                    null,
                    general.get("waila.cfg.heartsperline")
                        .getInt());
            entities.getField("maxhpfortext")
                .setFloat(
                    null,
                    general.get("waila.cfg.maxhpbeforetext")
                        .getInt());
        } catch (ReflectiveOperationException | LinkageError failure) {
            AdventuraArcanaCore.LOG.warn("Could not refresh the Waila HUD", failure);
        }
    }

    static void resetUnlocked(ConfigCategory source) {
        Map<String, Boolean> locked = overrides(source);
        for (Property property : source.values()) {
            if (property.showInGui() && !locked.containsKey(property.getName())) property.setToDefault();
        }
    }

    static void lockModules(ConfigCategory source, ConfigPath path, List<IConfigNode> entries) {
        Map<String, Boolean> overrides = overrides(source);
        if (overrides.isEmpty()) return;
        for (int i = 0; i < entries.size(); i++) {
            IConfigNode local = entries.get(i);
            // ForgeLeaf lowercases names. Waila uses the original case.
            String key = local.asNode()
                .getNodeName();
            if (!overrides.containsKey(key)) continue;
            Boolean value = overrides.get(key);
            String reason = value == null ? "adventuraarcanacore.gui.carbonWailaMissing"
                : "adventuraarcanacore.gui.carbonWailaForced";
            entries.set(
                i,
                new LockedModule(
                    source.get(key),
                    path.append(key),
                    local.getName(),
                    Boolean.TRUE.equals(value),
                    reason));
        }
    }

    // Read server rules afresh for each screen. A null override means the server lacks the module.
    private static Map<String, Boolean> overrides(ConfigCategory source) {
        if (Minecraft.getMinecraft().theWorld == null) return Collections.emptyMap();
        Map<String, Boolean> result = new HashMap<>();
        try {
            Class<?> waila = Class.forName("mcp.mobius.waila.Waila");
            boolean present = waila.getField("serverPresent")
                .getBoolean(
                    waila.getField("instance")
                        .get(null));
            Class<?> handler = Class.forName("mcp.mobius.waila.api.impl.ConfigHandler");
            Object config = handler.getMethod("instance")
                .invoke(null);
            Map<?, ?> forced = (Map<?, ?>) handler.getField("forcedConfigs")
                .get(config);
            Method required = handler.getMethod("isServerRequired", String.class);
            for (String key : source.keySet()) {
                if (!present && (boolean) required.invoke(config, key)) result.put(key, null);
                else if (forced.containsKey(key)) result.put(key, Boolean.TRUE.equals(forced.get(key)));
            }
        } catch (ReflectiveOperationException | LinkageError failure) {
            AdventuraArcanaCore.LOG.warn("Could not read Waila server settings", failure);
        }
        return result;
    }

    // Keep the effective value separate from the local preference, including during bulk reset and save.
    private static final class LockedModule extends ForgeLeaf {

        private final ForgeValue display;

        LockedModule(Property local, ConfigPath path, IChatComponent label, boolean enabled, String reason) {
            super(local, path);
            String value = Boolean.toString(enabled);
            display = new ForgeValue(
                local.getName(),
                label,
                new ChatComponentTranslation(reason),
                null,
                null,
                LOCKED,
                null,
                value,
                value,
                Collections::emptyList,
                ignored -> ParseResult.success(true),
                (key, node) -> {});
        }

        @Override
        public INode asNode() {
            return display;
        }

        @Override
        public boolean isDefault() {
            return true;
        }

        @Override
        public void setDefault() {}
    }
}
