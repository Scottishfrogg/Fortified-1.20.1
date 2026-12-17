package net.scottishfrogg.fortifiedmod.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.scottishfrogg.fortifiedmod.ModEntities;
import javax.annotation.Nullable;
import java.util.EnumSet;

public class BruteEntity extends IronGolem {
    private static final double SLAM_RANGE = 4.0D;
    private static final double SLAM_FULL_DAMAGE_RANGE = 1.0D;
    private static final float SLAM_MAX_DAMAGE = 20.0F;
    private static final int SLAM_TICKS = 29;
    private static final int SLAM_IMPACT_TICK = 13;
    private static final int SLAM_COOLDOWN = 100;
    private static final double SLAM_TRIGGER_DISTANCE = 4.5D;
    private static final byte SLAM_EVENT = 70;
    public final AnimationState slamAnimationState = new AnimationState();
    private int slamClientTicks;
    private int slamCooldownEnd;
    public BruteEntity(EntityType<? extends BruteEntity> type, Level level) {
        super(type, level);
    }
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 140.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ATTACK_DAMAGE, 18.0D);
    }
    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new SlamGoal(this));
    }
    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit) {
            double resistance = target instanceof LivingEntity living
                    ? living.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) : 0.0D;
            target.setDeltaMovement(target.getDeltaMovement().add(0.0D, 0.5D * Math.max(0.0D, 1.0D - resistance), 0.0D));
            target.hurtMarked = true;
        }
        return hit;
    }
    protected boolean isAlly(LivingEntity entity) {
        return entity instanceof AbstractVillager || entity instanceof FighterEntity || entity instanceof WarlockEntity
                || entity instanceof ConjurerEntity || entity instanceof ConsolerEntity || entity instanceof IronGolem;
    }
    private boolean canSlam(LivingEntity entity) {
        if (entity == this || !entity.isAlive() || isAlly(entity)) return false;
        if (entity instanceof Player) return entity == getTarget();
        return true;
    }
    private void shockwave() {
        if (!(level() instanceof ServerLevel level)) return;
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class,
                getBoundingBox().inflate(SLAM_RANGE, 2.0D, SLAM_RANGE), this::canSlam)) {
            double gap = Math.max(0.0D, distanceTo(victim) - (getBbWidth() + victim.getBbWidth()) / 2.0D);
            if (gap >= SLAM_RANGE) continue;
            double factor = gap <= SLAM_FULL_DAMAGE_RANGE ? 1.0D
                    : (SLAM_RANGE - gap) / (SLAM_RANGE - SLAM_FULL_DAMAGE_RANGE);
            victim.hurt(damageSources().mobAttack(this), (float) (SLAM_MAX_DAMAGE * factor));
            Vec3 away = victim.position().subtract(position()).multiply(1.0D, 0.0D, 1.0D).normalize();
            victim.setDeltaMovement(victim.getDeltaMovement().add(away.x * 0.6D * factor, 0.3D + 0.4D * factor, away.z * 0.6D * factor));
            victim.hurtMarked = true;
        }
        BlockState ground = level.getBlockState(blockPosition().below());
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground),
                getX(), getY() + 0.1D, getZ(), 60, SLAM_RANGE / 2.0D, 0.1D, SLAM_RANGE / 2.0D, 0.15D);
        level.sendParticles(ParticleTypes.CLOUD, getX(), getY() + 0.1D, getZ(), 20, SLAM_RANGE / 2.0D, 0.05D, SLAM_RANGE / 2.0D, 0.05D);
        level.playSound(null, blockPosition(), SoundEvents.GENERIC_EXPLODE, getSoundSource(), 0.8F, 0.7F);
        level.playSound(null, blockPosition(), villagerVoice() ? SoundEvents.VILLAGER_NO : SoundEvents.IRON_GOLEM_DAMAGE, getSoundSource(), 1.0F, 0.5F);
    }
    private boolean villagerVoice() {
        return !(this instanceof Enemy);
    }
    @Override
    public float getVoicePitch() {
        return villagerVoice() ? super.getVoicePitch() * 0.6F : super.getVoicePitch();
    }
    @Override
    protected SoundEvent getAmbientSound() {
        return villagerVoice() ? SoundEvents.VILLAGER_AMBIENT : super.getAmbientSound();
    }
    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return villagerVoice() ? SoundEvents.VILLAGER_HURT : super.getHurtSound(source);
    }
    @Override
    protected SoundEvent getDeathSound() {
        return villagerVoice() ? SoundEvents.VILLAGER_DEATH : super.getDeathSound();
    }
    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        if (villagerVoice()) {
            SoundType type = state.getSoundType();
            playSound(type.getStepSound(), type.getVolume() * 0.3F, type.getPitch() * 0.7F);
        } else {
            super.playStepSound(pos, state);
        }
    }
    @Override
    public void playSound(SoundEvent sound, float volume, float pitch) {
        if (villagerVoice() && sound == SoundEvents.IRON_GOLEM_ATTACK) {
            super.playSound(SoundEvents.VILLAGER_NO, volume, pitch * 0.5F);
        } else {
            super.playSound(sound, volume, pitch);
        }
    }
    @Override
    public void handleEntityEvent(byte id) {
        if (id == SLAM_EVENT) {
            slamAnimationState.start(tickCount);
            slamClientTicks = SLAM_TICKS;
        } else {
            super.handleEntityEvent(id);
        }
    }
    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide && slamClientTicks > 0 && --slamClientTicks == 0) {
            slamAnimationState.stop();
        }
    }
    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        spawnAtLocation(new ItemStack(Items.EMERALD, Mth.nextInt(random, 16, 32) + random.nextInt(looting * 4 + 1)));
    }
    @Nullable
    public static BruteEntity convertFrom(ServerLevel level, Mob old) {
        BruteEntity brute = ModEntities.VILLAGER_BRUTE.get().create(level);
        if (brute == null) return null;
        brute.copyPosition(old);
        brute.setYBodyRot(old.yBodyRot);
        brute.setYHeadRot(old.getYHeadRot());
        if (old.hasCustomName()) {
            brute.setCustomName(old.getCustomName());
            brute.setCustomNameVisible(old.isCustomNameVisible());
        }
        brute.setPersistenceRequired();
        level.addFreshEntity(brute);
        old.discard();
        level.playSound(null, brute.blockPosition(), SoundEvents.ZOMBIE_VILLAGER_CONVERTED, brute.getSoundSource(), 1.0F, 0.6F);
        return brute;
    }
    private static class SlamGoal extends Goal {
        private final BruteEntity brute;
        private int ticks;
        SlamGoal(BruteEntity brute) {
            this.brute = brute;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }
        @Override
        public boolean canUse() {
            LivingEntity target = brute.getTarget();
            return target != null && target.isAlive() && brute.tickCount >= brute.slamCooldownEnd
                    && brute.distanceTo(target) <= SLAM_TRIGGER_DISTANCE
                    && brute.getSensing().hasLineOfSight(target)
                    && brute.getRandom().nextInt(4) == 0;
        }
        @Override
        public boolean canContinueToUse() {
            return ticks < SLAM_TICKS;
        }
        @Override
        public void start() {
            ticks = 0;
            brute.getNavigation().stop();
            brute.level().broadcastEntityEvent(brute, SLAM_EVENT);
        }
        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }
        @Override
        public void tick() {
            ticks++;
            LivingEntity target = brute.getTarget();
            if (target != null) brute.getLookControl().setLookAt(target, 30.0F, 30.0F);
            if (ticks == SLAM_IMPACT_TICK) brute.shockwave();
        }
        @Override
        public void stop() {
            brute.slamCooldownEnd = brute.tickCount + SLAM_COOLDOWN + brute.getRandom().nextInt(40);
        }
    }
}
