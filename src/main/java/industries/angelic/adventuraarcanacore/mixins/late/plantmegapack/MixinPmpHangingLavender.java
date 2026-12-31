package industries.angelic.adventuraarcanacore.mixins.late.plantmegapack;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.IIcon;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.adventuraarcanacore.compat.plantmegapack.HangingLavender;

@Pseudo
@Mixin(targets = "plantmegapack.block.PMPBlockHangingPlant", remap = false)
public abstract class MixinPmpHangingLavender {

    @Shadow(remap = false)
    protected IIcon[] textures;

    @Inject(method = { "registerBlockIcons", "func_149651_a" }, at = @At("HEAD"), cancellable = true, require = 1)
    private void adventuraarcanacore$hangingLavender(IIconRegister register, CallbackInfo ci) {
        if (!(register instanceof TextureMap)) return;
        if (!"tile.hangingLavender".equals(((Block) (Object) this).getUnlocalizedName())) return;
        textures = HangingLavender.register(register);
        ci.cancel();
    }
}
