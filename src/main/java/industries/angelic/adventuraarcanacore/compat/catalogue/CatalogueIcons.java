package industries.angelic.adventuraarcanacore.compat.catalogue;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;

import org.apache.commons.lang3.StringUtils;

import com.cleanroommc.catalogue.Catalogue;
import com.cleanroommc.catalogue.client.ImageInfo;
import com.cleanroommc.catalogue.client.data.IModData;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.ModContainer;
import industries.angelic.adventuraarcanacore.core.PatchSwitches;

/** Only a visible row starts a read or uploads a finished thumbnail. Catalogue owns the resulting texture. */
public final class CatalogueIcons {

    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "AAC Catalogue images");
        thread.setDaemon(true);
        return thread;
    });
    private static Map<String, Item> firstItems;

    // Client thread only. Catalogue caches the first matching item per mod for the lifetime of the client.
    public static Iterator<Item> firstItem(String id, Supplier<Iterator<?>> registry) {
        if (firstItems == null) {
            Map<String, Item> index = new HashMap<>();
            Iterator<?> entries = registry.get();
            while (entries.hasNext()) {
                if (!(entries.next() instanceof Item item)) continue;
                String name = Item.itemRegistry.getNameForObject(item);
                int colon = name == null ? -1 : name.indexOf(':');
                if (colon > 0) index.putIfAbsent(name.substring(0, colon), item);
            }
            firstItems = index;
        }
        Item item = firstItems.get(id);
        return item == null ? Collections.emptyIterator()
            : Collections.singleton(item)
                .iterator();
    }

    private static final AtomicInteger queued = new AtomicInteger();
    private static final Map<String, CatalogueIcons> loading = new HashMap<>();
    private final ArrayDeque<String> paths = new ArrayDeque<>();
    private final String fallback;
    private CompletableFuture<BufferedImage> pending;

    private CatalogueIcons(IModData data) {
        String icon = data.getImageIcon();
        String banner = data.getBanner();
        fallback = PatchSwitches.enabled("catalogueMetadata") && StringUtils.isBlank(data.getItemIcon())
            ? CatalogueMetadata.get(data.getModId(), "imageIcon")
            : null;
        add(icon);
        add(fallback);
        add(banner);
    }

    private void add(String path) {
        if (StringUtils.isNotBlank(path) && !paths.contains(path)) paths.add(path);
    }

    public static boolean resolve(IModData data, Map<String, ImageInfo> icons, ImageInfo banner) {
        String id = data.getModId();
        CatalogueIcons job = loading.computeIfAbsent(id, ignored -> new CatalogueIcons(data));
        if (job.pending != null) {
            if (!job.pending.isDone()) return false;
            BufferedImage image = job.pending.isCompletedExceptionally() ? null : job.pending.getNow(null);
            job.pending = null;
            if (image != null) {
                TextureManager textures = Minecraft.getMinecraft()
                    .getTextureManager();
                ResourceLocation key = Catalogue.resource("icon/" + id);
                textures.loadTexture(key, new DynamicTexture(image));
                icons.put(
                    id,
                    new ImageInfo(key, image.getWidth(), image.getHeight(), () -> textures.deleteTexture(key)));
                loading.remove(id);
                return true;
            }
        }

        while (!job.paths.isEmpty()) {
            // Bound open streams and avoid queuing a long backlog when the scrollbar jumps.
            if (queued.get() >= 10) return false;
            String path = job.paths.remove();
            ModContainer owner = Loader.instance()
                .getIndexedModList()
                .get(id);
            try {
                CatalogueImages.Reader reader = CatalogueImages.prepare(owner, path);
                boolean fit = path.equals(job.fallback);
                queued.incrementAndGet();
                job.pending = CompletableFuture.supplyAsync(() -> {
                    try {
                        BufferedImage image = reader.read();
                        if (image == null || (!fit && image.getWidth() != image.getHeight())) return null;
                        return CatalogueImages.fit(image, true);
                    } catch (IOException | RuntimeException | LinkageError e) {
                        Catalogue.LOG.debug("Could not decode Catalogue icon for " + id, e);
                        return null;
                    } finally {
                        queued.decrementAndGet();
                    }
                }, WORKER);
                return false;
            } catch (IOException | RuntimeException e) {
                Catalogue.LOG.debug("Could not open Catalogue icon for " + id, e);
            }
        }

        // Catalogue distinguishes an absent key from a cached miss, which selects its item renderer.
        icons.put(id, banner != null && banner.width() == banner.height() ? banner : null);
        loading.remove(id);
        return true;
    }

    // Wawel Auth's LoadingSpinner, with the same clockwise arc and fading tail.
    private static final int[][] RING = { { 3, 0 }, { 4, 0 }, { 5, 1 }, { 6, 2 }, { 6, 3 }, { 6, 4 }, { 5, 5 },
        { 4, 6 }, { 3, 6 }, { 2, 6 }, { 1, 5 }, { 0, 4 }, { 0, 3 }, { 0, 2 }, { 1, 1 }, { 2, 0 } };

    public static void spinner(int centerX, int centerY) {
        long now = Minecraft.getSystemTime();
        for (int i = 0; i < 11; i++) {
            int[] p = RING[(int) ((now / 60 + 16 - i) % 16)];
            int x = centerX - 3 + p[0], y = centerY - 3 + p[1];
            Gui.drawRect(x, y, x + 1, y + 1, (255 * (11 - i) / 11 << 24) | 0xFFFFFF);
        }
    }
}
