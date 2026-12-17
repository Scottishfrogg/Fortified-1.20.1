package net.scottishfrogg.fortifiedmod.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import java.util.ArrayList;

public class ZombieBruteEntity extends BruteEntity implements Enemy {
    public ZombieBruteEntity(EntityType<? extends ZombieBruteEntity> type, Level level) {
        super(type, level);
    }
    private static final EntityDataAccessor<Boolean> DATA_CONVERTING =
            SynchedEntityData.defineId(ZombieBruteEntity.class, EntityDataSerializers.BOOLEAN);
    private int conversionTime = -1;
    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_CONVERTING, false);
    }
    public boolean isConverting() {
        return this.entityData.get(DATA_CONVERTING);
    }
    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(Items.GOLDEN_APPLE) && hasEffect(MobEffects.WEAKNESS)) {
            if (!level().isClientSide && !isConverting()) {
                if (!player.getAbilities().instabuild) stack.shrink(1);
                conversionTime = 3600 + random.nextInt(2401);
                this.entityData.set(DATA_CONVERTING, true);
                removeEffect(MobEffects.WEAKNESS);
                addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, conversionTime, 0));
                level().broadcastEntityEvent(this, (byte) 16);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }
    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide && isAlive() && isSunBurnTick()) {
            ItemStack helmet = getItemBySlot(EquipmentSlot.HEAD);
            if (helmet.isEmpty()) {
                setSecondsOnFire(8);
            } else if (helmet.isDamageableItem()) {
                helmet.setDamageValue(helmet.getDamageValue() + random.nextInt(2));
                if (helmet.getDamageValue() >= helmet.getMaxDamage()) {
                    broadcastBreakEvent(EquipmentSlot.HEAD);
                    setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
                }
            }
        }
        if (!level().isClientSide && isConverting() && isAlive() && --conversionTime <= 0
                && level() instanceof ServerLevel server) {
            BruteEntity cured = BruteEntity.convertFrom(server, this);
            if (cured != null) {
                cured.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200, 0));
                server.levelEvent(null, 1027, cured.blockPosition(), 0);
            }
        }
    }
    @Override
    public void handleEntityEvent(byte id) {
        if (id == 16) {
            if (!isSilent()) {
                level().playLocalSound(getX(), getEyeY(), getZ(), SoundEvents.ZOMBIE_VILLAGER_CURE,
                        getSoundSource(), 1.0F + random.nextFloat(), random.nextFloat() * 0.7F + 0.3F, false);
            }
        } else {
            super.handleEntityEvent(id);
        }
    }
    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("ConversionTime", isConverting() ? conversionTime : -1);
    }
    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("ConversionTime", 99) && tag.getInt("ConversionTime") > -1) {
            conversionTime = tag.getInt("ConversionTime");
            this.entityData.set(DATA_CONVERTING, true);
        }
    }
    @Override
    protected void registerGoals() {
        super.registerGoals();
        for (var wrapped : new ArrayList<>(this.targetSelector.getAvailableGoals())) {
            this.targetSelector.removeGoal(wrapped.getGoal());
        }
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, Zombie.class, ZombieBruteEntity.class).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, false));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, FighterEntity.class, false));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, WarlockEntity.class, false));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, ConjurerEntity.class, false));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, 10, true, false,
                e -> !(e instanceof ZombieBruteEntity) && !(e instanceof IllagerBruteEntity)));
    }
    @Override
    protected boolean isAlly(LivingEntity entity) {
        return entity instanceof Enemy;
    }
    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.6F;
    }
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ZOMBIE_AMBIENT;
    }
    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ZOMBIE_HURT;
    }
    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ZOMBIE_DEATH;
    }
    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(SoundEvents.ZOMBIE_STEP, 0.15F, 0.7F);
    }
    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        spawnAtLocation(new ItemStack(Items.IRON_INGOT, Mth.nextInt(random, 2, 5) + random.nextInt(looting + 1)));
        spawnAtLocation(new ItemStack(Items.ROTTEN_FLESH, Mth.nextInt(random, 7, 12) + random.nextInt(looting + 1)));
    }
}
