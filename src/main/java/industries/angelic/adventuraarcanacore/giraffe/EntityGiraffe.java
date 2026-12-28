package industries.angelic.adventuraarcanacore.giraffe;

import java.util.function.Predicate;

import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.util.GeckoLibUtil;

import industries.angelic.adventuraarcanacore.AdventuraArcanaCore;
import industries.angelic.behavioral.compat.modern.ModernGoals;
import industries.angelic.behavioral.compat.modern.goal.BreedGoal;
import industries.angelic.behavioral.compat.modern.goal.FloatGoal;
import industries.angelic.behavioral.compat.modern.goal.FollowParentGoal;
import industries.angelic.behavioral.compat.modern.goal.LookGoals;
import industries.angelic.behavioral.compat.modern.goal.PanicGoal;
import industries.angelic.behavioral.compat.modern.goal.RandomStrollGoal;
import industries.angelic.behavioral.compat.modern.goal.TemptGoal;
import industries.angelic.behavioral.core.motion.WalkProfile;
import industries.angelic.behavioral.core.node.Nodes;
import industries.angelic.behavioral.entity.Behavior;
import industries.angelic.behavioral.entity.nav.NavProfile;

/**
 * A giraffe after Naturalist's (Starfish Studios): its size, health, speed and goals, drawn with its GeckoLib model.
 * It panics when hurt, comes to hay bales, apples and golden apples, breeds on hay bales, and its calf follows a
 * parent. Naturalist's taming and riding are left out.
 */
public class EntityGiraffe extends EntityAnimal implements GeoEntity {

    static final NavProfile NAV = NavProfile.MODERN_WALKER;
    private static final Item HAY = Item.getItemFromBlock(Blocks.hay_block);
    /** Whether it runs: synced so the client plays its run instead of its walk. */
    private static final int RUNNING = 16;

    /**
     * Naturalist's {@code Giraffe.registerGoals}:
     *
     * <pre>
     * goalSelector.addGoal(0, new FloatGoal(this));
     * goalSelector.addGoal(1, new BigPanicGoal(this, 1.4));
     * goalSelector.addGoal(2, new BreedGoal(this, 1.0));
     * goalSelector.addGoal(3, new TemptGoal(this, 1.0, FOOD_ITEMS, false));
     * goalSelector.addGoal(4, new FollowParentGoal(this, 1.0));
     * goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7));
     * goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0f));
     * goalSelector.addGoal(7, new RandomLookAroundGoal(this));
     * </pre>
     *
     * Behavioral's panic stands in for BigPanicGoal, which only looks further for a spot to run to, and its stroll
     * keeps
     * to land as the water-avoiding one does.
     */
    public static final Behavior<EntityGiraffe> BEHAVIOR = Behavior.builder(
        Nodes.parallel(
            "ai",
            ModernGoals.<EntityGiraffe>targetSelector()
                .build(),
            ModernGoals.<EntityGiraffe>goalSelector()
                .add(0, "float", p -> new FloatGoal<>(p, NAV))
                .add(1, "panic", Panic::new)
                .add(2, "breed", p -> new BreedGoal<>(p, NAV, 1.0D))
                .add(
                    3,
                    "tempt",
                    p -> new TemptGoal<>(p, NAV, 1.0D, TemptGoal.anyOf(HAY, Items.apple, Items.golden_apple), false))
                .add(4, "followParent", p -> new FollowParentGoal<>(p, NAV, 1.0D))
                .add(5, "wander", p -> new RandomStrollGoal<>(p, NAV, 0.7D))
                .add(6, "lookAtPlayer", p -> new LookGoals.LookAtPlayer<>(p, NAV, EntityPlayer.class, 6.0F))
                .add(7, "lookAround", p -> new LookGoals.RandomLookAround<>(p, NAV))
                .build(),
            ModernGoals.controls()))
        .walk(WalkProfile.NATURAL)
        .build();

    private static final RawAnimation IDLE = RawAnimation.begin()
        .thenLoop("animation.sf_nba.giraffe.idle"),
        WALK = RawAnimation.begin()
            .thenLoop("animation.sf_nba.giraffe.walk"),
        RUN = RawAnimation.begin()
            .thenLoop("animation.sf_nba.giraffe.run");

    private final AnimatableInstanceCache animations = GeckoLibUtil.createInstanceCache(this);

