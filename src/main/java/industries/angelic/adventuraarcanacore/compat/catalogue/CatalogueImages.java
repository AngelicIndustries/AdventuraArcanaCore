package industries.angelic.adventuraarcanacore.compat.catalogue;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import javax.imageio.ImageIO;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;

import org.apache.commons.lang3.StringUtils;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.ModContainer;

public final class CatalogueImages {

    private CatalogueImages() {}

    public interface Source {

        ModContainer adventuraarcanacore$container();
    }

    public static String fallback(String original, ModContainer mod, String key) {
        if (StringUtils.isNotBlank(original)) return original;
        String path = CatalogueMetadata.get(mod.getModId(), key);
        return StringUtils.isBlank(path) ? original : path;
    }

    public static BufferedImage load(ModContainer mod, String path, boolean icon) throws IOException {
        return fit(prepare(mod, path).read(), icon);
    }

    // Catalogue requires a square list texture. Centre the full artwork without cropping or stretching it.
    // Limit only the uploaded texture, since some of the publisher files are almost 3000 pixels wide.
    static BufferedImage fit(BufferedImage image, boolean icon) {
        if (image == null) return null;
        int w = image.getWidth();
        int h = image.getHeight();
        int limit = icon ? 64 : 512;
        int side = Math.max(w, h);
        if (side <= limit && (!icon || w == h)) return image;

        // Halve large images in steps to avoid aliasing small details in the list.
        do {
            int size = side > limit ? Math.max(limit, side / 2) : side;
            int width = Math.max(1, Math.round((float) w * size / side));
            int height = Math.max(1, Math.round((float) h * size / side));
            boolean square = icon && size <= limit;
            BufferedImage result = new BufferedImage(
                square ? size : width,
                square ? size : height,
                BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = result.createGraphics();
            try {
                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g.drawImage(
                    image,
                    (result.getWidth() - width) / 2,
                    (result.getHeight() - height) / 2,
                    width,
                    height,
                    null);
            } finally {
                g.dispose();
            }
            image = result;
            w = width;
            h = height;
            side = size;
        } while (side > limit);
        return image;
    }

    interface Reader {

        BufferedImage read() throws IOException;
    }

    // Resolve resource pack and mod ownership on the client. The worker only sees a stream or a file.
    static Reader prepare(ModContainer mod, String path) throws IOException {
        if (path.indexOf(':') > 0) {
            ResourceLocation location = new ResourceLocation(path);
            InputStream input = Minecraft.getMinecraft()
                .getResourceManager()
                .getResource(location)
                .getInputStream();
            return () -> {
                try (InputStream stream = input) {
                    return ImageIO.read(stream);
                }
            };
        }

        // Many jars use the same root filenames. A classpath lookup could show another mod's icon.
        // A synthetic coremod container may have no jar. Use its named parent in that case.
        if (path.startsWith("@")) {
            int split = path.indexOf('/');
            if (split < 2) return () -> null;
            mod = Loader.instance()
                .getIndexedModList()
                .get(path.substring(1, split));
            if (mod == null) return () -> null;
            path = path.substring(split);
        }
        String name = StringUtils.removeStart(path, "/");
        File source = mod == null ? null : mod.getSource();
        return () -> readFile(source, name);
    }

    private static BufferedImage readFile(File source, String name) throws IOException {
        if (source == null || name.contains("..") || name.startsWith("/")) return null;
        if (source.isDirectory()) return ImageIO.read(new File(source, name));
        try (ZipFile jar = new ZipFile(source)) {
            ZipEntry entry = jar.getEntry(name);
            if (entry == null) return null;
            try (InputStream stream = jar.getInputStream(entry)) {
                return ImageIO.read(stream);
            }
        }
    }
}
