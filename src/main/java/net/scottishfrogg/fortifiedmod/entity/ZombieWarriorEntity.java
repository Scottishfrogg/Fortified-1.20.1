package net.scottishfrogg.fortifiedmod.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraft.world.level.Level;
import net.scottishfrogg.fortifiedmod.ModEntities;

public class ZombieWarriorEntity extends FortifiedZombieEntity {
    public ZombieWarriorEntity(EntityType<? extends ZombieVillager> type, Level level) {
        super(type, level);
    }
    @Override
    protected EntityType<? extends Mob> curedType() {
        return ModEntities.WARRIOR.get();
    }
}
