package net.scottishfrogg.fortifiedmod.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class WarriorEntity extends FighterEntity {
    private static final int SWORD_REGRANT_TICKS = 5 * 60 * 20;
    private static final float SHIELD_CHANCE_ON_SPAWN = 0.75F;
    private int noWeaponTicks;
    public WarriorEntity(EntityType<? extends WarriorEntity> type, Level level) {
        super(type, level);
    }
    public static AttributeSupplier.Builder createAttributes() {
        return net.minecraft.world.entity.PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.35D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }
    @Override
    protected void registerAttackGoals() {
        this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.1D, true));
    }
    public ItemStack getSword() { return find(Items.IRON_SWORD); }
    public ItemStack getAxe() { return find(Items.IRON_AXE); }
    @Override
    protected boolean isAllowedItem(ItemStack stack) {
        return stack.is(Items.IRON_SWORD) || stack.is(Items.IRON_AXE) || stack.is(Items.SHIELD);
    }
    @Override
    protected void giveStarterGear() {
        giveApples();
        inventory.addItem(new ItemStack(random.nextBoolean() ? Items.IRON_SWORD : Items.IRON_AXE));
        if (random.nextFloat() < SHIELD_CHANCE_ON_SPAWN) {
            inventory.addItem(new ItemStack(Items.SHIELD));
        }
    }
    @Override
    protected ItemStack chooseMainHand() {
        ItemStack sword = getSword();
        ItemStack axe = getAxe();
        LivingEntity target = getTarget();
        if (!axe.isEmpty() && (sword.isEmpty() || (target != null && target.isBlocking()))) return axe;
        return sword;
    }
    @Override
    protected void fighterTick() {
        if (getSword().isEmpty() && getAxe().isEmpty()) {
            if (++noWeaponTicks >= SWORD_REGRANT_TICKS) {
                inventory.addItem(new ItemStack(Items.IRON_SWORD));
                noWeaponTicks = 0;
            }
        } else {
            noWeaponTicks = 0;
        }
    }
    @Override
    public boolean doHurtTarget(Entity target) {
        if (isUsingItem() && getUsedItemHand() == InteractionHand.OFF_HAND) {
            stopUsingItem();
            delayShield(12);
        }
        return super.doHurtTarget(target);
    }
    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("NoWeaponTicks", noWeaponTicks);
    }
    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        noWeaponTicks = tag.getInt("NoWeaponTicks");
    }
}
