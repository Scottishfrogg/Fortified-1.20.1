package net.scottishfrogg.fortifiedmod.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraft.world.level.Level;

public abstract class FortifiedZombieEntity extends ZombieVillager {
    protected FortifiedZombieEntity(EntityType<? extends ZombieVillager> type, Level level) {
        super(type, level);
    }
    protected abstract EntityType<? extends Mob> curedType();
    public void cure(ServerLevel level) {
        Mob cured = curedType().create(level);
        if (cured == null) return;
        cured.copyPosition(this);
        cured.setYBodyRot(this.yBodyRot);
        cured.setYHeadRot(this.getYHeadRot());
        if (hasCustomName()) {
            cured.setCustomName(getCustomName());
            cured.setCustomNameVisible(isCustomNameVisible());
        }
        cured.finalizeSpawn(level, level.getCurrentDifficultyAt(blockPosition()), MobSpawnType.STRUCTURE, null, null);
        cured.setPersistenceRequired();
        cured.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200, 0));
        discard();
        level.addFreshEntity(cured);
        level.levelEvent(null, 1027, blockPosition(), 0);
    }
}
