package industries.angelic.adventuraarcanacore.wood;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.imageio.ImageIO;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.data.IMetadataSection;
import net.minecraft.client.resources.data.IMetadataSerializer;
import net.minecraft.util.ResourceLocation;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.ObfuscationReflectionHelper;
import industries.angelic.adventuraarcanacore.AdventuraArcanaCore;
import industries.angelic.adventuraarcanacore.core.PatchSwitches;
import industries.angelic.adventuraarcanacore.util.SpritePixels;
import industries.angelic.adventuraarcanacore.wood.antiquities.FurnitureTextures;

/** Supply the actual PNGs as well as atlas sprites. BiblioCraft reads plank files directly. */
public final class WoodFinishes implements IResourcePack {

    private static final String NATURA = "natura:textures/blocks/eucalyptus_planks.png";
    private static final String BIOMIC = "biomic:textures/blocks/ru/eucalyptus_planks.png";
    private final Map<ResourceLocation, byte[]> files = new HashMap<>();

    private final FurnitureTextures furniture = new FurnitureTextures();

    public static void install() {
        WoodFinishes pack = new WoodFinishes();
        try {
            if (PatchSwitches.enabled("preferredHarvests") && Loader.isModLoaded("saltymod")) pack.files.put(
                new ResourceLocation("saltymod:lang/en_US.lang"),
                "item.onion.name=Wild Onion\n".getBytes(java.nio.charset.StandardCharsets.UTF_8));
            if (PatchSwitches.enabled("preferredMaterials") && Loader.isModLoaded("VillageNames")
                && Loader.isModLoaded("etfuturum"))
                pack.files.put(
                    new ResourceLocation("villagenames:lang/en_US.lang"),
                    "tile.sponge.name=Sponge\n".getBytes(java.nio.charset.StandardCharsets.UTF_8));
            if (PatchSwitches.enabled("naturaWorkbenchTools") && Loader.isModLoaded("Natura")) pack.ironTools();
            if (PatchSwitches.enabled("woodFinishes") && Loader.isModLoaded("Natura")) {
                for (String domain : new String[] { "natura", "bibliocraft", "grcbees", "storagedrawersnatura" }) {
                    byte[] lang = source("adventuraarcanacore:shadowwood/" + domain + ".lang");
                    if (lang != null) pack.files.put(new ResourceLocation(domain + ":lang/en_US.lang"), lang);
                }
                if (Loader.isModLoaded("biomic")) pack.eucalyptus();
            }
            if (PatchSwitches.enabled("woodFinishes") && Loader.isModLoaded("Growthcraft|Bamboo")) {
                byte[] bamboo = source("grcbamboo:textures/blocks/block.png");
                if (bamboo != null) {
                    pack.files.put(new ResourceLocation("biomesoplenty:textures/blocks/bamboothatching.png"), bamboo);
                    pack.files.put(new ResourceLocation("minecraft:textures/blocks/bamboo_planks.png"), bamboo);
                }
            }
        } catch (IOException ex) {
            AdventuraArcanaCore.LOG.warn("Could not load wood finishes", ex);
        }
        List<IResourcePack> defaults = ObfuscationReflectionHelper
            .getPrivateValue(Minecraft.class, Minecraft.getMinecraft(), "defaultResourcePacks", "field_110449_ao");
        defaults.add(pack);
    }

    private static byte[] read(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int length;
        while ((length = in.read(buffer)) != -1) out.write(buffer, 0, length);
        return out.toByteArray();
    }

    private static byte[] source(String name) throws IOException {
        try (InputStream in = WoodFinishes.class.getResourceAsStream("/assets/" + name.replace(':', '/'))) {
            return in == null ? null : read(in);
        }
    }

    private void ironTools() throws IOException {
        // Match only Natura's metal shades. Darkwood and Fusewood also have blue grain.
        Map<Integer, Integer> metal = new HashMap<>();
        metal.put(0xFF5656ED, 0xFFB5B5B5);
        metal.put(0xFF5757ED, 0xFFB5B5B5);
        metal.put(0xFF6868F2, 0xFFD8D8D8);
        metal.put(0xFF6868F3, 0xFFD8D8D8);
        metal.put(0xFF7D7DFB, 0xFFFFFFFF);
        metal.put(0xFF2A2ACE, 0xFFD8D8D8);
        metal.put(0xFF2E2E9C, 0xFFB5B5B5);
        for (String wood : new String[] { "bloodwood", "darkwood", "fusewood", "ghostwood" }) {
            String path = "natura:textures/blocks/" + wood + "_workbench_";
            paint(path + "face.png", metal);
            paint(path + "side.png", metal);
        }
    }

