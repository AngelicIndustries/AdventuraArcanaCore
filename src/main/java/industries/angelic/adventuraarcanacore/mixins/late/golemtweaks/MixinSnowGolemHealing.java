package industries.angelic.adventuraarcanacore.mixins.late.golemtweaks;

import net.minecraft.entity.monster.EntitySnowman;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntitySnowball;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

import golem_tweaks.GolemTweaks;

/** Et Futurum replaces the snowman before Golem Tweaks can give it snowball healing. */
@Pseudo
@Mixin(targets = "ganymedes01.etfuturum.entities.EntityNewSnowGolem", remap = false)
public abstract class MixinSnowGolemHealing extends EntitySnowman {

    private MixinSnowGolemHealing(World world) {
        super(world);
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        ItemStack held = player.getCurrentEquippedItem();
        if (GolemTweaks.snowGolemHealAmount <= 0 || held == null || held.getItem() != Items.snowball)
            return super.interact(player);

        if (adventuraarcanacore$healWithSnowball() && !player.capabilities.isCreativeMode) {
            if (--held.stackSize == 0) player.destroyCurrentEquippedItem();
        }
        return true;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float damage) {
        if (GolemTweaks.snowGolemHealAmount <= 0 || !(source.getSourceOfDamage() instanceof EntitySnowball))
            return super.attackEntityFrom(source, damage);

        adventuraarcanacore$healWithSnowball();
        return true;
    }

    @Unique
    private boolean adventuraarcanacore$healWithSnowball() {
        float before = getHealth();
        if (worldObj.isRemote || !isEntityAlive() || before >= getMaxHealth()) return false;
        heal(GolemTweaks.snowGolemHealAmount);
        if (getHealth() <= before) return false;
        extinguish();
        playSound("step.snow", 1.0F, 1.0F);
        return true;
    }
}
