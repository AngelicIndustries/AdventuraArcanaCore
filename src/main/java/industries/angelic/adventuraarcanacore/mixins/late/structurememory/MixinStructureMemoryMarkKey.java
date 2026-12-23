package industries.angelic.adventuraarcanacore.mixins.late.structurememory;

import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** Structure Memory polls MARK_KEY but only registers OPEN_KEY in Controls. Leave N free for the next spell. */
@Pseudo
@Mixin(targets = "xsoras.structurememory.StructureMemory", remap = false)
public abstract class MixinStructureMemoryMarkKey {

    @ModifyConstant(method = "<clinit>", constant = @Constant(intValue = Keyboard.KEY_N), require = 1, allow = 1)
    private static int adventuraarcanacore$unbindMarkKey(int key) {
        return Keyboard.KEY_NONE;
    }
}