    public EntityGiraffe(World world) {
        super(world);
        setSize(1.9F, 5.4F);
        stepHeight = 1;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(RUNNING, (byte) 0);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(35.0D);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.25D);
    }

    @Override
    public boolean isAIEnabled() {
        return true;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        // The last dash can end before the panic does; nothing else clears it then.
        if (!worldObj.isRemote && isRunning() && getAITarget() == null && !isBurning()) setRunning(false);
    }

    public boolean isRunning() {
        return dataWatcher.getWatchableObjectByte(RUNNING) != 0;
    }

    void setRunning(boolean running) {
        if (running != isRunning()) dataWatcher.updateObject(RUNNING, (byte) (running ? 1 : 0));
    }

    /** Hay bales breed it, as Naturalist's. */
    @Override
    public boolean isBreedingItem(ItemStack stack) {
        return stack != null && stack.getItem() == HAY;
    }

    /**
     * Naturalist's feeding without its taming: a hay bale heals 10 hearts and readies an adult to breed, an apple or
     * golden apple heals a heart; either grows a calf a little.
     */
    @Override
    public boolean interact(EntityPlayer player) {
        ItemStack stack = player.inventory.getCurrentItem();
        if (stack == null) return super.interact(player);
        Item item = stack.getItem();
        boolean hay = item == HAY;
        if (!hay && item != Items.apple && item != Items.golden_apple) return super.interact(player);
        boolean ate = false;
        if (getHealth() < getMaxHealth()) {
            heal(hay ? 20.0F : 2.0F);
            ate = true;
        }
        if (isChild()) {
            addGrowth(hay ? 180 : 20);
            ate = true;
        } else if (hay && getGrowingAge() == 0 && !isInLove()) {
            func_146082_f(player);
            ate = true;
        }
        if (!ate) return false;
        if (!player.capabilities.isCreativeMode && --stack.stackSize <= 0)
            player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
        playSound("eat", 1.0F, 1.0F + (rand.nextFloat() - rand.nextFloat()) * 0.2F);
        return true;
    }

    @Override
    public EntityAgeable createChild(EntityAgeable mate) {
        return new EntityGiraffe(worldObj);
    }

    /** Built-in spawning requires Overworld grass and light. */
    @Override
    public boolean getCanSpawnHere() {
        Predicate<EntityLiving> rule = GiraffeEntities.spawnOverride();
        if (rule != null) return rule.test(this);
        return worldObj.provider.dimensionId == 0 && super.getCanSpawnHere();
    }

    @Override
    protected String getLivingSound() {
        return AdventuraArcanaCore.MODID + (isChild() ? ":giraffe.ambient_baby" : ":giraffe.ambient");
    }

    @Override
    protected String getHurtSound() {
        return AdventuraArcanaCore.MODID + (isChild() ? ":giraffe.hurt_baby" : ":giraffe.hurt");
    }

    @Override
    protected String getDeathSound() {
        return AdventuraArcanaCore.MODID + (isChild() ? ":giraffe.death_baby" : ":giraffe.death");
    }

    /** Beef for Naturalist's bushmeat, cooked if it burned, and leather. */
    @Override
    protected void dropFewItems(boolean byPlayer, int looting) {
        int meat = 1 + rand.nextInt(2) + rand.nextInt(1 + looting);
        dropItem(isBurning() ? Items.cooked_beef : Items.beef, meat);
        int leather = rand.nextInt(2) + rand.nextInt(1 + looting);
        if (leather > 0) dropItem(Items.leather, leather);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return animations;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(
            new AnimationController<EntityGiraffe>(
                "controller",
                4,
                state -> state.setAndContinue(!state.isMoving() ? IDLE : isRunning() ? RUN : WALK)));
    }

    /** Naturalist's run plays while it panics: the speed of its panic, where Naturalist checks the speed itself. */
    private static final class Panic extends PanicGoal<EntityGiraffe> {

        Panic(String path) {
            super(path, NAV, 1.4D);
        }

        @Override
        public void start() {
            super.start();
            mob.setRunning(true);
        }

        /** Between dashes it still panics, so it keeps running instead of flicking to a walk for a tick. */
        @Override
        public void stop() {
            super.stop();
            if (!shouldPanic()) mob.setRunning(false);
        }
    }
}
