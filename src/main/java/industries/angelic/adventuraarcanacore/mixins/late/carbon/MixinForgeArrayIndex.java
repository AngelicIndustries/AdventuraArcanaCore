package industries.angelic.adventuraarcanacore.mixins.late.carbon;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.llamalad7.mixinextras.sugar.Local;

import carbonconfiglib.gui.impl.forge.ForgeArray;

@Mixin(value = ForgeArray.class, remap = false)
public abstract class MixinForgeArrayIndex {

    @Shadow
    List<String> currentValues;

    // A row beyond the defaults has no reset target. Carbon passes null, which would then be saved.
    @ModifyArg(
        method = "reload",
        at = @At(
            value = "INVOKE",
            target = "Lcarbonconfiglib/gui/impl/forge/ForgeValue;<init>(Ljava/lang/String;Lnet/minecraft/util/IChatComponent;Lnet/minecraft/util/IChatComponent;Lcarbonconfiglib/api/IEntrySettings;Lcarbonconfiglib/impl/ReloadMode;Lcarbonconfiglib/gui/api/types/DataType;Lcarbonconfiglib/api/IRange;Ljava/lang/String;Ljava/lang/String;Ljava/util/function/Supplier;Ljava/util/function/Function;Ljava/util/function/BiConsumer;)V"),
        index = 8,
        require = 1)
    private String aac$rowDefault(String original, @Local(ordinal = 0) int index) {
        return original != null ? original : currentValues.get(index);
    }

    // Carbon locates the edited element after reordering, then passes a literal zero to List.set.
    @ModifyArg(
        method = "save(Ljava/lang/String;Lcarbonconfiglib/gui/impl/forge/ForgeValue;)V",
        at = @At(value = "INVOKE", target = "Ljava/util/List;set(ILjava/lang/Object;)Ljava/lang/Object;"),
        index = 0,
        require = 1)
    private int aac$editedIndex(int original, @Local(ordinal = 0) int index) {
        return index;
    }
}
