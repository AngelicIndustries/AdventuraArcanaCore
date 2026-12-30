package industries.angelic.adventuraarcanacore.compat.config;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.StatCollector;

import com.seibel.distanthorizons.api.enums.config.DisallowSelectingViaConfigGui;
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.config.types.AbstractConfigBase;
import com.seibel.distanthorizons.core.config.types.ConfigEntry;
import com.seibel.distanthorizons.core.config.types.enums.EConfigValidity;
import com.seibel.distanthorizons.core.util.AnnotationUtil;

import carbonconfiglib.api.IRange;
import carbonconfiglib.api.ISuggestionProvider.Suggestion;
import carbonconfiglib.gui.api.node.IConfigNode;
import carbonconfiglib.gui.api.node.INode;
import carbonconfiglib.gui.api.types.DataType;
import carbonconfiglib.gui.impl.forge.ForgeValue;
import carbonconfiglib.utils.ParseResult;
import carbonconfiglib.utils.structure.IStructuredData;

/** Use Carbon's draft, reset and undo handling without creating a mirror Forge configuration. */
final class DhValue<T> extends ForgeValue implements IConfigNode {

    private final ConfigEntry<T> entry;

    private final DhSettings owner;

    DhValue(ConfigEntry<T> entry, DhSettings owner) {
        super(
            entry.getName(),
            label(entry),
            tooltip(entry),
            null,
            null,
            type(entry.getDefaultValue()),
            range(entry),
            encode(entry.getTrueValue()),
            encode(entry.getDefaultValue()),
            () -> options(entry),
            text -> validate(entry, text),
            (text, node) -> {});
        this.entry = entry;
        this.owner = owner;
    }

    static IChatComponent label(AbstractConfigBase<?> item) {
        String key = "distanthorizons.config." + item.getNameAndCategory();
        return StatCollector.canTranslate(key) ? new ChatComponentText(StatCollector.translateToLocal(key))
            : IConfigNode.createLabel(item.getName());
    }

    private static IChatComponent tooltip(ConfigEntry<?> entry) {
        String key = "distanthorizons.config." + entry.getNameAndCategory() + ".@tooltip";
        String text = StatCollector.canTranslate(key) ? StatCollector.translateToLocal(key) : entry.getComment();
        return new ChatComponentText(
            text == null ? ""
                : text.replace("\\n", "\n")
                    // DH hard-wraps prose for its native tooltip. Keep paragraph and list breaks.
                    .replaceAll(" +\n(?=\\p{Ll})", " ")
                    .replaceAll("(?<=\u00a7r) *\n(?=\\S)", "  ")
                    .trim());
    }

    static boolean supported(Object value) {
        return value instanceof Boolean || value instanceof Number
            || value instanceof String
            || value instanceof Enum<?>;
    }

    private static DataType type(Object value) {
        if (value instanceof Boolean) return DhControls.BOOLEAN;
        if (value instanceof Enum<?>) return DhControls.ENUM;
        if (value instanceof String) return DataType.STRING;
        if (value instanceof Float) return DataType.FLOAT;
        if (value instanceof Double) return DataType.DOUBLE;
        if (value instanceof Long) return DataType.LONG;
        return DhControls.INTEGER;
    }

    private static IRange range(ConfigEntry<?> entry) {
        if (!(entry.getMin() instanceof Number) || !(entry.getMax() instanceof Number)) return null;
        Number min = (Number) entry.getMin();
        Number max = (Number) entry.getMax();
        if (min instanceof Float) return new IRange.FloatRange(min.floatValue(), max.floatValue());
        if (min instanceof Double) return new IRange.DoubleRange(min.doubleValue(), max.doubleValue());
        if (min instanceof Long) return new IRange.LongRange(min.longValue(), max.longValue());
        return new IRange.IntegerRange(min.intValue(), max.intValue());
    }

