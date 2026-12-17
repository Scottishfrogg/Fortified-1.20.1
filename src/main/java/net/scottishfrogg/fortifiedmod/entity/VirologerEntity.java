package net.scottishfrogg.fortifiedmod.entity;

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
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.AbstractIllager;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.scottishfrogg.fortifiedmod.effect.ModEffects;
import net.scottishfrogg.fortifiedmod.item.ModItems;
import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.List;
import java.util.function.Predicate;

public class VirologerEntity extends AbstractIllager {
    private static final double RANGE = 10.0D;
    private static final int POTION_INTERVAL = 20 * 20;
    private static final int MALEVOLENCE_COOLDOWN = 60 * 20;
    private static final int MALEVOLENCE_DURATION = 30 * 20;
    private static final int BRUTE_COOLDOWN = 2 * 60 * 20;
    private static final int BRUTE_DURATION = 60 * 20;
    private static final int HURT_SPEED_TICKS = 5 * 20;
    private boolean drinking;
    private int nextPotionTick;
    private int nextMalevolenceTick;
    private int nextRaidBruteTick;
    public VirologerEntity(EntityType<? extends VirologerEntity> type, Level level) {
        super(type, level);
        this.xpReward = 10;
        ((GroundPathNavigation) this.getNavigation()).setCanOpenDoors(true);
    }
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.45D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }
    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.getAvailableGoals().removeIf(wrapped -> wrapped.getGoal() instanceof OpenDoorGoal);
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new OpenDoorGoal(this, true));
        this.goalSelector.addGoal(2, new PotionGoal(this));
        this.goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 0.6D));
        this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 3.0F, 1.0F));
        this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 8.0F));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, Raider.class).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, false));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, FighterEntity.class, false));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, WarlockEntity.class, false));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, ConjurerEntity.class, false));
    }
    @Override
    public IllagerArmPose getArmPose() {
        return isCelebrating() ? IllagerArmPose.CELEBRATING : IllagerArmPose.CROSSED;
    }
    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (hurt && !level().isClientSide && isAlive()) {
            addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, HURT_SPEED_TICKS, 1));
        }
        return hurt;
    }
    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (drinking) {
            if (!isUsingItem()) {
                drinking = false;
                setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            }
        } else if (tickCount >= nextPotionTick) {
            Potion potion = chooseSelfPotion();
            if (potion != null) {
                startDrinking(potion);
                nextPotionTick = tickCount + POTION_INTERVAL;
            }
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
    private ItemStack malevolencePotion() {
        return malevolencePotion(MALEVOLENCE_DURATION);
    }
    private ItemStack malevolencePotion(int duration) {
        ItemStack stack = new ItemStack(ModItems.MALEVOLENT_SPLASH_POTION.get());
        PotionUtils.setCustomEffects(stack, List.of(new MobEffectInstance(ModEffects.MALEVOLENCE.get(), duration)));
        stack.getOrCreateTag().putInt("CustomPotionColor", ModEffects.MALEVOLENCE.get().getColor());
        return stack;
    }
    private boolean canConvert(LivingEntity entity) {
        if (!entity.isAlive() || entity.hasEffect(ModEffects.MALEVOLENCE.get())) return false;
        return (entity instanceof Villager villager && !villager.isBaby())
                || entity instanceof WarriorEntity || entity instanceof ArcherEntity || entity instanceof ConjurerEntity;
    }
    private static boolean isVillageSide(LivingEntity entity) {
        return entity instanceof AbstractVillager || entity instanceof FighterEntity
                || entity instanceof WarlockEntity || entity instanceof ConjurerEntity;
    }
    private boolean isHealableAlly(LivingEntity entity) {
        if (entity == this || !entity.isAlive() || !(entity instanceof Raider)
                || entity.getHealth() >= entity.getMaxHealth()) {
            return false;
        }
        return entity.getHealth() <= entity.getMaxHealth() * 0.4F || !entity.hasEffect(MobEffects.REGENERATION);
    }
    @Nullable
    private <T extends LivingEntity> T nearestVisible(Class<T> type, Predicate<? super T> filter) {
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
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        spawnAtLocation(new ItemStack(Items.EMERALD, 1 + random.nextInt(3 + looting)));
        spawnAtLocation(ModItems.MALEVOLENT_SPLASH_POTION.get().getDefaultInstance());
        Item[] drops = {Items.GLASS_BOTTLE, Items.GLOWSTONE_DUST, Items.GUNPOWDER, Items.REDSTONE,
                Items.SPIDER_EYE, Items.STICK, Items.SUGAR};
        for (Item item : drops) {
            int count = random.nextInt(3) + random.nextInt(looting + 1);
            if (count > 0) spawnAtLocation(new ItemStack(item, count));
        }
    }
    @Override
    public void applyRaidBuffs(int wave, boolean unusedFlag) {
    }
    @Override
    public SoundEvent getCelebrateSound() {
        return SoundEvents.EVOKER_CELEBRATE;
    }
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.WITCH_AMBIENT;
    }
    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WITCH_HURT;
    }
    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WITCH_DEATH;
    }
    private static class PotionGoal extends Goal {
        private final VirologerEntity virologer;
        PotionGoal(VirologerEntity virologer) {
            this.virologer = virologer;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }
        @Override
        public boolean canUse() {
            LivingEntity target = virologer.getTarget();
            return target != null && target.isAlive() && !virologer.drinking;
        }
        @Override
        public boolean canContinueToUse() {
            return canUse();
        }
        @Override
        public void stop() {
            virologer.getNavigation().stop();
        }
        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }
        @Override
        public void tick() {
            LivingEntity enemy = virologer.getTarget();
            if (enemy == null) return;
            double distance = virologer.distanceTo(enemy);
            boolean canSee = virologer.getSensing().hasLineOfSight(enemy);
            virologer.getLookControl().setLookAt(enemy, 30.0F, 30.0F);
            if (distance > RANGE || !canSee) {
                virologer.getNavigation().moveTo(enemy, 1.0D);
            } else {
                virologer.getNavigation().stop();
            }
            if (virologer.tickCount < virologer.nextPotionTick || virologer.tickCount % 5 != 0) return;
            if (virologer.tickCount >= virologer.nextMalevolenceTick) {
                LivingEntity convertible = virologer.nearestVisible(LivingEntity.class, virologer::canConvert);
                if (convertible != null) {
                    virologer.throwPotion(convertible, virologer.malevolencePotion());
                    virologer.nextMalevolenceTick = virologer.tickCount + MALEVOLENCE_COOLDOWN;
                    virologer.nextPotionTick = virologer.tickCount + POTION_INTERVAL;
                    return;
                }
            }
            if (virologer.tickCount >= virologer.nextRaidBruteTick && virologer.level() instanceof net.minecraft.server.level.ServerLevel serverLevel
                    && serverLevel.getRaidAt(virologer.blockPosition()) != null) {
                LivingEntity illager = virologer.nearestVisible(AbstractIllager.class, e -> e.isAlive()
                        && !(e instanceof VirologerEntity) && !e.hasEffect(ModEffects.MALEVOLENCE.get()));
                if (illager != null) {
                    virologer.throwPotion(illager, virologer.malevolencePotion(BRUTE_DURATION));
                    virologer.nextRaidBruteTick = virologer.tickCount + BRUTE_COOLDOWN;
                    virologer.nextPotionTick = virologer.tickCount + POTION_INTERVAL;
                    return;
                }
            }
            LivingEntity ally = virologer.nearestVisible(LivingEntity.class, virologer::isHealableAlly);
            if (ally != null) {
                Potion potion = ally.getHealth() <= ally.getMaxHealth() * 0.4F ? Potions.HEALING : Potions.REGENERATION;
                virologer.throwPotion(ally, PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION), potion));
                virologer.nextPotionTick = virologer.tickCount + POTION_INTERVAL;
                return;
            }
            if (canSee && distance <= RANGE && !isVillageSide(enemy)) {
                virologer.throwPotion(enemy, virologer.attackPotion(enemy));
                virologer.nextPotionTick = virologer.tickCount + POTION_INTERVAL;
            }
        }
    }
}
