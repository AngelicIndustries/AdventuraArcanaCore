package industries.angelic.adventuraarcanacore.mixins.early.minecraft;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Vanilla checks these fields for player-only drops and experience. */
@Mixin(EntityLivingBase.class)
public interface AccessorCreativeSwordKill {

    @Accessor("attackingPlayer")
    void adventuraarcanacore$setAttackingPlayer(EntityPlayer player);

    @Accessor("recentlyHit")
    void adventuraarcanacore$setRecentlyHit(int ticks);
}
