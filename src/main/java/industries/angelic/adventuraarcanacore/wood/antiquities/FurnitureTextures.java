package industries.angelic.adventuraarcanacore.wood.antiquities;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;

import cpw.mods.fml.common.Loader;
import industries.angelic.adventuraarcanacore.wood.WoodCatalog;
import industries.angelic.adventuraarcanacore.wood.WoodJoinery;

/** Both the block atlas and Antiquities' inventory renderer request these resources. */
public final class FurnitureTextures {

    private final Map<ResourceLocation, WoodCatalog.Entry> woods = new HashMap<>();
    private final Map<ResourceLocation, ResourceLocation> oakSheets = new HashMap<>();
    private final Map<ResourceLocation, ResourceLocation> spruceSheets = new HashMap<>();

    public FurnitureTextures() {
        for (WoodCatalog.Entry wood : WoodCatalog.entries()) {
            if (WoodJoinery.needsDoor(wood.key())) {
                for (String part : new String[] { "blocks/door_wood_upper", "blocks/door_wood_lower",
                    "items/door_wood" }) {
                    String path = "textures/" + part + ".png";
                    ResourceLocation file = new ResourceLocation(
                        "adventuraarcanacore",
                        path.replace("door_wood", wood.key() + "_door"));
                    woods.put(file, wood);
                    oakSheets.put(file, new ResourceLocation(path));
                }
            }
            if (Loader.isModLoaded("plantmegapack") && !wood.plankId()
                .startsWith("minecraft:planks@")) {
                for (int i = 0; i < 2; i++) {
                    ResourceLocation file = bracket("aac_bracket_" + wood.key(), i);
                    woods.put(file, wood);
                    oakSheets.put(file, bracket("wallBracketWoodOak", i));
                    spruceSheets.put(file, bracket("wallBracketWoodSpruce", i));
                }
            }
        }
        if (!Loader.isModLoaded("antiquities")) return;
        for (WoodCatalog.Entry wood : FurnitureWoods.WOODS) {
            String name = FurnitureWoods.name(wood);
            woods.put(path(name), wood);
            for (String part : new String[] { "chair", "table", "shelf", "jar", "rack" }) {
                ResourceLocation file = path(name + "_" + part);
                woods.put(file, wood);
                oakSheets.put(file, path("oak_" + part));
                spruceSheets.put(file, path("spruce_" + part));
            }
        }
    }

    private static ResourceLocation bracket(String name, int i) {
        return new ResourceLocation("plantmegapack", "textures/blocks/" + name + i + ".png");
    }

    private static ResourceLocation path(String name) {
        return new ResourceLocation("antiquities", "textures/blocks/" + name + ".png");
    }

    public boolean contains(ResourceLocation file) {
        return woods.containsKey(file);
    }

    public InputStream open(ResourceLocation file) throws IOException {
        IResourceManager resources = Minecraft.getMinecraft()
            .getResourceManager();
        ResourceLocation icon = new ResourceLocation(
            woods.get(file)
                .texture());
        ResourceLocation source = new ResourceLocation(
            icon.getResourceDomain(),
            "textures/blocks/" + icon.getResourcePath() + ".png");
        InputStream plank;
        try {
            plank = resources.getResource(source)
                .getInputStream();
        } catch (IOException missing) {
            // A removed source mod must not make saved furniture disappear.
            plank = resources.getResource(new ResourceLocation("textures/blocks/planks_oak.png"))
                .getInputStream();
        }
        ResourceLocation oakFile = oakSheets.get(file);
        if (oakFile == null) return plank;
        ResourceLocation spruceFile = spruceSheets.get(file);
        try (InputStream grain = plank;
            InputStream oak = resources.getResource(oakFile)
                .getInputStream();
            InputStream spruce = spruceFile == null ? null
                : resources.getResource(spruceFile)
                    .getInputStream()) {
            // Indexed PNGs cannot represent most of the other wood palettes.
            BufferedImage original = ImageIO.read(oak);
            int width = original.getWidth(), height = original.getHeight();
            BufferedImage sheet = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            sheet.setRGB(0, 0, width, height, original.getRGB(0, 0, width, height, null, 0, width), 0, width);
            FurniturePaint.apply(sheet, spruce == null ? null : ImageIO.read(spruce), ImageIO.read(grain));
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            ImageIO.write(sheet, "png", bytes);
            return new ByteArrayInputStream(bytes.toByteArray());
        }
    }
}
