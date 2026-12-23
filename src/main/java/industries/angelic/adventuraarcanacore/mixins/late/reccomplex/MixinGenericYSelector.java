package industries.angelic.adventuraarcanacore.mixins.late.reccomplex;

import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import industries.angelic.biomic.world.TallWorlds;
import industries.angelic.biomic.world.terrain.AuthoredVerticalProjections;

/** The first selectByConstant call handles BEDROCK. TOP and SEALEVEL have their own origins. */
@Pseudo
@Mixin(targets = "ivorius.reccomplex.structures.generic.GenericYSelector", remap = false)
public abstract class MixinGenericYSelector {

    @ModifyExpressionValue(
        method = "selectY",
        at = @At(
            value = "INVOKE",
            target = "Livorius/reccomplex/structures/generic/GenericYSelector;selectByConstant(Lnet/minecraft/world/World;Lnet/minecraft/world/gen/structure/StructureBoundingBox;I)I",
            ordinal = 0,
            remap = false),
        remap = false,
        require = 1)
    private int adventuraarcanacore$aboveBedrock(int offset, @Local(argsOnly = true) World world) {
        if (!TallWorlds.liveTall(world)) return offset;
        return offset + AuthoredVerticalProjections.shifted512()
            .physicalMinY();
    }
}
