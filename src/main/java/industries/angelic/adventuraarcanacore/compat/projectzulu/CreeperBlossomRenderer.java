package industries.angelic.adventuraarcanacore.compat.projectzulu;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

import com.gtnewhorizons.angelica.api.ThreadSafeISBRH;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.client.registry.RenderingRegistry;
import industries.angelic.adventuraarcanacore.AdventuraArcanaCore;
import industries.angelic.adventuraarcanacore.util.PaintedSprite;
import industries.angelic.adventuraarcanacore.util.SpritePixels;

@ThreadSafeISBRH(perThread = false)
public final class CreeperBlossomRenderer implements ISimpleBlockRenderingHandler {

    private final int renderId = RenderingRegistry.getNextAvailableRenderId();
    private IIcon stem;
    private IIcon flower;

    public static CreeperBlossomRenderer register() {
        CreeperBlossomRenderer renderer = new CreeperBlossomRenderer();
        RenderingRegistry.registerBlockHandler(renderer);
        return renderer;
    }

    public void registerIcons(IIconRegister register) {
        String name = AdventuraArcanaCore.MODID + ":creeper_blossom_";
        stem = PaintedSprite.register(register, name + "stem", source -> layer(source, true));
        flower = PaintedSprite.register(register, name + "flower", source -> layer(source, false));
    }

    // The white petals and green leaves overlap on the same rows of the sprite.
    static int[] layer(SpritePixels.Source source, boolean stem) {
        int[] pixels = source.read("projectzulublock", "textures/blocks/creeperblossom.png");
        if (pixels == null) return null;
        for (int i = 0; i < pixels.length; i++) {
            int color = pixels[i];
            int green = color >> 8 & 255;
            boolean foliage = green > (color >> 16 & 255) && green > (color & 255);
            if (foliage != stem) {
                pixels[i] = 0;
            } else if (stem) {
                // Green is the brightest channel. Lift the shadows before grass tint darkens them again.
                int shade = (int) Math.round(Math.sqrt(green * 255.0));
                int gray = shade * 0x010101;
                pixels[i] = (color & 0xFF000000) | SpritePixels.mix(gray, color, 0.10);
            }
        }
        return pixels;
    }

    @Override
    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId,
        RenderBlocks renderer) {
        if (renderer.hasOverrideBlockTexture()) return renderer.renderCrossedSquares(block, x, y, z);
        Tessellator tessellator = Tessellator.instance;
        tessellator.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
        tessellator.setColorOpaque_I(Blocks.grass.colorMultiplier(world, x, y, z));
        renderer.drawCrossedSquares(stem, x, y, z, 1.0F);
        tessellator.setColorOpaque_I(0xFFFFFF);
        renderer.drawCrossedSquares(flower, x, y, z, 1.0F);
        return true;
    }

    @Override
    public int getRenderId() {
        return renderId;
    }

    @Override
    public boolean shouldRender3DInInventory(int modelId) {
        return false;
    }

    @Override
    public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {}
}
