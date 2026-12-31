package industries.angelic.adventuraarcanacore.wood;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.util.IIcon;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.adventuraarcanacore.core.PatchSwitches;

public final class WoodJoinery {

    private static final Map<String, Item> doors = new HashMap<>();
    private static final Map<String, Block> fences = new HashMap<>(), gates = new HashMap<>(),
        brackets = new HashMap<>();

    private WoodJoinery() {}

    public static boolean needsDoor(String key) {
        return switch (key) {
            case "silverbell", "amaranth", "tigerwood", "shadowwood", "fusewood", "wyvern_lair", "towerwood", "encased_towerwood", "alpha", "divine_oak", "golden_oak", "greatroot", "void", "wisproot", "nether", "legacy_nether", "witchfire_cypress" -> true;
            default -> false;
        };
    }

    // Keep registry names stable even if a recipe switch or source wood changes.
    public static void register() {
        Block oak = GameRegistry.findBlock("plantmegapack", "wallBracketWoodOak");
        try {
            // PMP checks for its exact bracket class when validating a hanging plant. Its constructor registers the
            // block.
            Constructor<? extends Block> bracket = oak == null ? null
                : oak.getClass()
                    .getConstructor(String.class, int.class);
            for (WoodCatalog.Entry wood : WoodCatalog.entries()) {
                String key = wood.key();
                if (needsDoor(key)) doors.put(key, new WoodDoor(key + "_door").item);
                if (wood.plankId()
                    .startsWith("TwilightForest:")) {
                    fences.put(key, registerFence(key + "_fence", new BlockFence(wood.texture(), Material.wood)));
                    gates.put(key, registerFence(key + "_fence_gate", new Gate(wood.texture())));
                }
                if (bracket != null && !wood.plankId()
                    .startsWith("minecraft:planks@")) {
                    Block block = bracket.newInstance("aac_bracket_" + key, 0);
                    brackets.put(key, block.setCreativeTab(null));
                }
            }
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Cannot register Plant Mega Pack wall brackets", ex);
        }
    }

    private static Block registerFence(String id, Block block) {
        block.setBlockName("adventuraarcanacore." + id)
            .setCreativeTab(null)
            .setHardness(2F)
            .setResistance(5F)
            .setStepSound(Block.soundTypeWood);
        block.setHarvestLevel("axe", 0);
        GameRegistry.registerBlock(block, id);
        return block;
    }

    @SuppressWarnings("unchecked")
    public static void install() {
        List<IRecipe> recipes = CraftingManager.getInstance()
            .getRecipeList();
        List<IRecipe> additions = new ArrayList<>();
        if (Loader.isModLoaded("Natura")) NaturaNames.install();
        for (WoodCatalog.Entry wood : WoodCatalog.entries()) {
            ItemStack plank = wood.plank();
            if (plank == null) continue;
            String key = wood.key();
            ItemStack slab = WoodCatalog.slab(wood);
            WoodTab.add(wood, plank);
            WoodTab.add(wood, slab);
            if (PatchSwitches.enabled("woodDoors")) door(wood, plank, recipes, additions);
            if (PatchSwitches.enabled("twilightFences") && fences.containsKey(key)) {
                ItemStack fence = expose(wood, fences.get(key), 3, "fenceWood");
                ItemStack gate = expose(wood, gates.get(key), 1, "fenceGateWood");
                additions.add(new ShapedOreRecipe(fence, "PTP", "PTP", 'P', plank, 'T', "stickWood"));
                additions.add(new ShapedOreRecipe(gate, "TPT", "TPT", 'P', plank, 'T', "stickWood"));
            }
            if (PatchSwitches.enabled("plantWoodBrackets") && slab != null) {
                Block bracket = brackets.get(key);
                if (bracket != null) {
                    bracket.setCreativeTab(WoodTab.or(CreativeTabs.tabDecorations));
                    ItemStack out = new ItemStack(bracket);
                    WoodTab.add(wood, out);
                    additions.add(new ShapedOreRecipe(out, "ST ", " T ", "   ", 'S', slab, 'T', "stickWood"));
                } else if (plank.getItem() == Item.getItemFromBlock(Blocks.planks)) {
                    String[] vanilla = { "Oak", "Spruce", "Birch", "Jungle", "Acacia", "DarkOak" };
                    Block nativeBlock = GameRegistry
                        .findBlock("plantmegapack", "wallBracketWood" + vanilla[plank.getItemDamage()]);
                    if (nativeBlock != null) WoodTab.add(wood, new ItemStack(nativeBlock));
                }
            }
        }
        recipes.addAll(0, additions);
    }

    private static ItemStack expose(WoodCatalog.Entry wood, Block block, int count, String ore) {
        block.setCreativeTab(WoodTab.or(CreativeTabs.tabRedstone));
        ItemStack out = new ItemStack(block, count);
        OreDictionary.registerOre(ore, block);
        WoodTab.add(wood, out);
        return out;
    }

    private static void door(WoodCatalog.Entry wood, ItemStack plank, List<IRecipe> recipes, List<IRecipe> additions) {
        String key = wood.key();
        if ("oak".equals(key)) {
            WoodTab.add(wood, new ItemStack(Items.wooden_door));
            return;
        }
        // Reuse native recipes, including their original yields. Skyroot also has an earlier oak conversion.
        for (int i = 0; i < recipes.size(); i++) {
            IRecipe recipe = recipes.get(i);
            Object[] inputs;
            if (recipe instanceof ShapedRecipes shaped) inputs = shaped.recipeItems;
            else if (recipe instanceof ShapedOreRecipe ore) inputs = ore.getInput();
            else continue;
            if (inputs == null || inputs.length != 6 || !WoodCatalog.samePlanks(inputs, plank)) continue;
            ItemStack out = recipe.getRecipeOutput();
            if (out == null || out.getItem() == null || out.getItem() == Items.wooden_door) continue;
            String id = Item.itemRegistry.getNameForObject(out.getItem())
                .toLowerCase(Locale.ROOT);
            if (!id.contains("door") || id.contains("trapdoor")) continue;
            WoodTab.add(wood, out);
            if ("skyroot".equals(key)) additions.add(recipes.remove(i));
            return;
        }
        Item item = doors.get(key);
        if (item != null) {
            item.setCreativeTab(WoodTab.or(CreativeTabs.tabRedstone));
            OreDictionary.registerOre("doorWood", item);
        } else if (wood.plankId()
            .startsWith("BiomesOPlenty:planks@")) {
                String name = switch (key) {
                    case "sacred_oak" -> "sacredoak";
                    case "dark_wood" -> "dark";
                    default -> key;
                };
                item = GameRegistry.findItem("etfuturum", "bop_" + name + "_door");
            }
        if (item == null) return;
        ItemStack out = new ItemStack(
            item,
            wood.plankId()
                .startsWith("Natura:") ? 1 : 3);
        WoodTab.add(wood, out);
        additions.add(new ShapedOreRecipe(out, "PP", "PP", "PP", 'P', plank));
    }

    private static final class Gate extends BlockFenceGate {

        private final String texture;

        Gate(String texture) {
            this.texture = texture;
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void registerBlockIcons(IIconRegister icons) {
            blockIcon = icons.registerIcon(texture);
        }

        @Override
        @SideOnly(Side.CLIENT)
        public IIcon getIcon(int side, int meta) {
            return blockIcon;
        }
    }
}
