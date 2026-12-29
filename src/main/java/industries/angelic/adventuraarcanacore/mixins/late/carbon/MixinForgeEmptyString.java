package industries.angelic.adventuraarcanacore.mixins.late.carbon;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import carbonconfiglib.gui.api.node.IValueNode;
import carbonconfiglib.gui.impl.forge.ForgeValue;
import carbonconfiglib.gui.nodes.StringElement;
import carbonconfiglib.gui.nodes.base.ValueElement;

@Mixin(value = StringElement.class, remap = false)
public abstract class MixinForgeEmptyString extends ValueElement {

    protected MixinForgeEmptyString(IValueNode node) {
        super(node);
    }

    // Let Forge validate empty text too. Otherwise deleting the last character saves the previous one.
    @Redirect(method = "onTextChanged", at = @At(value = "INVOKE", target = "Ljava/lang/String;isEmpty()Z"))
    private boolean aac$skipEmpty(String value) {
        return !(node instanceof ForgeValue) && value.isEmpty();
    }
}