    @SuppressWarnings("unchecked")
    private static boolean selectable(ConfigEntry<?> entry, Enum<?> option) {
        if (AnnotationUtil.doesEnumHaveAnnotation(option, DisallowSelectingViaConfigGui.class)) return false;
        return entry.getShowEnumOptionFunc() == null || entry.getShowEnumOptionFunc()
            .shouldShowEnum(option);
    }

    private static List<Suggestion> options(ConfigEntry<?> entry) {
        if (!(entry.getDefaultValue() instanceof Enum<?>)) return Collections.emptyList();
        Class<?> type = ((Enum<?>) entry.getDefaultValue()).getDeclaringClass();
        List<Suggestion> options = new ArrayList<>();
        for (Object constant : type.getEnumConstants()) {
            Enum<?> option = (Enum<?>) constant;
            if (option != entry.getTrueValue() && !selectable(entry, option)) continue;
            String key = "distanthorizons.config.enum." + type.getSimpleName() + "." + option;
            String label = StatCollector.canTranslate(key) ? StatCollector.translateToLocal(key) : option.name();
            options.add(Suggestion.namedValue(label, option.name()));
        }
        return options;
    }

    private static String encode(Object value) {
        return value instanceof Enum<?> ? ((Enum<?>) value).name() : String.valueOf(value);
    }

    @SuppressWarnings("unchecked")
    private static <T> T decode(ConfigEntry<T> entry, String text) {
        Object sample = entry.getDefaultValue();
        if (sample instanceof String) return (T) text;
        if (sample instanceof Boolean && ("true".equals(text) || "false".equals(text)))
            return (T) Boolean.valueOf(text);
        if (sample instanceof Integer) return (T) Integer.valueOf(text);
        if (sample instanceof Long) return (T) Long.valueOf(text);
        if (sample instanceof Byte) return (T) Byte.valueOf(text);
        if (sample instanceof Short) return (T) Short.valueOf(text);
        if (sample instanceof Float) {
            Float value = Float.valueOf(text);
            if (Float.isFinite(value)) return (T) value;
        }
        if (sample instanceof Double) {
            Double value = Double.valueOf(text);
            if (Double.isFinite(value)) return (T) value;
        }
        if (sample instanceof Enum<?>) {
            for (Enum<?> option : ((Enum<?>) sample).getDeclaringClass()
                .getEnumConstants()) {
                if (option.name()
                    .equals(text) && (option == entry.getTrueValue() || selectable(entry, option))) return (T) option;
            }
        }
        throw new IllegalArgumentException(text);
    }

    private static <T> ParseResult<Boolean> validate(ConfigEntry<T> entry, String text) {
        try {
            EConfigValidity validity = entry.getValidity(decode(entry, text));
            return ParseResult
                .result(validity == EConfigValidity.VALID, IllegalArgumentException::new, validity.name());
        } catch (IllegalArgumentException ex) {
            return ParseResult.error(text, ex);
        }
    }

    boolean enabled() {
        return owner.enabled(entry.getOnlyEnabledWhen());
    }

    boolean isPreset() {
        return entry == Config.Client.qualityPresetSetting || entry == Config.Client.threadPresetSetting;
    }

    boolean apply() {
        if (!isUnsaved() || entry.mcVersionOverridePresent() || entry.apiIsOverriding() || !isValid(get()).getValue())
            return false;
        entry.uiSetWithoutSaving(decode(entry, get()));
        return true;
    }

    void refresh() {
        set(encode(entry.getTrueValue()));
        super.save();
    }

    @Override
    public List<IConfigNode> getChildren() {
        return Collections.emptyList();
    }

    @Override
    public INode asNode() {
        return this;
    }

    @Override
    public IStructuredData.StructureType getDataStructure() {
        return getNodeType();
    }

    @Override
    public boolean isLeaf() {
        return true;
    }

    @Override
    public boolean isRoot() {
        return false;
    }
}
