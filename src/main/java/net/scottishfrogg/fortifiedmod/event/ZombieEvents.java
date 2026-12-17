package net.scottishfrogg.fortifiedmod.event;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraftforge.event.entity.living.LivingConversionEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.scottishfrogg.fortifiedmod.FortifiedMod;
import net.scottishfrogg.fortifiedmod.ModEntities;
import net.scottishfrogg.fortifiedmod.entity.ArcherEntity;
import net.scottishfrogg.fortifiedmod.entity.BruteEntity;
import net.scottishfrogg.fortifiedmod.entity.ConjurerEntity;
import net.scottishfrogg.fortifiedmod.entity.FortifiedZombieEntity;
import net.scottishfrogg.fortifiedmod.entity.IllagerBruteEntity;
import net.scottishfrogg.fortifiedmod.entity.WarlockEntity;
import net.scottishfrogg.fortifiedmod.entity.WarriorEntity;
import net.scottishfrogg.fortifiedmod.entity.ZombieBruteEntity;
import javax.annotation.Nullable;

@Mod.EventBusSubscriber(modid = FortifiedMod.MOD_ID)
public class ZombieEvents {
    @Nullable
    public static EntityType<? extends Mob> zombieTypeFor(Mob victim) {
        if (victim instanceof WarriorEntity) return ModEntities.ZOMBIE_WARRIOR.get();
        if (victim instanceof ArcherEntity) return ModEntities.ZOMBIE_ARCHER.get();
        if (victim instanceof WarlockEntity) return ModEntities.ZOMBIE_WARLOCK.get();
        if (victim instanceof ConjurerEntity) return ModEntities.ZOMBIE_CONJURER.get();
        if (victim instanceof BruteEntity && !(victim instanceof IllagerBruteEntity) && !(victim instanceof ZombieBruteEntity)) {
            return ModEntities.ZOMBIE_BRUTE.get();
        }
        return null;
    }
    public static boolean infect(ServerLevel level, Mob victim) {
        EntityType<? extends Mob> type = zombieTypeFor(victim);
        if (type == null) return false;
        Mob zombie = type.create(level);
        if (zombie == null) return false;
        zombie.copyPosition(victim);
        zombie.setYBodyRot(victim.yBodyRot);
        zombie.setYHeadRot(victim.getYHeadRot());
        if (victim.hasCustomName()) {
            zombie.setCustomName(victim.getCustomName());
            zombie.setCustomNameVisible(victim.isCustomNameVisible());
        }
        zombie.finalizeSpawn(level, level.getCurrentDifficultyAt(zombie.blockPosition()), MobSpawnType.CONVERSION,
                zombie instanceof ZombieVillager ? new Zombie.ZombieGroupData(false, false) : null, null);
        zombie.setPersistenceRequired();
        victim.discard();
        level.addFreshEntity(zombie);
        level.levelEvent(null, 1026, zombie.blockPosition(), 0);
        return true;
    }
    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel level) || !(event.getEntity() instanceof Mob victim)
                || !(event.getSource().getEntity() instanceof Zombie) || zombieTypeFor(victim) == null) {
            return;
        }
        Difficulty difficulty = level.getDifficulty();
        if (difficulty == Difficulty.PEACEFUL || difficulty == Difficulty.EASY
                || (difficulty == Difficulty.NORMAL && level.random.nextBoolean())) {
            return;
        }
        if (infect(level, victim)) {
            event.setCanceled(true);
        }
    }
    @SubscribeEvent
    public static void onCure(LivingConversionEvent.Pre event) {
        if (event.getEntity() instanceof FortifiedZombieEntity zombie && zombie.level() instanceof ServerLevel level) {
            event.setCanceled(true);
            zombie.cure(level);
        }
    }
}
