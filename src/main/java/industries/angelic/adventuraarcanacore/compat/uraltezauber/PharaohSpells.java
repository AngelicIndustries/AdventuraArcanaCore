package industries.angelic.adventuraarcanacore.compat.uraltezauber;

import java.lang.reflect.Method;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import industries.angelic.adventuraarcanacore.AdventuraArcanaCore;
import industries.angelic.uraltezauber.api.UralteZauberAPI;
import industries.angelic.uraltezauber.api.spell.SpellElement;
import industries.angelic.uraltezauber.api.spell.SpellTier;
import industries.angelic.uraltezauber.api.spell.modifier.BuiltInSpellModifiers;
import industries.angelic.uraltezauber.api.spell.modifier.SpellModifiers;
import industries.angelic.uraltezauber.api.wand.WandData;
import industries.angelic.uraltezauber.api.wand.WandItem;
import industries.angelic.uraltezauber.common.spell.SpellDataManager;

/**
 * Project Zulu's mummy pharaoh as an evil Uralte Zauber wizard: it holds a pyromancer's wand with Firebolt, Summon
 * Mummy, Life Drain and Wither bound, and casts them through Uralte Zauber. Only touched with Uralte Zauber loaded.
 */
public final class PharaohSpells {

    public static final ResourceLocation SUMMON_MUMMY = new ResourceLocation(AdventuraArcanaCore.MODID, "summon_mummy");
    private static final ResourceLocation FIREBOLT = uz("firebolt"), LIFE_DRAIN = uz("life_drain"),
        WITHER = uz("wither");
    private static final ResourceLocation[] BOUND = { FIREBOLT, SUMMON_MUMMY, LIFE_DRAIN, WITHER };
    private static final SpellModifiers BOLT = SpellModifiers.builder()
        .multiply(BuiltInSpellModifiers.POTENCY, 1.5)
        .build();
    // A pharaoh has 200 health; a plain drain would heal it by 4 over a whole channel
    private static final SpellModifiers DRAIN = SpellModifiers.builder()
        .multiply(BuiltInSpellModifiers.POTENCY, 3)
        .build();

    /** Slots of the state a pharaoh keeps: ticks until its next Firebolt, of Life Drain left, until its next drain. */
    public static final int BOLT_DELAY = 0, DRAIN_LEFT = 1, DRAIN_DELAY = 2, STATE = 3;
    private static final int DRAIN_TICKS = 60, DRAIN_COOLDOWN = 300, DRAIN_RANGE = 10, WITHER_RANGE = 10;

    private static Method castTick;
    private static boolean castTickLooked;

    private PharaohSpells() {}

    /** The pharaoh's wand: an Eldorn crystal on an amethyst rod with a gold pommel, its spells bound. */
    public static ItemStack wand() {
        ItemStack stack;
        try {
            stack = (ItemStack) UralteZauberAPI.class
                .getMethod("createModularWand", SpellElement.class, SpellTier.class, String.class, String.class)
                .invoke(null, SpellElement.FIRE, SpellTier.APPRENTICE, "amethyst", "gold");
        } catch (NoSuchMethodException e) {
            // Uralte Zauber before modular wands could be made from code
            stack = new ItemStack(UralteZauberAPI.getBuiltInWand(SpellTier.APPRENTICE, SpellElement.FIRE));
        } catch (ReflectiveOperationException | RuntimeException e) {
            AdventuraArcanaCore.LOG.warn("Could not make the pharaoh's wand", e);
            return null;
        }
        if (stack.getItem() instanceof WandItem wand) {
            int slots = wand.getSpellSlotCount(stack), capacity = wand.getManaCapacity(stack), slot = 0;
            for (ResourceLocation id : BOUND)
                if (slot < slots && exists(id)) WandData.setSpell(stack, capacity, slots, slot++, id);
        }
        return stack;
    }

