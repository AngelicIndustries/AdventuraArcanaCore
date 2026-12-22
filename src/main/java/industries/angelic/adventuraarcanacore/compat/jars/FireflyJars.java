package industries.angelic.adventuraarcanacore.compat.jars;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import twilightforest.block.TFBlocks;
import twilightforest.entity.passive.EntityTFMobileFirefly;

/** Only loaded with Twilight Forest. Tiny fireflies are flashes of light, not catchable insects. */
final class FireflyJars {

    private FireflyJars() {}

    static boolean isJar(ItemStack held) {
        return held.getItem() == Item.getItemFromBlock(TFBlocks.fireflyJar);
    }

    static void replaceBottle(List<IRecipe> recipes, Item empty) {
        for (IRecipe recipe : recipes) {
            if (!(recipe instanceof ShapelessOreRecipe ore) || ore.getRecipeOutput() == null
                || !isJar(ore.getRecipeOutput())) continue;
            ore.getInput()
                .replaceAll(
                    part -> part instanceof ItemStack stack && stack.getItem() == Items.glass_bottle
                        ? new ItemStack(empty)
                        : part);
        }
    }

    static boolean mobile(Entity target) {
        return target instanceof EntityTFMobileFirefly && target.isEntityAlive();
    }

    static boolean onBlock(PlayerInteractEvent event) {
        return event.world.getBlock(event.x, event.y, event.z) == TFBlocks.firefly;
    }

    static boolean takeBlock(PlayerInteractEvent event, ItemStack held) {
        if (!(event.entityPlayer instanceof EntityPlayerMP player)) return false;
        int x = event.x, y = event.y, z = event.z;
        if (!event.world.canMineBlock(player, x, y, z) || !player.canPlayerEdit(x, y, z, event.face, held))
            return false;
        if (ForgeHooks.onBlockBreakEvent(event.world, player.theItemInWorldManager.getGameType(), player, x, y, z)
            .isCanceled()) return false;
        return onBlock(event) && event.world.setBlockToAir(x, y, z);
    }

    static ItemStack filled() {
        return new ItemStack(TFBlocks.fireflyJar);
    }

    static EntityLivingBase create(World world) {
        return new EntityTFMobileFirefly(world);
    }
}
