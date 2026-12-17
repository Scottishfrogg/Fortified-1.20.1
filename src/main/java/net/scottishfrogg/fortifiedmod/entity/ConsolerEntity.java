package net.scottishfrogg.fortifiedmod.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.gossip.GossipType;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import java.util.EnumSet;

public class ConsolerEntity extends PathfinderMob {
    private static final float LOW_HEALTH = 0.5F;
    private static final double SEARCH_RANGE = 24.0D;
    private static final double RAM_SPEED = 1.5D;
    private static final float HEAL_AMOUNT = 8.0F;
    private static final int REGENERATION_TICKS = 10 * 20;
    private static final int RESISTANCE_TICKS = 30 * 20;
    private static final int ABSORPTION_TICKS = 30 * 20;
    public ConsolerEntity(EntityType<? extends ConsolerEntity> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 20, true);
        this.setNoGravity(true);
        this.xpReward = 0;
    }
    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 16.0D)
                .add(Attributes.FLYING_SPEED, 0.25D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }
    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation navigation = new FlyingPathNavigation(this, level);
        navigation.setCanOpenDoors(false);
        navigation.setCanFloat(true);
        navigation.setCanPassDoors(true);
        return navigation;
    }
    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new RamAllyGoal(this));
        this.goalSelector.addGoal(2, new WaterAvoidingRandomFlyingGoal(this, 1.3D));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
    }
    private boolean isAlly(LivingEntity entity) {
        if (entity instanceof Player player) {
            if (player.isSpectator()) return false;
            for (Villager villager : level().getEntitiesOfClass(Villager.class, player.getBoundingBox().inflate(48.0D))) {
                int grudge = villager.getGossips().getReputation(player.getUUID(),
                        type -> type == GossipType.MINOR_NEGATIVE || type == GossipType.MAJOR_NEGATIVE);
                if (grudge < 0) return false;
            }
            return true;
        }
        return entity instanceof AbstractVillager || entity instanceof FighterEntity
                || entity instanceof WarlockEntity || entity instanceof ConjurerEntity || entity instanceof IronGolem;
    }
    private boolean needsHelp(LivingEntity entity) {
        return entity != this && entity.isAlive()
                && entity.getHealth() <= entity.getMaxHealth() * LOW_HEALTH
                && !entity.hasEffect(MobEffects.REGENERATION)
                && isAlly(entity);
    }
    private LivingEntity findPatient() {
        LivingEntity best = null;
        double bestDistance = Double.MAX_VALUE;
        for (LivingEntity entity : level().getEntitiesOfClass(LivingEntity.class,
                getBoundingBox().inflate(SEARCH_RANGE), this::needsHelp)) {
            double distance = distanceToSqr(entity);
            if (distance < bestDistance) {
                best = entity;
                bestDistance = distance;
            }
        }
        return best;
    }
    private void ram(LivingEntity target) {
        target.heal(HEAL_AMOUNT);
        target.addEffect(new MobEffectInstance(MobEffects.REGENERATION, REGENERATION_TICKS, 1));
        target.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, RESISTANCE_TICKS, 0));
        target.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, ABSORPTION_TICKS, 0));
        if (level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.HEART, target.getX(), target.getY(0.8D), target.getZ(),
                    6, 0.4D, 0.4D, 0.4D, 0.02D);
            serverLevel.playSound(null, target.blockPosition(), SoundEvents.ALLAY_ITEM_GIVEN,
                    getSoundSource(), 1.0F, 1.2F);
            serverLevel.broadcastEntityEvent(this, (byte) 60);
        }
        discard();
    }
    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }
    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }
    @Override
    protected SoundEvent getAmbientSound() { return SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM; }
    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.ALLAY_HURT; }
    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.ALLAY_DEATH; }
    private static class RamAllyGoal extends Goal {
        private final ConsolerEntity consoler;
        private LivingEntity patient;
        private int scanDelay;
        RamAllyGoal(ConsolerEntity consoler) {
            this.consoler = consoler;
            setFlags(EnumSet.of(Flag.MOVE));
        }
        @Override
        public boolean canUse() {
            if (scanDelay > 0) {
                scanDelay--;
                return false;
            }
            scanDelay = 10 + consoler.getRandom().nextInt(10);
            patient = consoler.findPatient();
            return patient != null;
        }
        @Override
        public boolean canContinueToUse() {
            return patient != null && consoler.needsHelp(patient);
        }
        @Override
        public void start() {
            consoler.setAggressive(true);
            consoler.playSound(SoundEvents.VEX_CHARGE, 1.0F, 1.0F);
        }
        @Override
        public void stop() {
            consoler.setAggressive(false);
            patient = null;
        }
        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }
        @Override
        public void tick() {
            if (patient == null) return;
            consoler.getMoveControl().setWantedPosition(patient.getX(), patient.getY(0.5D), patient.getZ(), RAM_SPEED);
            consoler.getLookControl().setLookAt(patient, 30.0F, 30.0F);
            if (consoler.getBoundingBox().intersects(patient.getBoundingBox().inflate(0.2D))) {
                consoler.ram(patient);
            }
        }
    }
}