    /** One tick of the pharaoh's spellcasting on the server: Firebolt at range, Life Drain once it is hurt. */
    public static void tick(EntityLiving pharaoh, int[] state) {
        if (state[BOLT_DELAY] > 0) state[BOLT_DELAY]--;
        if (state[DRAIN_DELAY] > 0) state[DRAIN_DELAY]--;
        EntityLivingBase target = target(pharaoh, 16);
        if (target == null || !target.isEntityAlive() || target.worldObj != pharaoh.worldObj) {
            state[DRAIN_LEFT] = 0;
            return;
        }
        double distance = pharaoh.getDistanceToEntity(target);
        boolean sees = pharaoh.canEntityBeSeen(target);
        if (state[DRAIN_LEFT] > 0) {
            if (!sees || distance > DRAIN_RANGE) {
                state[DRAIN_LEFT] = 0;
                return;
            }
            aim(pharaoh, target);
            drain(pharaoh, DRAIN_TICKS - state[DRAIN_LEFT]--);
            return;
        }
        if (!sees) return;
        if (state[DRAIN_DELAY] == 0 && pharaoh.getHealth() < pharaoh.getMaxHealth() * 0.6F
            && distance < DRAIN_RANGE - 1) {
            state[DRAIN_LEFT] = DRAIN_TICKS;
            state[DRAIN_DELAY] = DRAIN_COOLDOWN;
            pharaoh.swingItem();
            return;
        }
        if (state[BOLT_DELAY] == 0 && distance >= 3 && distance <= 14) {
            aim(pharaoh, target);
            boolean cast = cast(pharaoh, FIREBOLT, BOLT);
            state[BOLT_DELAY] = cast ? 40 : 10;
            if (cast) pharaoh.swingItem();
        }
    }

    /** Wither on the pharaoh's target, in place of the ghast fireballs it called down from the sky. */
    public static void wither(EntityLiving pharaoh) {
        EntityLivingBase target = target(pharaoh, 32);
        if (target == null || pharaoh.getDistanceToEntity(target) > WITHER_RANGE || !pharaoh.canEntityBeSeen(target))
            return;
        aim(pharaoh, target);
        if (cast(pharaoh, WITHER, SpellModifiers.empty())) pharaoh.swingItem();
    }

    /** Mummies Summon Mummy raised around the pharaoh, or -1 when the spell doesn't exist. */
    public static int summon(EntityLiving pharaoh) {
        if (!exists(SUMMON_MUMMY)) return -1;
        if (!cast(pharaoh, SUMMON_MUMMY, SpellModifiers.empty())) return 0;
        pharaoh.swingItem();
        return SummonMummyBehavior.lastRaised;
    }

    /**
     * Its attack target, or else the nearest player within range it can hurt: Project Zulu's targeting keeps the
     * attack target only now and then, and its fireballs went for the nearest player too.
     */
    private static EntityLivingBase target(EntityLiving pharaoh, double range) {
        EntityLivingBase target = pharaoh.getAttackTarget();
        if (target != null) return target;
        EntityPlayer player = pharaoh.worldObj.getClosestVulnerablePlayerToEntity(pharaoh, range);
        return player != null && pharaoh.canEntityBeSeen(player) ? player : null;
    }

    private static boolean cast(EntityLiving pharaoh, ResourceLocation spell, SpellModifiers modifiers) {
        return UralteZauberAPI.castNpcSpell(pharaoh, spell, modifiers)
            .isSuccess();
    }

    /** A Life Drain tick; an Uralte Zauber without NPC channelling gets a single drain every half second instead. */
    private static void drain(EntityLiving pharaoh, int tick) {
        if (!castTickLooked) {
            castTickLooked = true;
            try {
                castTick = UralteZauberAPI.class.getMethod(
                    "castNpcSpellTick",
                    EntityLivingBase.class,
                    ResourceLocation.class,
                    SpellModifiers.class,
                    int.class);
            } catch (NoSuchMethodException e) {
                castTick = null;
            }
        }
        if (castTick == null) {
            if (tick % 10 == 0) cast(pharaoh, LIFE_DRAIN, DRAIN);
            return;
        }
        try {
            castTick.invoke(null, pharaoh, LIFE_DRAIN, DRAIN, tick);
        } catch (ReflectiveOperationException e) {
            AdventuraArcanaCore.LOG.warn("Life Drain failed for the pharaoh", e);
            castTick = null;
        }
    }

    private static void aim(EntityLiving pharaoh, EntityLivingBase target) {
        pharaoh.faceEntity(target, 360, 90);
        pharaoh.rotationYawHead = pharaoh.renderYawOffset = pharaoh.rotationYaw;
    }

    private static boolean exists(ResourceLocation spell) {
        return SpellDataManager.loaded() && SpellDataManager.current()
            .get(spell) != null;
    }

    private static ResourceLocation uz(String path) {
        return new ResourceLocation("uraltezauber", path);
    }
}