    private void eucalyptus() throws IOException {
        byte[] grain = source(NATURA);
        byte[] colors = source(BIOMIC);
        if (grain == null || colors == null) return;
        Map<Integer, Integer> palette = palette(
            ImageIO.read(new ByteArrayInputStream(grain)),
            ImageIO.read(new ByteArrayInputStream(colors)));
        paint(NATURA, palette);
        files.put(new ResourceLocation(BIOMIC), files.get(new ResourceLocation(NATURA)));
        for (String part : new String[] { "bookshelf", "door_bottom", "door_top", "ladder", "trapdoor",
            "workbench_face", "workbench_side", "workbench_top" })
            paint("natura:textures/blocks/eucalyptus_" + part + ".png", palette);
        for (String part : new String[] { "desk", "table" })
            paint("bibliocraft:textures/naturawoods/" + part + "_nat_eucalyptus.png", palette);
        for (String part : new String[] { "front_1", "front_2", "front_4", "side", "side_h", "side_v", "sort", "trim" })
            paint("storagedrawersnatura:textures/blocks/drawers_eucalyptus_" + part + ".png", palette);
        for (String part : new String[] { "top", "side", "side_honey", "bottom" })
            paint("grcbees:textures/blocks/beebox/natura/eucalyptus/" + part + ".png", palette);
    }

    private static Integer[] shades(BufferedImage image) {
        int w = image.getWidth();
        int h = image.getHeight();
        return Arrays.stream(image.getRGB(0, 0, w, h, null, 0, w))
            .distinct()
            .boxed()
            .sorted(java.util.Comparator.comparingDouble(SpritePixels::luminance))
            .toArray(Integer[]::new);
    }

    /** Map the ordered shades once. Only pixels from the plank palette change on a workbench or bookshelf. */
    static Map<Integer, Integer> palette(BufferedImage grain, BufferedImage colors) {
        Integer[] from = shades(grain);
        Integer[] to = shades(colors);
        Map<Integer, Integer> palette = new HashMap<>();
        for (int i = 0; i < from.length; i++) {
            int rank = Math.round((float) i * (to.length - 1) / Math.max(1, from.length - 1));
            palette.put(from[i], to[rank]);
        }
        return palette;
    }

    private void paint(String name, Map<Integer, Integer> palette) throws IOException {
        byte[] bytes = source(name);
        if (bytes == null) return;
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(bytes));
        BufferedImage result = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int color = image.getRGB(x, y);
                result.setRGB(x, y, palette.getOrDefault(color, color));
            }
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(result, "png", out);
        files.put(new ResourceLocation(name), out.toByteArray());
    }

    @Override
    public InputStream getInputStream(ResourceLocation location) throws IOException {
        if (furniture.contains(location)) return furniture.open(location);
        byte[] bytes = files.get(location);
        if (bytes == null) throw new FileNotFoundException(location.toString());
        return new ByteArrayInputStream(bytes);
    }

    @Override
    public boolean resourceExists(ResourceLocation location) {
        return files.containsKey(location) || furniture.contains(location);
    }

    @Override
    public Set<String> getResourceDomains() {
        Set<String> domains = new HashSet<>();
        for (ResourceLocation location : files.keySet()) domains.add(location.getResourceDomain());
        domains.add("adventuraarcanacore");
        if (Loader.isModLoaded("antiquities")) domains.add("antiquities");
        if (Loader.isModLoaded("plantmegapack")) domains.add("plantmegapack");
        return domains;
    }

    @Override
    public IMetadataSection getPackMetadata(IMetadataSerializer serializer, String section) {
        return null;
    }

    @Override
    public BufferedImage getPackImage() {
        return null;
    }

    @Override
    public String getPackName() {
        return "Adventura Arcana wood finishes";
    }
}
