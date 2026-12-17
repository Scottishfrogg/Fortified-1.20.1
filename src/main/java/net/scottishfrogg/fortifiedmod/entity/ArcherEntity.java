package net.scottishfrogg.fortifiedmod.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import java.util.EnumSet;

public class ArcherEntity extends FighterEntity {
    private static final double CLOSE_RANGE = 9.0D;
    private static final double FAR_RANGE = 13.0D;
    private static final float BOW_SPEED = 2.4F;
    private static final float CROSSBOW_SPEED = 3.15F;
    private static final int BOW_DRAW_TICKS = 20;
    private boolean crossbowMode;
    public ArcherEntity(EntityType<? extends ArcherEntity> type, Level level) {
        super(type, level);
    }
    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.35D)
                .add(Attributes.FOLLOW_RANGE, 40.0D);
    }
    @Override
    protected void registerAttackGoals() {
        this.goalSelector.addGoal(4, new RangedAttackGoal(this));
    }
    public ItemStack getBow() { return find(Items.BOW); }
    public ItemStack getCrossbow() { return find(Items.CROSSBOW); }
    public boolean hasRangedWeapon() {
        return !getBow().isEmpty() || !getCrossbow().isEmpty();
    }
    @Override
    protected boolean isAllowedItem(ItemStack stack) {
        return stack.is(Items.BOW) || stack.is(Items.CROSSBOW) || stack.is(Items.SHIELD);
    }
    @Override
    protected boolean canHoldShieldWith(ItemStack mainHand) {
        return mainHand.is(Items.CROSSBOW);
    }
    @Override
    protected float shieldRange() {
        return 8.0F;
    }
    @Override
    protected void giveStarterGear() {
        giveApples();
        boolean bowFirst = random.nextBoolean();
        inventory.addItem(new ItemStack(bowFirst ? Items.BOW : Items.CROSSBOW));
        if (random.nextBoolean()) {
            inventory.addItem(new ItemStack(bowFirst ? Items.CROSSBOW : Items.BOW));
        }
        if (random.nextFloat() < 0.75F) {
            inventory.addItem(new ItemStack(Items.SHIELD));
        }
    }
    @Override
    protected ItemStack chooseMainHand() {
        ItemStack bow = getBow();
        ItemStack crossbow = getCrossbow();
        if (bow.isEmpty() || crossbow.isEmpty()) return bow.isEmpty() ? crossbow : bow;
        if (isUsingItem() && getUsedItemHand() == InteractionHand.MAIN_HAND) return getMainHandItem();
        return crossbowMode ? crossbow : bow;
    }
    @Override
    protected void fighterTick() {
        LivingEntity target = getTarget();
        if (target != null && target.isAlive()) {
            double distance = distanceTo(target);
            if (distance < CLOSE_RANGE) crossbowMode = true;
            else if (distance > FAR_RANGE) crossbowMode = false;
        }
    }
    private void beginDraw() {
        lowerShield();
        delayShield(45);
        if (!isUsingItem() && !getMainHandItem().isEmpty()) {
            startUsingItem(InteractionHand.MAIN_HAND);
        }
    }
    private void cancelDraw() {
        if (isUsingItem() && getUsedItemHand() == InteractionHand.MAIN_HAND) stopUsingItem();
    }
    private void fireBow(LivingEntity target) {
        stopUsingItem();
        shootArrow(target, BOW_SPEED, 3.0F);
        playSound(SoundEvents.SKELETON_SHOOT, 1.0F, 1.0F / (getRandom().nextFloat() * 0.4F + 0.8F));
    }
    private void finishCrossbowCharge() {
        stopUsingItem();
        setLoaded(getMainHandItem(), true);
        playSound(SoundEvents.CROSSBOW_LOADING_END, 1.0F, 1.0F / (getRandom().nextFloat() * 0.5F + 1.0F) + 0.2F);
    }
    private void fireCrossbow(LivingEntity target) {
        shootArrow(target, CROSSBOW_SPEED, 1.5F);
        setLoaded(getMainHandItem(), false);
        playSound(SoundEvents.CROSSBOW_SHOOT, 1.0F, 1.0F / (getRandom().nextFloat() * 0.5F + 1.8F) + 0.45F);
    }
    private void shootArrow(LivingEntity target, float speed, float inaccuracy) {
        AbstractArrow arrow = ProjectileUtil.getMobArrow(this, new ItemStack(Items.ARROW), 1.0F);
        arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
        arrow.setBaseDamage(getAttributeValue(Attributes.ATTACK_DAMAGE) / speed);
        double dx = target.getX() - getX();
        double dy = target.getY(1.0D / 3.0D) - arrow.getY();
        double dz = target.getZ() - getZ();
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        double lift = 0.0275D * horizontal * horizontal / (speed * speed);
        arrow.shoot(dx, dy + lift, dz, speed, inaccuracy);
        level().addFreshEntity(arrow);
    }
    private static void setLoaded(ItemStack crossbow, boolean loaded) {
        if (!crossbow.is(Items.CROSSBOW)) return;
        CrossbowItem.setCharged(crossbow, loaded);
        CompoundTag tag = crossbow.getOrCreateTag();
        if (loaded) {
            ListTag projectiles = new ListTag();
            projectiles.add(new ItemStack(Items.ARROW).save(new CompoundTag()));
            tag.put("ChargedProjectiles", projectiles);
        } else {
            tag.remove("ChargedProjectiles");
        }
    }
    private static class RangedAttackGoal extends Goal {
        private final ArcherEntity archer;
        private int seeTime;
        private int cooldown;
        RangedAttackGoal(ArcherEntity archer) {
            this.archer = archer;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }
        @Override
        public boolean canUse() {
            LivingEntity target = archer.getTarget();
            return target != null && target.isAlive() && archer.hasRangedWeapon() && !archer.isEating();
        }
        @Override
        public boolean canContinueToUse() {
            return canUse();
        }
        @Override
        public void start() {
            archer.setAggressive(true);
            seeTime = 0;
        }
        @Override
        public void stop() {
            archer.setAggressive(false);
            archer.cancelDraw();
            seeTime = 0;
        }
        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }
        @Override
        public void tick() {
            LivingEntity target = archer.getTarget();
            if (target == null) return;
            double distance = archer.distanceTo(target);
            boolean canSee = archer.getSensing().hasLineOfSight(target);
            seeTime = canSee ? seeTime + 1 : Math.min(seeTime - 1, 0);
            if (cooldown > 0) cooldown--;
            archer.getLookControl().setLookAt(target, 30.0F, 30.0F);
            ItemStack main = archer.getMainHandItem();
            boolean crossbow = main.is(Items.CROSSBOW);
            double stand = crossbow ? 7.0D : 15.0D;
            if (distance > stand || !canSee) {
                archer.getNavigation().moveTo(target, 1.0D);
            } else {
                archer.getNavigation().stop();
            }
            boolean drawing = archer.isUsingItem() && archer.getUsedItemHand() == InteractionHand.MAIN_HAND;
            if (crossbow) {
                if (CrossbowItem.isCharged(main)) {
                    if (canSee && cooldown <= 0 && distance < 28.0D) {
                        archer.fireCrossbow(target);
                        cooldown = 20 + archer.getRandom().nextInt(20);
                    }
                } else if (drawing) {
                    if (archer.getTicksUsingItem() >= CrossbowItem.getChargeDuration(main)) {
                        archer.finishCrossbowCharge();
                    }
                } else if (canSee && cooldown <= 0) {
                    archer.beginDraw();
                }
            } else if (main.is(Items.BOW)) {
                if (drawing) {
                    if (seeTime < -20) {
                        archer.cancelDraw();
                    } else if (canSee && archer.getTicksUsingItem() >= BOW_DRAW_TICKS) {
                        archer.fireBow(target);
                        cooldown = 15 + archer.getRandom().nextInt(10);
                    }
                } else if (canSee && cooldown <= 0) {
                    archer.beginDraw();
                }
            }
        }
    }
}
