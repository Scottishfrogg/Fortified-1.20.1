package net.scottishfrogg.fortifiedmod.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.AbstractIllager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.scottishfrogg.fortifiedmod.ModEntities;
import net.scottishfrogg.fortifiedmod.effect.ModEffects;
import net.scottishfrogg.fortifiedmod.item.ModItems;
import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.List;

public class WarlockEntity extends PathfinderMob {
    private static final double RANGE = 10.0D;
    private static final int THROW_INTERVAL = 60;
    private static final int PROSPERITY_COOLDOWN = 60 * 20;
    private static final int PROSPERITY_DURATION = 30 * 20;
    private static final int RAID_PROSPERITY_COOLDOWN = 2 * 60 * 20;
    private static final int RAID_PROSPERITY_DURATION = 55 * 20;
    private boolean drinking;
    private int nextThrowTick;
    private int nextProsperityTick;
    private int nextRaidProsperityTick;
    public WarlockEntity(EntityType<? extends WarlockEntity> type, Level level) {
        super(type, level);
        this.xpReward = 5;
        ((GroundPathNavigation) this.getNavigation()).setCanOpenDoors(true);
    }
    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }
    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new OpenDoorGoal(this, true));
        this.goalSelector.addGoal(2, new PotionGoal(this));
        this.goalSelector.addGoal(3, new MoveTowardsRestrictionGoal(this, 0.8D));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.7D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 5, true, false,
                target -> FighterEntity.isHostileTarget(target) && !target.hasEffect(ModEffects.PROSPERITY.get())));
    }
    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (drinking) {
            if (!isUsingItem()) {
                drinking = false;
                setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            }
        } else {
            Potion potion = chooseSelfPotion();
            if (potion != null) startDrinking(potion);
        }
    }
    @Nullable
    private Potion chooseSelfPotion() {
        if (random.nextFloat() < 0.15F && isEyeInFluid(FluidTags.WATER) && !hasEffect(MobEffects.WATER_BREATHING)) {
            return Potions.WATER_BREATHING;
        }
        DamageSource last = getLastDamageSource();
        if (random.nextFloat() < 0.15F && (isOnFire() || (last != null && last.is(DamageTypeTags.IS_FIRE)))
                && !hasEffect(MobEffects.FIRE_RESISTANCE)) {
            return Potions.FIRE_RESISTANCE;
        }
        if (random.nextFloat() < 0.05F && getHealth() < getMaxHealth()) {
            return Potions.HEALING;
        }
        LivingEntity target = getTarget();
        if (random.nextFloat() < 0.5F && target != null && !hasEffect(MobEffects.MOVEMENT_SPEED)
                && target.distanceToSqr(this) > 121.0D) {
            return Potions.SWIFTNESS;
        }
        return null;
    }
    private void startDrinking(Potion potion) {
        drinking = true;
        setItemSlot(EquipmentSlot.MAINHAND, PotionUtils.setPotion(new ItemStack(Items.POTION), potion));
        startUsingItem(InteractionHand.MAIN_HAND);
        if (!isSilent()) {
            level().playSound(null, getX(), getY(), getZ(), SoundEvents.WITCH_DRINK, getSoundSource(),
                    1.0F, 0.8F + random.nextFloat() * 0.4F);
        }
    }
    private void throwPotion(LivingEntity target, ItemStack potionStack) {
        Vec3 motion = target.getDeltaMovement();
        double dx = target.getX() + motion.x - getX();
        double dy = target.getEyeY() - 1.1D - getY();
        double dz = target.getZ() + motion.z - getZ();
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        ThrownPotion thrown = new ThrownPotion(level(), this);
        thrown.setItem(potionStack);
        thrown.setXRot(thrown.getXRot() + 20.0F);
        thrown.shoot(dx, dy + horizontal * 0.2D, dz, 0.75F, 8.0F);
        if (!isSilent()) {
            level().playSound(null, getX(), getY(), getZ(), SoundEvents.WITCH_THROW, getSoundSource(),
                    1.0F, 0.8F + random.nextFloat() * 0.4F);
        }
        level().addFreshEntity(thrown);
        swing(InteractionHand.MAIN_HAND);
    }
    private ItemStack attackPotion(LivingEntity target) {
        double dx = target.getX() - getX();
        double dz = target.getZ() - getZ();
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        Potion potion = Potions.HARMING;
        if (horizontal >= 8.0D && !target.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)) {
            potion = Potions.SLOWNESS;
        } else if (target.getHealth() >= 8.0F && !target.hasEffect(MobEffects.POISON)) {
            potion = Potions.POISON;
        } else if (horizontal <= 3.0D && !target.hasEffect(MobEffects.WEAKNESS) && random.nextFloat() < 0.25F) {
            potion = Potions.WEAKNESS;
        }
        return PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION), potion);
    }
    private ItemStack prosperityPotion(int duration) {
        ItemStack stack = new ItemStack(ModItems.PROSPEROUS_SPLASH_POTION.get());
        PotionUtils.setCustomEffects(stack, List.of(new MobEffectInstance(ModEffects.PROSPERITY.get(), duration)));
        stack.getOrCreateTag().putInt("CustomPotionColor", ModEffects.PROSPERITY.get().getColor());
        return stack;
    }
    private boolean isHealableAlly(LivingEntity entity) {
        if (entity == this || !entity.isAlive() || entity.getHealth() >= entity.getMaxHealth()) return false;
        if (!(entity instanceof Villager || entity instanceof FighterEntity
                || entity instanceof IronGolem || entity instanceof WarlockEntity || entity instanceof ConjurerEntity)) {
            return false;
        }
        return entity.getHealth() <= entity.getMaxHealth() * 0.4F || !entity.hasEffect(MobEffects.REGENERATION);
    }
    @Nullable
    private <T extends LivingEntity> T nearestVisible(Class<T> type, java.util.function.Predicate<? super T> filter) {
        AABB box = getBoundingBox().inflate(RANGE);
        T best = null;
        double bestDistance = Double.MAX_VALUE;
        for (T entity : level().getEntitiesOfClass(type, box, filter)) {
            double distance = distanceToSqr(entity);
            if (distance < bestDistance && distance <= RANGE * RANGE && getSensing().hasLineOfSight(entity)) {
                best = entity;
                bestDistance = distance;
            }
        }
        return best;
    }
    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        Item[] drops = {Items.GLASS_BOTTLE, Items.GLOWSTONE_DUST, Items.GUNPOWDER, Items.REDSTONE,
                Items.SPIDER_EYE, Items.STICK, Items.SUGAR};
        for (Item item : drops) {
            int count = random.nextInt(3) + random.nextInt(looting + 1);
            if (count > 0) spawnAtLocation(new ItemStack(item, count));
        }
    }
    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }
    @Nullable
    public static WarlockEntity convertFrom(ServerLevel level, Villager villager) {
        WarlockEntity warlock = ModEntities.WARLOCK.get().create(level);
        if (warlock == null) return null;
        warlock.copyPosition(villager);
        warlock.setYBodyRot(villager.yBodyRot);
        warlock.setYHeadRot(villager.getYHeadRot());
        if (villager.hasCustomName()) {
            warlock.setCustomName(villager.getCustomName());
            warlock.setCustomNameVisible(villager.isCustomNameVisible());
        }
        warlock.setPersistenceRequired();
        level.addFreshEntity(warlock);
        villager.discard();
        return warlock;
    }
    @Override
    protected SoundEvent getAmbientSound() { return SoundEvents.VILLAGER_AMBIENT; }
    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.VILLAGER_HURT; }
    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.VILLAGER_DEATH; }
    private static class PotionGoal extends Goal {
        private final WarlockEntity warlock;
        PotionGoal(WarlockEntity warlock) {
            this.warlock = warlock;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }
        @Override
        public boolean canUse() {
            LivingEntity target = warlock.getTarget();
            return target != null && target.isAlive() && !warlock.drinking;
        }
        @Override
        public boolean canContinueToUse() {
            return canUse();
        }
        @Override
        public void stop() {
            warlock.getNavigation().stop();
        }
        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }
        @Override
        public void tick() {
            LivingEntity enemy = warlock.getTarget();
            if (enemy == null) return;
            double distance = warlock.distanceTo(enemy);
            boolean canSee = warlock.getSensing().hasLineOfSight(enemy);
            warlock.getLookControl().setLookAt(enemy, 30.0F, 30.0F);
            if (distance > RANGE || !canSee) {
                warlock.getNavigation().moveTo(enemy, 1.0D);
            } else {
                warlock.getNavigation().stop();
            }
            if (warlock.tickCount < warlock.nextThrowTick || warlock.tickCount % 5 != 0) return;
            if (warlock.tickCount >= warlock.nextProsperityTick) {
                AbstractIllager illager = warlock.nearestVisible(AbstractIllager.class,
                        e -> e.isAlive() && !e.hasEffect(ModEffects.PROSPERITY.get()));
                if (illager != null) {
                    warlock.throwPotion(illager, warlock.prosperityPotion(PROSPERITY_DURATION));
                    warlock.nextProsperityTick = warlock.tickCount + PROSPERITY_COOLDOWN;
                    warlock.nextThrowTick = warlock.tickCount + THROW_INTERVAL;
                    return;
                }
            }
            if (warlock.tickCount >= warlock.nextRaidProsperityTick && warlock.level() instanceof ServerLevel serverLevel
                    && serverLevel.getRaidAt(warlock.blockPosition()) != null) {
                LivingEntity soldier = warlock.nearestVisible(LivingEntity.class, e -> e.isAlive()
                        && !e.hasEffect(ModEffects.PROSPERITY.get())
                        && ((e instanceof Villager villager && !villager.isBaby())
                        || e instanceof ArcherEntity || e instanceof WarriorEntity));
                if (soldier != null) {
                    warlock.throwPotion(soldier, warlock.prosperityPotion(RAID_PROSPERITY_DURATION));
                    warlock.nextRaidProsperityTick = warlock.tickCount + RAID_PROSPERITY_COOLDOWN;
                    warlock.nextThrowTick = warlock.tickCount + THROW_INTERVAL;
                    return;
                }
            }
            LivingEntity ally = warlock.nearestVisible(LivingEntity.class, warlock::isHealableAlly);
            if (ally != null) {
                Potion potion = ally.getHealth() <= ally.getMaxHealth() * 0.4F ? Potions.HEALING : Potions.REGENERATION;
                warlock.throwPotion(ally, PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION), potion));
                warlock.nextThrowTick = warlock.tickCount + THROW_INTERVAL;
                return;
            }
            if (canSee && distance <= RANGE) {
                warlock.throwPotion(enemy, warlock.attackPotion(enemy));
                warlock.nextThrowTick = warlock.tickCount + THROW_INTERVAL;
            }
        }
    }
}
