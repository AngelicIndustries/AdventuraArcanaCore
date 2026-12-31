package industries.angelic.adventuraarcanacore.wood.drawers;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.oredict.ShapedOreRecipe;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.adventuraarcanacore.wood.WoodCatalog;
import industries.angelic.adventuraarcanacore.wood.WoodTab;

/** Use existing drawer blocks, including the native framing table format for additional woods. */
public final class WoodDrawers {

    private static final String MOD = "StorageDrawers";
    private static final List<Runnable> REMAPS = new ArrayList<>();
    private final Map<Item, Form> frames = new IdentityHashMap<>();
    private final Map<String, WoodCatalog.Entry> materials = new HashMap<>();

    private WoodDrawers() {}

    enum Form {

        ONE("fullDrawers1", "fullCustom1", "ppp", " c "),
        TWO("fullDrawers2", "fullCustom2", "pcp", "ppp"),
        FOUR("fullDrawers4", "fullCustom4", "cpc", "ppp"),
        HALF_TWO("halfDrawers2", "halfCustom2", "pcp", "ppp"),
        HALF_FOUR("halfDrawers4", "halfCustom4", "cpc", "ppp"),
        TRIM("trim", "trimCustom", "cpc", "ppp");

        final String id, frame, outer, middle;

        Form(String id, String frame, String outer, String middle) {
            this.id = id;
            this.frame = frame;
            this.outer = outer;
            this.middle = middle;
        }

        boolean half() {
            return this == HALF_TWO || this == HALF_FOUR;
        }

        ShapedOreRecipe recipe(ItemStack output, ItemStack ingredient) {
            return new ShapedOreRecipe(
                output,
                outer,
                middle,
                outer,
                'p',
                ingredient,
                'c',
                this == TRIM ? "stickWood" : "chestWood");
        }
    }

    @SuppressWarnings("unchecked")
    public static void register() {
        List<IRecipe> recipes = CraftingManager.getInstance()
            .getRecipeList();
        Map<Form, Integer> counts = new EnumMap<>(Form.class);
        Set<String> existing = new HashSet<>();
        int insert = recipes.size();
        // Follow the installed oak recipes for enabled forms and configured yields. The GTNH
        // pack API can register BoP and Natura blocks but skip their recipes due to its Chisel gate.
        int index = 0;
        for (IRecipe recipe : recipes) {
            ItemStack output = recipe.getRecipeOutput();
            if (output != null && !output.hasTagCompound()) {
                String id = Item.itemRegistry.getNameForObject(output.getItem());
                if (id != null && id.startsWith(MOD)) {
                    existing.add(id + "@" + output.getItemDamage());
                    if (output.getItemDamage() == 0 && recipe instanceof ShapedOreRecipe) {
                        for (Form form : Form.values()) {
                            if (!id.equals(MOD + ":" + form.id)) continue;
                            counts.putIfAbsent(form, output.stackSize);
                            insert = Math.min(insert, index);
                        }
                    }
                }
            }
            index++;
        }

        WoodDrawers drawers = new WoodDrawers();
        List<IRecipe> additions = new ArrayList<>();
        for (WoodCatalog.Entry wood : WoodCatalog.entries()) {
            ItemStack plank = wood.plank();
            if (plank == null) continue;
            ItemStack nativeDrawer = wood.drawer();
            ItemStack slab = WoodCatalog.slab(wood);
            for (Form form : counts.keySet()) {
                ItemStack ingredient = form.half() ? slab : plank;
                if (ingredient == null) continue;
                int count = counts.get(form);
                if (nativeDrawer != null) {
                    String drawerId = Item.itemRegistry.getNameForObject(nativeDrawer.getItem());
                    String id = drawerId.substring(0, drawerId.indexOf(':') + 1) + form.id;
                    int meta = nativeDrawer.getItemDamage();
                    Item item = (Item) Item.itemRegistry.getObject(id);
                    if (item == null) continue;
                    WoodTab.add(wood, new ItemStack(item, 1, meta));
                    if (!existing.add(id + "@" + meta)) continue;
                    additions.add(form.recipe(new ItemStack(item, count, meta), ingredient));
                } else {
                    Item frame = GameRegistry.findItem(MOD, form.frame);
                    if (frame == null) continue;
                    drawers.frames.put(frame, form);
                    drawers.materials.put(wood.plankId(), wood);
                    IRecipe recipe = form.recipe(new ItemStack(frame, count, 0), ingredient);
                    WoodTab.add(wood, recipe.getRecipeOutput());
                    REMAPS.add(
                        () -> recipe.getRecipeOutput()
                            .setTagCompound(finish(plank.writeToNBT(new NBTTagCompound()), form)));
                    additions.add(recipe);
                }
            }
        }
        remap();
        // Mixed woods keep the generic fallback. Single-species recipes must match first.
        recipes.addAll(insert, additions);
        if (!drawers.frames.isEmpty() && FMLCommonHandler.instance()
            .getSide()
            .isClient()) MinecraftForge.EVENT_BUS.register(drawers);
    }

    /** Forge remaps registry IDs when a world opens. The nested material stacks use numeric IDs. */
    public static void remap() {
        REMAPS.forEach(Runnable::run);
    }

    static NBTTagCompound finish(NBTTagCompound plank, Form form) {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setTag("MatS", plank);
        tag.setTag("MatT", plank.copy());
        if (form != Form.TRIM) tag.setTag("MatF", plank.copy());
        return tag;
    }

    static NBTTagCompound uniformMaterial(NBTTagCompound tag, Form form) {
        if (tag == null || !tag.hasKey("MatS", 10)) return null;
        NBTTagCompound material = tag.getCompoundTag("MatS");
        if (!material.equals(tag.getTag("MatT"))) return null;
        if (form != Form.TRIM && !material.equals(tag.getTag("MatF"))) return null;
        return material;
    }

    @SubscribeEvent
    public void tooltip(ItemTooltipEvent event) {
        ItemStack stack = event.itemStack;
        Form form = frames.get(stack.getItem());
        if (form == null || stack.hasDisplayName() || event.toolTip.isEmpty()) return;
        NBTTagCompound material = uniformMaterial(stack.getTagCompound(), form);
        if (material == null) return;
        ItemStack plank = ItemStack.loadItemStackFromNBT(material);
        if (plank == null || plank.hasTagCompound()) return;
        String id = Item.itemRegistry.getNameForObject(plank.getItem());
        WoodCatalog.Entry wood = materials.get(id + "@" + plank.getItemDamage());
        if (wood == null) return;
        String key = "tile." + form.id;
        String oak = StatCollector.translateToLocal("adventuraarcanacore.wood.oak");
        String template = StatCollector.translateToLocal(key + ".oak.name");
        String name = !oak.isEmpty() && template.contains(oak) ? template.replace(oak, wood.localizedName())
            : wood.localizedName() + " " + StatCollector.translateToLocal(key + ".name");
        event.toolTip.set(
            0,
            event.toolTip.get(0)
                .replace(stack.getDisplayName(), name));
    }
}
