package industries.angelic.adventuraarcanacore.compat.uraltezauber;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import industries.angelic.uraltezauber.api.spell.ResolvedSpellProfile;
import industries.angelic.uraltezauber.api.spell.casting.SpellBehavior;
import industries.angelic.uraltezauber.api.spell.casting.SpellCastContext;
import industries.angelic.uraltezauber.api.spell.casting.SpellCastOrigin;
import industries.angelic.uraltezauber.api.spell.modifier.BuiltInSpellModifiers;
import industries.angelic.uraltezauber.api.spell.modifier.SpellRounding;
import industries.angelic.uraltezauber.common.spell.BuiltInSpellProperties;

/**
 * Raises Project Zulu mummies around the caster, who set upon its target. They are ordinary hostile mummies, not
 * minions, so only NPCs cast it.
 */
public final class SummonMummyBehavior implements SpellBehavior {

    private static final String MUMMY = "ProjectZulu|Core.Mummy";
    private static final String CAST_SOUND = "uraltezauber:spell.summon_zombie";
    private static final int MAX_COUNT = 8;

    /** How many mummies the last cast raised, for the pharaoh's count. */
    static int lastRaised;

    @Override
    public boolean supportsOrigin(SpellCastOrigin origin) {
        return origin.hasCaster();
    }

    @Override
    public boolean cast(SpellCastContext context) {
        lastRaised = 0;
        World world = context.getWorld();
        if (world.difficultySetting == EnumDifficulty.PEACEFUL) return false;
        EntityLivingBase caster = context.requireCaster();
        ResolvedSpellProfile profile = context.getProfile();
        int count = Math.min(
            MAX_COUNT,
            profile
                .scale(BuiltInSpellProperties.MINION_COUNT, BuiltInSpellModifiers.MINION_COUNT, SpellRounding.FLOOR));
        double radius = Math
            .max(2, profile.scale(BuiltInSpellProperties.SUMMON_RADIUS, BuiltInSpellModifiers.BLAST_RADIUS));
        EntityLivingBase target = caster instanceof EntityLiving living ? living.getAttackTarget() : null;
        int raised = 0;
        for (int tries = 0; raised < count && tries < count * 16; tries++) {
            double angle = world.rand.nextDouble() * Math.PI * 2,
                distance = 1.5 + world.rand.nextDouble() * (radius - 1.5);
            int x = MathHelper.floor_double(caster.posX + Math.cos(angle) * distance);
            int z = MathHelper.floor_double(caster.posZ + Math.sin(angle) * distance);
            int y = floor(world, x, MathHelper.floor_double(caster.posY), z);
            if (y < 0) continue;
            Entity mummy = EntityList.createEntityByName(MUMMY, world);
            if (!(mummy instanceof EntityLiving living)) return false;
            mummy.setLocationAndAngles(x + 0.5, y, z + 0.5, world.rand.nextFloat() * 360, 0);
            if (!world.getCollidingBoundingBoxes(mummy, mummy.boundingBox)
                .isEmpty() || world.isAnyLiquid(mummy.boundingBox)) continue;
            if (!world.spawnEntityInWorld(mummy)) continue;
            if (target != null) living.setAttackTarget(target);
            raised++;
        }
        if (raised == 0) return false;
        lastRaised = raised;
        world.playSoundAtEntity(caster, CAST_SOUND, 2, 0.5F);
        return true;
    }

    /** The height a mummy stands at near y in that column, on a solid block with two free blocks above, or -1. */
    private static int floor(World world, int x, int y, int z) {
        for (int dy = 2; dy >= -3; dy--) {
            int feet = y + dy;
            if (feet < 1 || feet > 254) continue;
            if (world.getBlock(x, feet - 1, z)
                .getMaterial()
                .isSolid()
                && !world.getBlock(x, feet, z)
                    .getMaterial()
                    .blocksMovement()
                && !world.getBlock(x, feet + 1, z)
                    .getMaterial()
                    .blocksMovement())
                return feet;
        }
        return -1;
    }
}
