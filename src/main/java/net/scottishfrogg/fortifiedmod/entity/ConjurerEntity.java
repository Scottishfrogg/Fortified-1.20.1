package net.scottishfrogg.fortifiedmod.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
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
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.scottishfrogg.fortifiedmod.ModEntities;
import javax.annotation.Nullable;
import java.util.EnumSet;

public class ConjurerEntity extends PathfinderMob {
    private static final EntityDataAccessor<Byte> DATA_CASTING =
            SynchedEntityData.defineId(ConjurerEntity.class, EntityDataSerializers.BYTE);
    private static final int WARMUP_TICKS = 100;
    private static final int CASTING_TICKS = WARMUP_TICKS + 20;
    private static final int INTERVAL_TICKS = 340;
    private static final int MAX_NEARBY_GOLEMS = 3;
    private static final int MAX_NEARBY_CONSOLERS = 6;
    private static final float LOW_HEALTH = 0.5F;
    private static final double HAND_SIDE = 0.9D;
    private static final double HAND_HEIGHT = 1.95D;
    private int castingTicks;
    private int nextCastTick;
    private boolean summonGolem;
    public ConjurerEntity(EntityType<? extends ConjurerEntity> type, Level level) {
        super(type, level);
        this.xpReward = 10;
        ((GroundPathNavigation) this.getNavigation()).setCanOpenDoors(true);
    }
    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.5D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }
    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_CASTING, (byte) 0);
    }
    public boolean isCastingSpell() {
        return level().isClientSide ? entityData.get(DATA_CASTING) > 0 : castingTicks > 0;
    }
    private void setCasting(boolean casting) {
        entityData.set(DATA_CASTING, (byte) (casting ? 1 : 0));
    }
    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new CastingGoal(this));
        this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, LivingEntity.class, 8.0F, 0.6D, 1.0D,
                FighterEntity::isHostileTarget));
        this.goalSelector.addGoal(3, new OpenDoorGoal(this, true));
        this.goalSelector.addGoal(4, new SummonGoal(this));
        this.goalSelector.addGoal(5, new MoveTowardsRestrictionGoal(this, 0.8D));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 5, true, false,
                FighterEntity::isHostileTarget));
    }
    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (castingTicks > 0) {
            castingTicks--;
            if (castingTicks == 0) setCasting(false);
        }
    }
    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide && isCastingSpell()) {
            float angle = yBodyRot * ((float) Math.PI / 180F);
            float dx = Mth.cos(angle);
            float dz = Mth.sin(angle);
            double wave = Mth.cos(tickCount * 0.6662F) * 0.05D;
            level().addParticle(ParticleTypes.ENTITY_EFFECT, getX() + dx * HAND_SIDE, getY() + HAND_HEIGHT + wave,
                    getZ() + dz * HAND_SIDE, 0.7D, 0.7D, 0.8D);
            level().addParticle(ParticleTypes.ENTITY_EFFECT, getX() - dx * HAND_SIDE, getY() + HAND_HEIGHT + wave,
                    getZ() - dz * HAND_SIDE, 0.7D, 0.7D, 0.8D);
        }
    }
    private int nearbyGolems() {
        return level().getEntitiesOfClass(MudGolemEntity.class, getBoundingBox().inflate(32.0D)).size();
    }
    private int nearbyConsolers() {
        return level().getEntitiesOfClass(ConsolerEntity.class, getBoundingBox().inflate(32.0D)).size();
    }
    private boolean roomForSummons() {
        return nearbyGolems() < MAX_NEARBY_GOLEMS || nearbyConsolers() < MAX_NEARBY_CONSOLERS;
    }
    private boolean someoneIsLow() {
        if (getHealth() <= getMaxHealth() * LOW_HEALTH) return true;
        for (LivingEntity ally : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(24.0D),
                e -> e != this && e.isAlive() && (e instanceof AbstractVillager || e instanceof FighterEntity
                        || e instanceof WarlockEntity || e instanceof ConjurerEntity || e instanceof IronGolem
                        || e instanceof ConsolerEntity))) {
            if (ally.getHealth() <= ally.getMaxHealth() * LOW_HEALTH) return true;
        }
        return false;
    }
    private void chooseSummon() {
        boolean golemOk = nearbyGolems() < MAX_NEARBY_GOLEMS;
        boolean consolerOk = nearbyConsolers() < MAX_NEARBY_CONSOLERS;
        boolean wantConsolers = someoneIsLow();
        summonGolem = wantConsolers ? !consolerOk && golemOk : golemOk || !consolerOk;
    }
    private void summon() {
        if (!(level() instanceof ServerLevel serverLevel)) return;
        castingTicks = 0;
        setCasting(false);
        if (summonGolem) {
            spawnNearby(serverLevel, ModEntities.MUD_GOLEM.get());
        } else {
            spawnNearby(serverLevel, ModEntities.CONSOLER.get());
            spawnNearby(serverLevel, ModEntities.CONSOLER.get());
        }
    }
    private <T extends Mob> void spawnNearby(ServerLevel level, EntityType<T> type) {
        T mob = type.create(level);
        if (mob == null) return;
        for (int attempt = 0; attempt < 30; attempt++) {
            BlockPos pos = blockPosition().offset(-3 + random.nextInt(7), -1 + random.nextInt(4), -3 + random.nextInt(7));
            mob.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, random.nextFloat() * 360.0F, 0.0F);
            if (level.noCollision(mob)) {
                place(level, mob, pos);
                return;
            }
        }
        BlockPos here = blockPosition();
        mob.moveTo(getX(), getY() + 0.1D, getZ(), random.nextFloat() * 360.0F, 0.0F);
        place(level, mob, here);
    }
    private void place(ServerLevel level, Mob mob, BlockPos pos) {
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.MOB_SUMMONED, null, null);
        if (mob instanceof MudGolemEntity golem) golem.setPlayerCreated(true);
        level.addFreshEntity(mob);
        double x = mob.getX();
        double y = mob.getY() + mob.getBbHeight() / 2.0D;
        double z = mob.getZ();
        level.sendParticles(ParticleTypes.POOF, x, y, z, 25, mob.getBbWidth() / 2.0D, mob.getBbHeight() / 3.0D, mob.getBbWidth() / 2.0D, 0.05D);
        level.sendParticles(ParticleTypes.WITCH, x, y, z, 15, mob.getBbWidth() / 2.0D, mob.getBbHeight() / 3.0D, mob.getBbWidth() / 2.0D, 0.1D);
    }
    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        spawnAtLocation(new ItemStack(Items.EMERALD, 1 + random.nextInt(3 + looting)));
        spawnAtLocation(new ItemStack(Items.TOTEM_OF_UNDYING));
    }
    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }
    @Nullable
    public static ConjurerEntity convertFrom(ServerLevel level, Villager villager) {
        ConjurerEntity conjurer = ModEntities.CONJURER.get().create(level);
        if (conjurer == null) return null;
        conjurer.copyPosition(villager);
        conjurer.setYBodyRot(villager.yBodyRot);
        conjurer.setYHeadRot(villager.getYHeadRot());
        if (villager.hasCustomName()) {
            conjurer.setCustomName(villager.getCustomName());
            conjurer.setCustomNameVisible(villager.isCustomNameVisible());
        }
        conjurer.setPersistenceRequired();
        level.addFreshEntity(conjurer);
        villager.discard();
        return conjurer;
    }
    @Override
    protected SoundEvent getAmbientSound() { return SoundEvents.VILLAGER_AMBIENT; }
    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.VILLAGER_HURT; }
    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.VILLAGER_DEATH; }
    private static class CastingGoal extends Goal {
        private final ConjurerEntity conjurer;
        CastingGoal(ConjurerEntity conjurer) {
            this.conjurer = conjurer;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }
        @Override public boolean canUse() { return conjurer.castingTicks > 0; }
        @Override public boolean canContinueToUse() { return conjurer.castingTicks > 0; }
        @Override public void start() { conjurer.getNavigation().stop(); }
        @Override
        public void tick() {
            LivingEntity target = conjurer.getTarget();
            if (target != null) conjurer.getLookControl().setLookAt(target, 30.0F, 30.0F);
        }
    }
    private static class SummonGoal extends Goal {
        private final ConjurerEntity conjurer;
        private int warmup;
        SummonGoal(ConjurerEntity conjurer) {
            this.conjurer = conjurer;
        }
        @Override
        public boolean canUse() {
            LivingEntity target = conjurer.getTarget();
            return target != null && target.isAlive() && conjurer.castingTicks <= 0
                    && conjurer.tickCount >= conjurer.nextCastTick && conjurer.roomForSummons();
        }
        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }
        @Override
        public boolean canContinueToUse() {
            return warmup > 0;
        }
        @Override
        public void start() {
            warmup = WARMUP_TICKS;
            conjurer.chooseSummon();
            conjurer.castingTicks = CASTING_TICKS;
            conjurer.nextCastTick = conjurer.tickCount + INTERVAL_TICKS;
            conjurer.setCasting(true);
            conjurer.playSound(SoundEvents.EVOKER_PREPARE_SUMMON, 1.0F, 1.0F);
        }
        @Override
        public void tick() {
            if (--warmup == 0) {
                conjurer.summon();
                conjurer.playSound(SoundEvents.EVOKER_CAST_SPELL, 1.0F, 1.0F);
            }
        }
    }
}
