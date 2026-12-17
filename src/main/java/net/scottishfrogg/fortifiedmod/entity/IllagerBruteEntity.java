package net.scottishfrogg.fortifiedmod.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.scottishfrogg.fortifiedmod.ModEntities;
import javax.annotation.Nullable;
import java.util.ArrayList;

public class IllagerBruteEntity extends BruteEntity implements Enemy {
    public IllagerBruteEntity(EntityType<? extends IllagerBruteEntity> type, Level level) {
        super(type, level);
    }
    @Override
    protected void registerGoals() {
        super.registerGoals();
        for (var wrapped : new ArrayList<>(this.targetSelector.getAvailableGoals())) {
            this.targetSelector.removeGoal(wrapped.getGoal());
        }
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this, Raider.class, IllagerBruteEntity.class).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, false));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, FighterEntity.class, false));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, WarlockEntity.class, false));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, ConjurerEntity.class, false));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, 10, true, false,
                e -> !(e instanceof IllagerBruteEntity) && !(e instanceof ZombieBruteEntity)));
    }
    @Override
    protected boolean isAlly(LivingEntity entity) {
        return entity instanceof Raider || entity instanceof IllagerBruteEntity;
    }
    @Nullable
    public static IllagerBruteEntity convertFrom(ServerLevel level, Mob old) {
        IllagerBruteEntity brute = ModEntities.ILLAGER_BRUTE.get().create(level);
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
        level.playSound(null, brute.blockPosition(), SoundEvents.EVOKER_PREPARE_ATTACK, brute.getSoundSource(), 1.0F, 0.6F);
        return brute;
    }
    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.6F;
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
    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        spawnAtLocation(new ItemStack(Items.GOLD_INGOT, Mth.nextInt(random, 16, 32) + random.nextInt(looting * 4 + 1)));
    }
}
