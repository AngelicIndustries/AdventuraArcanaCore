package industries.angelic.adventuraarcanacore.wood;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.adventuraarcanacore.AdventuraArcanaCore;

/** Legacy blocks keep their IDs. Only exact ingredient stacks and products listed in wood_products.txt change. */
public final class WoodFamilies {

    private static final String FILE = "/assets/adventuraarcanacore/wood_products.txt";
    private static final List<ItemStack> HIDDEN = new ArrayList<>();
    private final Map<Item, Map<Integer, Rule>> rules = new HashMap<>();

    private static final class Rule {

        final String kind;
        final ItemStack target;

        Rule(String kind, ItemStack target) {
            this.kind = kind;
            this.target = target;
        }
    }

    private WoodFamilies() {}

    public static void install() {
        WoodFamilies woods = new WoodFamilies();
        woods.read();
        if (woods.rules.isEmpty()) return;
        woods.rewrite();
        MinecraftForge.EVENT_BUS.register(woods);
    }

    public static List<ItemStack> hidden() {
        return HIDDEN;
    }

    private void read() {
        boolean bamboo = GameRegistry.findItem("Growthcraft|Bamboo", "grc.bambooBlock") != null;
        try (BufferedReader reader = new BufferedReader(
            new InputStreamReader(WoodFamilies.class.getResourceAsStream(FILE), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split(" ");
                if ("retire".equals(parts[0]) && !bamboo) continue;
                ItemStack target = parts[1].equals("-") ? null : parse(parts[1]);
                if (target == null && !parts[1].equals("-")) continue;
                Rule rule = new Rule(parts[0], target);
                for (int i = 2; i < parts.length; i++) {
                    ItemStack old = parse(parts[i]);
                    if (old == null) continue;
                    rules.computeIfAbsent(old.getItem(), ignored -> new HashMap<>())
                        .put(old.getItemDamage(), rule);
                    HIDDEN.add(old);
                }
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Cannot read " + FILE, ex);
        }
    }

    private static ItemStack parse(String spec) {
        int split = spec.lastIndexOf('@');
        Item item = (Item) Item.itemRegistry.getObject(spec.substring(0, split));
        return item == null ? null : new ItemStack(item, 1, Integer.parseInt(spec.substring(split + 1)));
    }

    private Rule rule(ItemStack stack) {
        if (stack == null || stack.hasTagCompound()) return null;
        Map<Integer, Rule> byMeta = rules.get(stack.getItem());
        if (byMeta == null) return null;
        int meta = stack.getItemDamage();
        // A Biomic plank occupies its own ID and its recipes take any damage value. Never broaden shared IDs.
        if (meta == OreDictionary.WILDCARD_VALUE && !stack.getItem()
            .getHasSubtypes()) meta = 0;
        return byMeta.get(meta);
    }

    private static String key(ItemStack stack) {
        return Item.itemRegistry.getNameForObject(stack.getItem()) + "@" + stack.getItemDamage();
    }

    @SuppressWarnings("unchecked")
    private void rewrite() {
        List<IRecipe> recipes = CraftingManager.getInstance()
            .getRecipeList();
        Set<String> outputs = new HashSet<>();
        for (IRecipe recipe : recipes) {
            ItemStack stack = recipe.getRecipeOutput();
            if (stack != null && stack.getItem() != null) outputs.add(key(stack));
        }
        int before = recipes.size();
        List<IRecipe> specific = new ArrayList<>();
        for (Iterator<IRecipe> it = recipes.iterator(); it.hasNext();) {
            IRecipe recipe = it.next();
            ItemStack out = recipe.getRecipeOutput();
            if (out == null || out.getItem() == null) continue;
            List<Object> inputs = ingredients(recipe);
            if (inputs.stream()
                .anyMatch(this::retired)) {
                it.remove();
                continue;
            }
            Rule rule = rule(out);
            if (rule != null) {
                // Keep all log conversions. When no recipe exists for a preferred part, transfer the first one.
                if ("retire".equals(rule.kind) || ("part".equals(rule.kind) && !outputs.add(key(rule.target)))) {
                    it.remove();
                    continue;
                }
                out.func_150996_a(rule.target.getItem());
                out.setItemDamage(rule.target.getItemDamage());
            }
            if (replace(inputs)) {
                // Keep the species recipe ahead of the generic plankWood fallback.
                specific.add(recipe);
                it.remove();
            }
        }
        recipes.addAll(0, specific);
        AdventuraArcanaCore.LOG.info(
            "Wood families: {} legacy stacks, {} redundant recipes, {} redirected recipes",
            HIDDEN.size(),
            before - recipes.size(),
            specific.size());
    }

    /** Ore lists belong to Forge. Only rewrite the recipe's own exact stacks. */
    @SuppressWarnings("unchecked")
    private static List<Object> ingredients(IRecipe recipe) {
        if (recipe instanceof ShapedRecipes shaped) return Arrays.asList((Object[]) shaped.recipeItems);
        if (recipe instanceof ShapedOreRecipe shaped) return Arrays.asList(shaped.getInput());
        if (recipe instanceof ShapelessRecipes shapeless) return (List<Object>) (List<?>) shapeless.recipeItems;
        if (recipe instanceof ShapelessOreRecipe shapeless) return shapeless.getInput();
        return Collections.emptyList();
    }

    private boolean retired(Object input) {
        if (!(input instanceof ItemStack old)) return false;
        Rule rule = rule(old);
        return rule != null && "retire".equals(rule.kind);
    }

    private boolean replace(List<Object> ingredients) {
        boolean changed = false;
        for (int i = 0; i < ingredients.size(); i++) {
            if (!(ingredients.get(i) instanceof ItemStack old)) continue;
            ItemStack replacement = preferred(old);
            if (old != replacement) {
                ingredients.set(i, replacement);
                changed = true;
            }
        }
        return changed;
    }

    private ItemStack preferred(ItemStack old) {
        Rule rule = rule(old);
        if (rule == null || rule.target == null) return old;
        ItemStack copy = rule.target.copy();
        copy.stackSize = old.stackSize;
        return copy;
    }

    @SubscribeEvent
    public void onHarvest(BlockEvent.HarvestDropsEvent event) {
        event.drops.replaceAll(this::preferred);
    }
}
