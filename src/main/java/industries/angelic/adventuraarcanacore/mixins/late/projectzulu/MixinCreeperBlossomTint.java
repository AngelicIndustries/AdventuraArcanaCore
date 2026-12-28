package industries.angelic.adventuraarcanacore.mixins.late.projectzulu;

import net.minecraft.block.BlockBush;
import net.minecraft.client.renderer.texture.IIconRegister;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

import industries.angelic.adventuraarcanacore.compat.projectzulu.CreeperBlossomRenderer;

@Pseudo
@Mixin(targets = "com.stek101.projectzulu.common.blocks.BlockCreeperBlossom", remap = false)
public abstract class MixinCreeperBlossomTint extends BlockBush {

    @Unique
    private static final CreeperBlossomRenderer adventuraarcanacore$blossom = CreeperBlossomRenderer.register();

    @Override
    public void registerBlockIcons(IIconRegister register) {
        super.registerBlockIcons(register);
        adventuraarcanacore$blossom.registerIcons(register);
    }

    @Override
    public int getRenderType() {
        return adventuraarcanacore$blossom.getRenderId();
    }
}
