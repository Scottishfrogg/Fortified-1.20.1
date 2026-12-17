package net.scottishfrogg.fortifiedmod.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraft.world.level.Level;
import net.scottishfrogg.fortifiedmod.ModEntities;

public class ZombieWarlockEntity extends FortifiedZombieEntity {
    public ZombieWarlockEntity(EntityType<? extends ZombieVillager> type, Level level) {
        super(type, level);
    }
    @Override
    protected EntityType<? extends Mob> curedType() {
        return ModEntities.WARLOCK.get();
    }
}
