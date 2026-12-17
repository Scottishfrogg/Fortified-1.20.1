package net.scottishfrogg.fortifiedmod.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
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
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import javax.annotation.Nullable;
import java.util.EnumSet;

public abstract class FighterEntity extends PathfinderMob {
    private static final int INVENTORY_SIZE = 4;
    private static final int SHIELD_MAX_HITS = 3;
    private static final int SHIELD_COOLDOWN_TICKS = 50 * 20;
    private static final int STARTING_APPLES = 5;
    private static final float APPLE_HEAL = 6.0F;
    protected final SimpleContainer inventory = new SimpleContainer(INVENTORY_SIZE);
    private int shieldHits;
    private int shieldCooldownEnd;
    private int noShieldUntil;
    private boolean eating;
    private int applesBeforeEating;
    private int eatCooldownEnd;
    protected FighterEntity(EntityType<? extends FighterEntity> type, Level level) {
        super(type, level);
        this.xpReward = 5;
        ((GroundPathNavigation) this.getNavigation()).setCanOpenDoors(true);
    }
    protected abstract void registerAttackGoals();
    protected abstract ItemStack chooseMainHand();
    protected abstract boolean isAllowedItem(ItemStack stack);
    protected abstract void giveStarterGear();
    protected boolean canHoldShieldWith(ItemStack mainHand) {
        return true;
    }
    protected float shieldRange() {
        return 12.0F;
    }
    protected void fighterTick() {}
    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new EatAppleGoal(this));
        this.goalSelector.addGoal(2, new RaiseShieldGoal(this));
        this.goalSelector.addGoal(3, new OpenDoorGoal(this, true));
        registerAttackGoals();
        this.goalSelector.addGoal(5, new MoveTowardsRestrictionGoal(this, 0.8D));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 5, true, false,
                FighterEntity::isHostileTarget));
    }
    public static boolean isHostileTarget(LivingEntity target) {
        return target instanceof Enemy && !(target instanceof ZombifiedPiglin) && !(target instanceof FighterEntity);
    }
    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (eating && !isUsingItem()) {
            finishEating();
        }
        fighterTick();
        syncHands();
    }
    protected ItemStack find(Item item) {
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (!stack.isEmpty() && stack.is(item)) return stack;
        }
        return ItemStack.EMPTY;
    }
    public ItemStack getShield() { return find(Items.SHIELD); }
    public ItemStack getApples() { return find(Items.APPLE); }
    public boolean acceptItem(ItemStack stack) {
        if (!isAllowedItem(stack) || !find(stack.getItem()).isEmpty()) return false;
        inventory.addItem(stack);
        syncHands();
        return true;
    }
    public void giveApples() {
        inventory.addItem(new ItemStack(Items.APPLE, STARTING_APPLES));
    }
    public void syncHands() {
        if (eating) return;
        ItemStack weapon = chooseMainHand();
        if (getMainHandItem() != weapon) setItemSlot(EquipmentSlot.MAINHAND, weapon);
        ItemStack shield = canHoldShieldWith(weapon) ? getShield() : ItemStack.EMPTY;
        if (getOffhandItem() != shield) setItemSlot(EquipmentSlot.OFFHAND, shield);
    }
    private boolean underAttack() {
        LivingEntity attacker = getLastHurtByMob();
        float range = shieldRange();
        return attacker != null && attacker.isAlive()
                && tickCount - getLastHurtByMobTimestamp() < 100
                && distanceToSqr(attacker) < range * range;
    }
    public boolean shouldRaiseShield() {
        if (getShield().isEmpty() || eating || tickCount < shieldCooldownEnd || tickCount < noShieldUntil) return false;
        if (!canHoldShieldWith(chooseMainHand())) return false;
        if (isUsingItem() && getUsedItemHand() == InteractionHand.MAIN_HAND) return false;
        return underAttack();
    }
    public void raiseShield() {
        shieldHits = 0;
        syncHands();
        if (!isUsingItem() && !getOffhandItem().isEmpty()) {
            startUsingItem(InteractionHand.OFF_HAND);
        }
    }
    public void lowerShield() {
        if (isUsingItem() && getUsedItemHand() == InteractionHand.OFF_HAND) {
            stopUsingItem();
        }
    }
    public void delayShield(int ticks) {
        noShieldUntil = Math.max(noShieldUntil, tickCount + ticks);
    }
    @Override
    protected void hurtCurrentlyUsedShield(float damage) {
        if (++shieldHits >= SHIELD_MAX_HITS) {
            shieldHits = 0;
            shieldCooldownEnd = tickCount + SHIELD_COOLDOWN_TICKS;
            lowerShield();
            level().broadcastEntityEvent(this, (byte) 30);
        }
    }
    public boolean isEating() { return eating; }
    public boolean wantsToEat() {
        if (eating || tickCount < eatCooldownEnd || getApples().isEmpty()) return false;
        float ratio = getHealth() / getMaxHealth();
        if (ratio > 0.5F) return false;
        LivingEntity target = getTarget();
        boolean engaged = target != null && target.isAlive() && distanceToSqr(target) < 25.0D;
        return !engaged || ratio <= 0.25F;
    }
    public void startEating() {
        ItemStack apples = getApples();
        if (apples.isEmpty() || eating) return;
        if (isUsingItem()) stopUsingItem();
        eating = true;
        applesBeforeEating = apples.getCount();
        setItemSlot(EquipmentSlot.MAINHAND, apples);
        startUsingItem(InteractionHand.MAIN_HAND);
    }
    private void finishEating() {
        eating = false;
        int consumed = applesBeforeEating - getApples().getCount();
        if (consumed > 0) heal(APPLE_HEAL * consumed);
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (inventory.getItem(i).isEmpty()) inventory.setItem(i, ItemStack.EMPTY);
        }
        eatCooldownEnd = tickCount + 20;
        syncHands();
    }
    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        for (ItemStack stack : inventory.removeAllItems()) {
            if (stack.isEmpty()) continue;
            if (stack.is(Items.CROSSBOW)) {
                CrossbowItem.setCharged(stack, false);
                if (stack.hasTag()) stack.getTag().remove("ChargedProjectiles");
            }
            if (stack.isDamageableItem()) {
                int max = stack.getMaxDamage();
                int remaining = Mth.nextInt(random, Math.max(1, max / 20), Math.max(2, max * 3 / 10));
                stack.setDamageValue(max - remaining);
            }
            spawnAtLocation(stack);
        }
        spawnAtLocation(new ItemStack(Items.EMERALD, 1));
    }
    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType type, @Nullable SpawnGroupData data, @Nullable CompoundTag tag) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, type, data, tag);
        giveStarterGear();
        syncHands();
        return result;
    }
    @Nullable
    public static <T extends FighterEntity> T convertFrom(ServerLevel level, Villager villager,
                                                          EntityType<T> type, ItemStack given) {
        T fighter = type.create(level);
        if (fighter == null) return null;
        fighter.copyPosition(villager);
        fighter.setYBodyRot(villager.yBodyRot);
        fighter.setYHeadRot(villager.getYHeadRot());
        if (villager.hasCustomName()) {
            fighter.setCustomName(villager.getCustomName());
            fighter.setCustomNameVisible(villager.isCustomNameVisible());
        }
        fighter.setPersistenceRequired();
        fighter.giveApples();
        fighter.acceptItem(given);
        level.addFreshEntity(fighter);
        villager.discard();
        return fighter;
    }
    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }
    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.put("FighterInventory", inventory.createTag());
        tag.putInt("ShieldCooldown", Math.max(0, shieldCooldownEnd - tickCount));
    }
    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        String key = tag.contains("FighterInventory") ? "FighterInventory" : "WarriorInventory";
        inventory.fromTag(tag.getList(key, Tag.TAG_COMPOUND));
        shieldCooldownEnd = tag.getInt("ShieldCooldown");
        syncHands();
    }
    @Override
    protected SoundEvent getAmbientSound() { return SoundEvents.VILLAGER_AMBIENT; }
    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.VILLAGER_HURT; }
    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.VILLAGER_DEATH; }
    private static class EatAppleGoal extends Goal {
        private final FighterEntity fighter;
        EatAppleGoal(FighterEntity fighter) {
            this.fighter = fighter;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }
        @Override public boolean canUse() { return fighter.wantsToEat(); }
        @Override public boolean canContinueToUse() { return fighter.isEating(); }
        @Override public void start() { fighter.startEating(); }
    }
    private static class RaiseShieldGoal extends Goal {
        private final FighterEntity fighter;
        RaiseShieldGoal(FighterEntity fighter) {
            this.fighter = fighter;
        }
        @Override public boolean canUse() { return fighter.shouldRaiseShield(); }
        @Override public boolean canContinueToUse() { return fighter.shouldRaiseShield(); }
        @Override public void start() { fighter.raiseShield(); }
        @Override public void stop() { fighter.lowerShield(); }
    }
}
