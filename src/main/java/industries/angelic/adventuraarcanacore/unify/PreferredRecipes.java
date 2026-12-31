package industries.angelic.adventuraarcanacore.unify;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import industries.angelic.adventuraarcanacore.AdventuraArcanaCore;

/** Keep alternate ways to make the same item, including Pam's separate workstation recipes. */
final class PreferredRecipes {

    private final List<ItemStack> onions;
    private final Item sapling;
    int changes;

    PreferredRecipes(List<ItemStack> onions, Item sapling) {
        this.onions = onions;
        this.sapling = sapling;
    }

    private boolean onion(ItemStack stack) {
        if (stack == null) return false;
        for (ItemStack onion : onions) if (onion.isItemEqual(stack)) return true;
        return false;
    }

    @SuppressWarnings("unchecked")
    private static List<Object> inputs(IRecipe recipe) {
        if (recipe instanceof ShapedRecipes shaped) return Arrays.asList((Object[]) shaped.recipeItems);
        if (recipe instanceof ShapelessRecipes shapeless) return (List<Object>) (List<?>) shapeless.recipeItems;
        if (recipe instanceof ShapedOreRecipe shaped) return Arrays.asList(shaped.getInput());
        if (recipe instanceof ShapelessOreRecipe shapeless) return shapeless.getInput();
        return Collections.emptyList();
    }

    private static boolean redirect(ItemStack stack) {
        ItemStack to = PreferredStacks.preferred(stack);
        if (to == stack) return false;
        stack.func_150996_a(to.getItem());
        stack.setItemDamage(to.getItemDamage());
        return true;
    }

    void crafting(List<IRecipe> recipes) {
        for (ListIterator<IRecipe> it = recipes.listIterator(); it.hasNext();) {
            IRecipe recipe = it.next();
            ItemStack result = recipe.getRecipeOutput();
            if (result == null || result.getItem() == null) continue;
            if (result.getItem() == sapling) {
                it.remove();
                continue;
            }
            List<Object> in = inputs(recipe);
            boolean changed = redirect(result);
            boolean replaceOnion = false;
            boolean changedInput = false;
            for (int i = 0; i < in.size(); i++) {
                if (!(in.get(i) instanceof ItemStack old)) continue;
                ItemStack next = PreferredStacks.preferred(old);
                if (next != old) {
                    in.set(i, next);
                    changedInput = true;
                }
                if (onion(next)) replaceOnion = true;
            }
            if (changed || changedInput || replaceOnion) changes++;
            if (changedInput) {
                String id = Item.itemRegistry.getNameForObject(result.getItem());
                // One grain already makes Natura seed. A pinch and a steak already make Wild Mobs salted venison.
                if (("harvestcraft:barleyseedItem".equals(id) && in.size() == 1)
                    || ("saltymod:tf_salt_cooked_venison".equals(id) && in.size() == 2)) {
                    List<ItemStack> batch = new ArrayList<>();
                    for (Object o : in) {
                        ItemStack s = (ItemStack) o;
                        batch.add(s);
                        batch.add(s.copy());
                    }
                    ItemStack two = result.copy();
                    two.stackSize *= 2;
                    it.set(new ShapelessRecipes(two, batch));
                    continue;
                }
            }
            if (!replaceOnion) continue;
            // Forge accepts a list of alternatives in each slot. Convert the vanilla crate and pickle recipes first.
            if (recipe instanceof ShapedRecipes && in.size() == 9
                && in.stream()
                    .allMatch(o -> o instanceof ItemStack s && onion(s))) {
                recipe = new ShapedOreRecipe(result, "ooo", "ooo", "ooo", 'o', onions.get(0));
                it.set(recipe);
            } else if (recipe instanceof ShapelessRecipes) {
                recipe = new ShapelessOreRecipe(result, in.toArray());
                it.set(recipe);
            }
            if (recipe instanceof ShapedOreRecipe || recipe instanceof ShapelessOreRecipe) {
                List<Object> slots = inputs(recipe);
                for (int i = 0; i < slots.size(); i++)
                    if (slots.get(i) instanceof ItemStack s && onion(s)) slots.set(i, onions);
            }
        }
    }

    // Keep old furnace inputs valid and give the native cooking recipe priority when both exist.
    <T> void cooking(Map<ItemStack, T> map) {
        for (Map.Entry<ItemStack, T> entry : new ArrayList<>(map.entrySet())) {
            T value = entry.getValue();
            if (value instanceof ItemStack stack) redirect(stack);
            if (value instanceof ItemStack[]stacks) for (ItemStack stack : stacks) redirect(stack);
            ItemStack input = entry.getKey(), target = PreferredStacks.preferred(input);
            if (target != input) add(map, target, value);
            if (onion(target)) for (ItemStack alternative : onions) add(map, alternative, value);
        }
    }

    private static <T> void add(Map<ItemStack, T> map, ItemStack target, T value) {
        for (ItemStack s : map.keySet()) if (OreDictionary.itemMatches(s, target, false)) return;
        map.put(target.copy(), value);
    }

    // Optional. The GTNH fork exposes these recipe tables publicly but is absent from AAC's classpath.
    @SuppressWarnings("unchecked")
    void harvestCraft() {
        for (String tool : new String[] { "Pot", "CuttingBoard" }) try {
            Object manager = instance("CraftingManagerPam" + tool, "getInstance");
            crafting(
                (List<IRecipe>) manager.getClass()
                    .getMethod("getRecipeList")
                    .invoke(manager));
        } catch (ReflectiveOperationException e) {
            warn(tool, e);
        }
        for (String tool : new String[] { "Oven", "Churn", "Quern", "Grinder", "Presser" }) try {
            String op = tool.equals("Grinder") ? "Grinding" : tool.equals("Presser") ? "Pressing" : "Smelting";
            Object machine = instance(tool + "Recipes", op.toLowerCase(java.util.Locale.ROOT));
            Map<ItemStack, Object> recipes = (Map<ItemStack, Object>) machine.getClass()
                .getMethod("get" + op + "List")
                .invoke(machine);
            if (tool.equals("Oven")) {
                // Pam cooks her catfish into vanilla fish. Mob Rewind has a distinct cooked catfish.
                ItemStack pam = PreferredStacks.parse("harvestcraft:catfishrawItem@0");
                ItemStack fish = PreferredStacks.preferred(pam);
                if (fish != pam) {
                    ItemStack cooked = FurnaceRecipes.smelting()
                        .getSmeltingResult(fish);
                    if (cooked != null) add(recipes, fish, cooked.copy());
                }
            }
            cooking(recipes);
        } catch (ReflectiveOperationException e) {
            warn(tool, e);
        }
        for (String type : new String[] { "ANIMAL", "FISH" }) try {
            Map<?, ?> traps = (Map<?, ?>) Class.forName("com.pam.harvestcraft.TrapRecipes")
                .getField(type + "_TRAP_RECIPES")
                .get(null);
            for (Object list : traps.values()) for (Object item : (List<?>) list) redirect(
                (ItemStack) item.getClass()
                    .getField("stack")
                    .get(item));
        } catch (ReflectiveOperationException e) {
            warn(type + " traps", e);
        }
    }

    private static Object instance(String type, String getter) throws ReflectiveOperationException {
        return Class.forName("com.pam.harvestcraft." + type)
            .getMethod(getter)
            .invoke(null);
    }

    private static void warn(String table, ReflectiveOperationException e) {
        AdventuraArcanaCore.LOG.warn("Could not update HarvestCraft recipes for " + table, e);
    }
}
