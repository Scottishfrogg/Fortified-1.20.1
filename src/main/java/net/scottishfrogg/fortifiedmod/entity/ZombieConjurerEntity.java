package net.scottishfrogg.fortifiedmod.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraft.world.level.Level;
import net.scottishfrogg.fortifiedmod.ModEntities;

public class ZombieConjurerEntity extends FortifiedZombieEntity {
    public ZombieConjurerEntity(EntityType<? extends ZombieVillager> type, Level level) {
        super(type, level);
    }
    @Override
    protected EntityType<? extends Mob> curedType() {
        return ModEntities.CONJURER.get();
    }
}
