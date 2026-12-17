package net.scottishfrogg.fortifiedmod.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.AbstractIllager;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import javax.annotation.Nullable;
import java.util.EnumSet;

public class IllagerEntity extends AbstractIllager {
    private static final EntityDataAccessor<Boolean> PILLAGE_BORN = SynchedEntityData.defineId(IllagerEntity.class, EntityDataSerializers.BOOLEAN);
    public IllagerEntity(EntityType<? extends IllagerEntity> type, Level level) {
        super(type, level);
        this.setCanPickUpLoot(true);
        ((GroundPathNavigation) this.getNavigation()).setCanOpenDoors(true);
    }
    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(PILLAGE_BORN, false);
    }
    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("PillageBorn", isPillageBorn());
    }
    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setPillageBorn(tag.getBoolean("PillageBorn"));
    }
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
                                        @Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData, dataTag);
        if (reason == MobSpawnType.SPAWN_EGG || reason == MobSpawnType.DISPENSER) {
            setPillageBorn(this.random.nextBoolean());
        }
        return data;
    }
    public boolean isPillageBorn() {
        return this.entityData.get(PILLAGE_BORN);
    }
    public void setPillageBorn(boolean pillageBorn) {
        this.entityData.set(PILLAGE_BORN, pillageBorn);
    }
    public static AttributeSupplier.Builder createAttributes() {
        return net.minecraft.world.entity.monster.Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.35D)
                .add(Attributes.FOLLOW_RANGE, 24.0D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D);
    }
    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.getAvailableGoals().removeIf(wrapped -> wrapped.getGoal() instanceof OpenDoorGoal);
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new OpenDoorGoal(this, true));
        this.goalSelector.addGoal(2, new FetchWeaponGoal(this));
        this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.0D, false));
        this.goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 0.6D));
        this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 3.0F, 1.0F));
        this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 8.0F));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, Raider.class).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, false));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true));
    }
    @Override
    public IllagerArmPose getArmPose() {
        if (isAggressive()) return IllagerArmPose.ATTACKING;
        return isCelebrating() ? IllagerArmPose.CELEBRATING : IllagerArmPose.CROSSED;
    }
    public static boolean isWeapon(ItemStack stack) {
        return stack.getItem() instanceof SwordItem || stack.getItem() instanceof AxeItem;
    }
    @Override
    public boolean wantsToPickUp(ItemStack stack) {
        return isWeapon(stack) && !isWeapon(getMainHandItem());
    }
    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);
        dropSome(Items.EMERALD, 2, looting);
        dropSome(Items.PAPER, 2, looting);
        dropSome(Items.ARROW, 3, looting);
        dropSome(Items.IRON_NUGGET, 3, looting);
    }
    private void dropSome(Item item, int max, int looting) {
        int count = random.nextInt(max + 1) + (looting > 0 ? random.nextInt(looting + 1) : 0);
        if (count > 0) spawnAtLocation(new ItemStack(item, count));
    }
    @Override
    public void applyRaidBuffs(int wave, boolean unusedFlag) {
    }
    @Override
    public SoundEvent getCelebrateSound() {
        return SoundEvents.VINDICATOR_CELEBRATE;
    }
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.VINDICATOR_AMBIENT;
    }
    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.VINDICATOR_HURT;
    }
    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.VINDICATOR_DEATH;
    }
    private static class FetchWeaponGoal extends Goal {
        private final IllagerEntity illager;
        private ItemEntity weapon;
        private int scanDelay;
        FetchWeaponGoal(IllagerEntity illager) {
            this.illager = illager;
            setFlags(EnumSet.of(Flag.MOVE));
        }
        @Override
        public boolean canUse() {
            if (isWeapon(illager.getMainHandItem()) || illager.getTarget() != null) return false;
            if (!illager.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return false;
            if (scanDelay > 0) {
                scanDelay--;
                return false;
            }
            scanDelay = 20 + illager.getRandom().nextInt(20);
            weapon = null;
            double best = Double.MAX_VALUE;
            for (ItemEntity item : illager.level().getEntitiesOfClass(ItemEntity.class,
                    illager.getBoundingBox().inflate(16.0D, 4.0D, 16.0D),
                    entity -> entity.isAlive() && illager.wantsToPickUp(entity.getItem()))) {
                double distance = illager.distanceToSqr(item);
                if (distance < best) {
                    best = distance;
                    weapon = item;
                }
            }
            return weapon != null;
        }
        @Override
        public boolean canContinueToUse() {
            return weapon != null && weapon.isAlive() && !isWeapon(illager.getMainHandItem())
                    && illager.getTarget() == null && illager.wantsToPickUp(weapon.getItem());
        }
        @Override
        public void tick() {
            if (illager.getNavigation().isDone()) illager.getNavigation().moveTo(weapon, 1.0D);
        }
        @Override
        public void stop() {
            weapon = null;
        }
    }
}
