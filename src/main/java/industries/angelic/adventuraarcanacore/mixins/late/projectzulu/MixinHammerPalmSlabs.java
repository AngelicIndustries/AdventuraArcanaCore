package industries.angelic.adventuraarcanacore.mixins.late.projectzulu;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;

import com.google.common.base.Optional;

@Pseudo
@Mixin(targets = "com.stek101.projectzulu.common.blocks.ItemHammerTool", remap = false)
public abstract class MixinHammerPalmSlabs {

    // The hammer compares the broken block with both slabs even when palm wood is disabled.
    @Redirect(
        method = { "onBlockDestroyed", "func_150894_a" },
        slice = @Slice(
            from = @At(
                value = "FIELD",
                target = "Lcom/stek101/projectzulu/common/api/BlockList;palmTreeDoubleSlab:Lcom/google/common/base/Optional;"),
            to = @At(
                value = "FIELD",
                target = "Lcom/stek101/projectzulu/common/api/BlockList;palmTreePlank:Lcom/google/common/base/Optional;")),
        at = @At(value = "INVOKE", target = "Lcom/google/common/base/Optional;get()Ljava/lang/Object;"),
        require = 3)
    private Object adventuraarcanacore$optionalSlab(Optional<?> slab) {
        return slab.orNull();
    }
}
