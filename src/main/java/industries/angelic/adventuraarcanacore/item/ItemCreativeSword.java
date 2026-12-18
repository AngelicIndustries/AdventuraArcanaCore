package industries.angelic.adventuraarcanacore.item;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityMultiPart;
import net.minecraft.entity.boss.EntityDragonPart;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.DamageSource;
import net.minecraft.util.StatCollector;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.adventuraarcanacore.AdventuraArcanaCore;
import industries.angelic.adventuraarcanacore.mixins.early.minecraft.AccessorCreativeSwordKill;

public final class ItemCreativeSword extends ItemSword {

    public ItemCreativeSword() {
        super(ToolMaterial.EMERALD);
        setUnlocalizedName(AdventuraArcanaCore.MODID + ".creative_sword");
        setTextureName("diamond_sword");
        setMaxDamage(0);
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return EnumRarity.epic;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean hasEffect(ItemStack stack, int pass) {
        return pass == 0;
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        lines.add(StatCollector.translateToLocal(getUnlocalizedName() + ".tooltip"));
    }

    @Override
    public boolean onLeftClickEntity(ItemStack stack, EntityPlayer player, Entity target) {
        if (!player.capabilities.isCreativeMode) return false;
        if (player.worldObj.isRemote) return true;

        EntityLivingBase victim = owner(target);
        if (victim == null) return false;
        if (victim == player || !victim.isEntityAlive()) return true;

        DamageSource source = DamageSource.causePlayerDamage(player);
        if (victim instanceof EntityPlayer) {
            // Keep the server's PvP and team checks.
            source.setDamageBypassesArmor()
                .setDamageIsAbsolute()
                .setDamageAllowedInCreativeMode();
            victim.attackEntityFrom(source, victim.getMaxHealth() + victim.getAbsorptionAmount());
            return true;
        }

        // Bosses can cap or reject damage. Run their death handling once, with normal player kill credit.
        AccessorCreativeSwordKill credit = (AccessorCreativeSwordKill) victim;
        credit.adventuraarcanacore$setAttackingPlayer(player);
        credit.adventuraarcanacore$setRecentlyHit(100);
        player.setLastAttacker(victim);
        float health = victim.getHealth();
        victim.setHealth(0);
        victim.func_110142_aN()
            .func_94547_a(source, health, health);
        victim.onDeath(source);
        return true;
    }

    private static EntityLivingBase owner(Entity target) {
        if (target instanceof EntityDragonPart
            && ((EntityDragonPart) target).entityDragonObj instanceof EntityLivingBase)
            return (EntityLivingBase) ((EntityDragonPart) target).entityDragonObj;

        // Twilight Forest's Naga segments and Hydra heads identify their boss through isEntityEqual.
        for (Object entity : target.worldObj.loadedEntityList) {
            if (entity instanceof IEntityMultiPart && entity instanceof EntityLivingBase
                && target.isEntityEqual((Entity) entity)) return (EntityLivingBase) entity;
        }
        return target instanceof EntityLivingBase ? (EntityLivingBase) target : null;
    }
}
