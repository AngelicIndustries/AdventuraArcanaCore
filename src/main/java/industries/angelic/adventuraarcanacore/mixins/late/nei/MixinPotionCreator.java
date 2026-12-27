package industries.angelic.adventuraarcanacore.mixins.late.nei;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.ICrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import codechicken.lib.inventory.ContainerExtended;
import codechicken.lib.packet.PacketCustom;
import codechicken.nei.ContainerPotionCreator;

@Mixin(value = ContainerPotionCreator.class, remap = false)
public abstract class MixinPotionCreator extends ContainerExtended {

    // ContainerExtended reserves 1. Keep NEI's 2 and 3 unchanged for vanilla IDs and older peers.
    @Unique
    private static final int AAC_SUPPORT = 4;
    @Unique
    private static final int AAC_ADD = 5;
    @Unique
    private static final int AAC_REMOVE = 6;
    @Unique
    private boolean adventuraarcanacore$extendedIds;

    @Override
    public void addCraftingToCrafters(ICrafting crafter) {
        super.addCraftingToCrafters(crafter);
        if (crafter instanceof EntityPlayerMP) getPacket(AAC_SUPPORT).sendToPlayer((EntityPlayerMP) crafter);
    }

    @Override
    public void handleClientPacket(PacketCustom packet) {
        if (packet.getType() == AAC_SUPPORT) adventuraarcanacore$extendedIds = true;
        else super.handleClientPacket(packet);
    }

    @Inject(method = "setPotionEffect", at = @At("HEAD"), cancellable = true)
    private void adventuraarcanacore$add(int id, int duration, int amplifier, CallbackInfo ci) {
        if (id <= 255) return;
        ci.cancel();
        if (adventuraarcanacore$extendedIds) getPacket(AAC_ADD).writeInt(id)
            .writeInt(duration)
            .writeByte(amplifier)
            .sendToServer();
    }

    @Inject(method = "removePotionEffect", at = @At("HEAD"), cancellable = true)
    private void adventuraarcanacore$remove(int id, CallbackInfo ci) {
        if (id <= 255) return;
        ci.cancel();
        if (adventuraarcanacore$extendedIds) getPacket(AAC_REMOVE).writeInt(id)
            .sendToServer();
    }

    @Inject(method = "handleServerPacket", at = @At("HEAD"), cancellable = true)
    private void adventuraarcanacore$edit(PacketCustom packet, CallbackInfo ci) {
        ci.cancel();
        int type = packet.getType();
        boolean extended = type == AAC_ADD || type == AAC_REMOVE;
        if (!extended && type != 2 && type != 3) return;
        ItemStack potion = getSlot(0).getStack();
        if (potion == null) return;
        int id = extended ? packet.readInt() : packet.readUByte();
        if (id < 0 || id >= Potion.potionTypes.length || Potion.potionTypes[id] == null) return;

        NBTTagList effects = potion.hasTagCompound() ? potion.getTagCompound()
            .getTagList("CustomPotionEffects", 10) : new NBTTagList();
        for (int i = effects.tagCount() - 1; i >= 0; i--) {
            PotionEffect effect = PotionEffect.readCustomPotionEffectFromNBT(effects.getCompoundTagAt(i));
            if (effect != null && effect.getPotionID() == id) effects.removeTag(i);
        }
        if (type == 3 || type == AAC_ADD) {
            PotionEffect effect = new PotionEffect(id, packet.readInt(), packet.readUByte());
            effects.appendTag(effect.writeCustomPotionEffectToNBT(new NBTTagCompound()));
        }
        potion.setTagInfo("CustomPotionEffects", effects);
    }
}
