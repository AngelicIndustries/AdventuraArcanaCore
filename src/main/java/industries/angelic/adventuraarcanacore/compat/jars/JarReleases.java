package industries.angelic.adventuraarcanacore.compat.jars;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.entity.player.EntityInteractEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.Action;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.GameRegistry;

/** Capture and release are server decisions. Keep normal placement and BoP honey collection available. */
public class JarReleases {

    // 1.7 may send another use-in-air packet for the same click, now with a filled jar in hand.
    private final Map<EntityPlayer, Integer> lastCatch = new WeakHashMap<>();
    private final boolean pixies;
    private final boolean fireflies;

    JarReleases(boolean pixies, boolean fireflies) {
        this.pixies = pixies;
        this.fireflies = fireflies;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void catchMobile(EntityInteractEvent event) {
        EntityPlayer player = event.entityPlayer;
        ItemStack held = player.getCurrentEquippedItem();
        if (player.worldObj.isRemote || !fireflies
            || held == null
            || held.getItem() != PixieJars.sharedEmpty
            || !FireflyJars.mobile(event.target)
            || !player.canEntityBeSeen(event.target)) return;
        event.setCanceled(true);
        event.target.setDead();
        catchFirefly(player, held);
    }

    private void catchFirefly(EntityPlayer player, ItemStack held) {
        swap(player, held, FireflyJars.filled());
        lastCatch.put(player, player.ticksExisted);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void interact(PlayerInteractEvent event) {
        EntityPlayer player = event.entityPlayer;
        World world = player.worldObj;
        // Cancelling on the client would keep the use from reaching the server at all
        if (world.isRemote) return;
        boolean onBlock = event.action == Action.RIGHT_CLICK_BLOCK;
        if (!onBlock && event.action != Action.RIGHT_CLICK_AIR) return;
        ItemStack held = player.getCurrentEquippedItem();
        if (held == null || event.useItem == Event.Result.DENY) return;
        if (!onBlock) {
            Integer tick = lastCatch.remove(player);
            if (tick != null && player.ticksExisted - tick <= 1) {
                event.setCanceled(true);
                return;
            }
        }
        if (held.getItem() == PixieJars.sharedEmpty) {
            if (onBlock && fireflies && FireflyJars.onBlock(event)) {
                boolean allowed = event.useBlock != Event.Result.DENY;
                event.setCanceled(true);
                if (allowed && FireflyJars.takeBlock(event, held)) catchFirefly(player, held);
            } else if (PixieJars.eyeEmpty != null && player.isPotionActive(Potion.invisibility)
                && PixieJars.eyeEmpty.onItemUse(held, player, world, event.x, event.y, event.z, event.face, 0, 0, 0)) {
                    event.setCanceled(true);
                    if (onBlock) lastCatch.put(player, player.ticksExisted);
                }
            return;
        }

        boolean legacy = (pixies || PixieJars.preferRewind) && held.getItem() == PixieJars.bopJarFilled()
            && held.getItemDamage() == PixieJars.PIXIE_META;
        boolean rewind = PixieJars.rewindJar != null && held.getItem() == Item.getItemFromBlock(PixieJars.rewindJar)
            && held.getItemDamage() >= 1
            && held.getItemDamage() <= 5;
        boolean firefly = fireflies && FireflyJars.isJar(held);
        if (player.isSneaking() && (rewind || firefly)
            || legacy && PixieJars.preferRewind && (player.isSneaking() || !pixies)) {
            if (!onBlock && !player.isSneaking()) return;
            event.setCanceled(true);
            int[] at = onBlock ? beside(world, event.x, event.y, event.z, event.face) : null;
            if (onBlock && !player.canPlayerEdit(at[0], at[1], at[2], event.face, held)) return;
            Item empty = PixieJars.sharedEmpty;
            if (empty == null) empty = legacy ? GameRegistry.findItem("BiomesOPlenty", "jarEmpty")
                : firefly ? Items.glass_bottle : held.getItem();
            if (empty == null) return;
            EntityLivingBase critter = firefly ? FireflyJars.create(world)
                : PixieJars.rewindPixie(world, legacy ? 0 : held.getItemDamage() - 1);
            if (critter == null) return;
            Vec3 look = player.getLookVec();
            double x = onBlock ? at[0] + .5 : player.posX + look.xCoord * 1.5;
            double y = onBlock ? at[1] + (firefly ? .5 : 0) : player.posY + player.getEyeHeight() + look.yCoord * 1.5;
            double z = onBlock ? at[2] + .5 : player.posZ + look.zCoord * 1.5;
            critter.setLocationAndAngles(x, y, z, world.rand.nextFloat() * 360, 0);
            if (y < 0 || critter.boundingBox.maxY > world.getActualHeight()
                || !world.getCollidingBoundingBoxes(critter, critter.boundingBox)
                    .isEmpty()
                || !world.spawnEntityInWorld(critter)) return;
            world.playSoundEffect(x, y, z, PixieJars.UNCORK, 1, 1);
            if (!player.capabilities.isCreativeMode) swap(player, held, new ItemStack(empty));
            return;
        }

        if (legacy && pixies) {
            if (!onBlock) return;
            int[] at = beside(world, event.x, event.y, event.z, event.face);
            if (!player.isSneaking()) {
                if (setDown(world, player, held, at, event.face) || PixieJars.preferRewind) event.setCanceled(true);
            } else if (player.dimension == 0) {
                // BOP lets the pixie out (only in the Overworld): it's uncorked
                world.playSoundEffect(at[0] + 0.5, at[1] + 0.5, at[2] + 0.5, PixieJars.UNCORK, 1.0F, 1.0F);
            }
        }
    }

    /** Where a use on a block's face puts something: in place of a replaceable block, else beside the face. */
    private static int[] beside(World world, int x, int y, int z, int face) {
        if (world.getBlock(x, y, z)
            .isReplaceable(world, x, y, z)) return new int[] { x, y, z };
        ForgeDirection side = ForgeDirection.getOrientation(face);
        return new int[] { x + side.offsetX, y + side.offsetY, z + side.offsetZ };
    }

    /** Sets the pixie jar down where the jar was used, as an item block would be placed. */
    private static boolean setDown(World world, EntityPlayer player, ItemStack held, int[] at, int face) {
        Block jar = PixieJars.pixieJar;
        if (!world.getBlock(at[0], at[1], at[2])
            .isReplaceable(world, at[0], at[1], at[2]) || !player.canPlayerEdit(at[0], at[1], at[2], face, held)
            || !jar.canPlaceBlockAt(world, at[0], at[1], at[2])) return false;
        if (!world.setBlock(at[0], at[1], at[2], jar)) return false;
        world.playSoundEffect(
            at[0] + 0.5,
            at[1] + 0.5,
            at[2] + 0.5,
            jar.stepSound.func_150496_b(),
            (jar.stepSound.getVolume() + 1.0F) / 2.0F,
            jar.stepSound.getPitch() * 0.8F);
        if (!player.capabilities.isCreativeMode && --held.stackSize <= 0) {
            player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
        }
        return true;
    }

    /** Turns one item of the held stack into another, as a bucket does when it's emptied. */
    private static void swap(EntityPlayer player, ItemStack held, ItemStack result) {
        if (!player.capabilities.isCreativeMode && --held.stackSize <= 0) {
            player.inventory.setInventorySlotContents(player.inventory.currentItem, result);
        } else if (!player.inventory.addItemStackToInventory(result)) {
            player.dropPlayerItemWithRandomChoice(result, false);
        }
        player.inventoryContainer.detectAndSendChanges();
    }
}
