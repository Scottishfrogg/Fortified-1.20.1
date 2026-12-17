package net.scottishfrogg.fortifiedmod.item;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import java.util.List;

public class FullDurationThrownPotion extends ThrownPotion {
    public FullDurationThrownPotion(Level level, LivingEntity thrower) {
        super(level, thrower);
    }
    @Override
    protected void onHit(HitResult result) {
        if (!level().isClientSide) {
            ItemStack stack = getItem();
            List<MobEffectInstance> effects = PotionUtils.getMobEffects(stack);
            AABB area = getBoundingBox().inflate(4.0D, 2.0D, 4.0D);
            for (LivingEntity target : level().getEntitiesOfClass(LivingEntity.class, area)) {
                if (!target.isAffectedByPotions() || distanceToSqr(target) >= 16.0D) continue;
                for (MobEffectInstance effect : effects) {
                    if (!effect.getEffect().isInstantenous()) {
                        target.addEffect(new MobEffectInstance(effect), getEffectSource());
                    }
                }
            }
        }
        super.onHit(result);
    }
}
