package net.scottishfrogg.fortifiedmod.entity;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class MudGolemEntity extends IronGolem {
    private static final double REACH_SQR = 4.0D;
    public MudGolemEntity(EntityType<? extends MudGolemEntity> type, Level level) {
        super(type, level);
    }
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 15.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D);
    }
    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.getAvailableGoals().removeIf(wrapped -> wrapped.getGoal() instanceof MeleeAttackGoal);
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0D, true) {
            @Override
            protected double getAttackReachSqr(LivingEntity target) {
                return Math.max(super.getAttackReachSqr(target), REACH_SQR);
            }
        });
    }
    @Override
    public boolean doHurtTarget(net.minecraft.world.entity.Entity target) {
        level().broadcastEntityEvent(this, (byte) 4);
        boolean hit = target.hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE));
        if (hit) doEnchantDamageEffects(this, target);
        playSound(SoundEvents.IRON_GOLEM_ATTACK, 1.0F, 1.0F);
        return hit;
    }
    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        return InteractionResult.PASS;
    }
    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        int count = Mth.nextInt(random, 1, 3) + (looting > 0 ? random.nextInt(looting + 1) : 0);
        spawnAtLocation(new ItemStack(Items.MUD, count));
    }
    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.MUD_HIT;
    }
    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.MUD_BREAK;
    }
    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(SoundEvents.MUD_STEP, 1.0F, 1.0F);
    }
}
