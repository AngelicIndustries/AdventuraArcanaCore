package industries.angelic.adventuraarcanacore.mixins.late.carbon;

import java.util.Arrays;
import java.util.regex.Pattern;

import net.minecraft.client.resources.I18n;
import net.minecraftforge.common.config.Property;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import carbonconfiglib.api.IEntrySettings;
import carbonconfiglib.api.IRange;
import carbonconfiglib.gui.api.types.DataType;
import carbonconfiglib.gui.api.types.EntrySettingTypes.FloatingSlider;
import carbonconfiglib.gui.impl.forge.ForgeLeaf;
import carbonconfiglib.utils.ParseResult;
import cpw.mods.fml.client.config.GuiConfigEntries;
import industries.angelic.adventuraarcanacore.compat.config.CarbonListLimits;

@Mixin(value = ForgeLeaf.class, remap = false)
public abstract class MixinForgeConstraints {

    @Shadow
    Property property;

    @Shadow
    IRange range;

    @ModifyExpressionValue(
        method = "asNode",
        at = @At(
            value = "INVOKE",
            target = "Lcarbonconfiglib/impl/internal/SettingsLoader;getOverride(Lcarbonconfiglib/gui/api/node/ConfigPath;)Lcarbonconfiglib/api/IEntrySettings;"),
        require = 2)
    private IEntrySettings aac$forgeSettings(IEntrySettings existing) {
        if (property.isList()) {
            if (!property.isListLengthFixed() && property.getMaxListLength() < 0) return existing;
            return IEntrySettings.copyMerge(existing, new CarbonListLimits(property));
        }
        // Carbon already supplies sliders for bounded integers. Doubles need an explicit step size.
        if (property.getType() == Property.Type.DOUBLE
            && property.getConfigEntryClass() == GuiConfigEntries.NumberSliderEntry.class
            && (existing == null || existing.get(FloatingSlider.class) == null)) {
            return IEntrySettings.copyMerge(existing, new FloatingSlider(0.001D));
        }
        return existing;
    }

    // Forge cycles scalar strings through the supplied values. List hints can instead be templates,
    // e.g. Baubles suggests slot names but expects a slot name and a stack limit.
    @Unique
    private boolean aac$hasChoices() {
        String[] choices = property.getValidValues();
        return !property.isList() && choices != null && choices.length > 0;
    }

    @Inject(method = "fromType", at = @At("RETURN"), cancellable = true)
    private void aac$selection(Property.Type type, CallbackInfoReturnable<DataType> cir) {
        if (type != Property.Type.STRING || !aac$hasChoices()) return;
        // Carbon's selector ignores blank choices. Keep those editable as validated text.
        if (!Arrays.asList(property.getValidValues())
            .contains("")) cir.setReturnValue(DataType.ENUM);
    }

    @Inject(method = "isValid", at = @At("RETURN"), cancellable = true)
    private void aac$validate(String value, CallbackInfoReturnable<ParseResult<Boolean>> cir) {
        if (cir.getReturnValue()
            .hasError()) return;
        if (property.getType() == Property.Type.STRING) {
            // Some mods ship defaults outside their own pattern, or preserve a legacy value.
            // Opening or reverting an existing setting must leave it intact.
            if (!property.isList() && (value.equals(property.getDefault()) || value.equals(property.getString())))
                return;
            Pattern pattern = property.getValidationPattern();
            if ((aac$hasChoices() && !Arrays.asList(property.getValidValues())
                .contains(value)) || (pattern != null
                    && !pattern.matcher(value.trim())
                        .matches())) {
                cir.setReturnValue(
                    ParseResult.result(
                        false,
                        IllegalArgumentException::new,
                        I18n.format("adventuraarcanacore.gui.carbonInvalid")));
            }
            return;
        }
        if (range instanceof IRange.IntegerRange ints) {
            int number = Integer.parseInt(value);
            if (number >= ints.min() && number <= ints.max()) return;
        } else if (range instanceof IRange.DoubleRange doubles) {
            double number = Double.parseDouble(value);
            if (number >= doubles.min() && number <= doubles.max()) return;
        } else return;
        cir.setReturnValue(
            ParseResult.result(
                false,
                IllegalArgumentException::new,
                I18n.format("adventuraarcanacore.gui.carbonRange", property.getMinValue(), property.getMaxValue())));
    }
}
