package industries.angelic.adventuraarcanacore.compat.config;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

import javax.imageio.ImageIO;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;

import carbonconfiglib.gui.base.helpers.Icon;
import industries.angelic.adventuraarcanacore.AdventuraArcanaCore;

/** Use Forge's own anvil silhouette, shaded like the other 16px Carbon toolbar icons. */
final class ForgeIcon extends AbstractTexture {

    private static final ResourceLocation SOURCE = new ResourceLocation("fml", "textures/gui/forge.png");
    private static final ResourceLocation TEXTURE = new ResourceLocation(AdventuraArcanaCore.MODID, "carbon/forge");

    static Icon get() {
        TextureManager manager = Minecraft.getMinecraft()
            .getTextureManager();
        if (manager.getTexture(TEXTURE) == null) manager.loadTexture(TEXTURE, new ForgeIcon());
        return new Icon.IconSheet(TEXTURE, 16, 16).create(0, 0);
    }

    @Override
    public void loadTexture(IResourceManager resources) throws IOException {
        try (InputStream input = resources.getResource(SOURCE)
            .getInputStream()) {
            BufferedImage mask = ImageIO.read(input);
            if (mask == null) throw new IOException("Missing Forge icon");
            try {
                BufferedImage icon = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
                for (int y = 0; y < 16; y++) {
                    for (int x = 0; x < 16; x++) {
                        int alpha = mask.getRGB((2 * x + 1) * mask.getWidth() / 32, (2 * y + 1) * mask.getHeight() / 32)
                            >>> 24;
                        if (alpha < 128) continue;
                        if (x < 15 && y < 15) icon.setRGB(x + 1, y + 1, 0xFF28222A);
                        icon.setRGB(x, y, y < 8 ? 0xFFFFFFFF : y < 11 ? 0xFFE2E7F1 : 0xFFADB9CB);
                    }
                }
                TextureUtil.uploadTextureImageAllocate(getGlTextureId(), icon, false, false);
            } finally {
                if (mask instanceof AutoCloseable closeable) {
                    try {
                        closeable.close();
                    } catch (Exception e) {
                        throw new IOException(e);
                    }
                }
            }
        }
    }
}
