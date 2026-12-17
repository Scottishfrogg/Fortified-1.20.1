package net.scottishfrogg.fortifiedmod;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.scottishfrogg.fortifiedmod.entity.ArcherEntity;
import net.scottishfrogg.fortifiedmod.entity.BruteEntity;
import net.scottishfrogg.fortifiedmod.entity.ConjurerEntity;
import net.scottishfrogg.fortifiedmod.entity.ZombieWarriorEntity;
import net.scottishfrogg.fortifiedmod.entity.ZombieArcherEntity;
import net.scottishfrogg.fortifiedmod.entity.ZombieBruteEntity;
import net.scottishfrogg.fortifiedmod.entity.ZombieWarlockEntity;
import net.scottishfrogg.fortifiedmod.entity.ZombieConjurerEntity;
import net.scottishfrogg.fortifiedmod.entity.IllagerBruteEntity;
import net.scottishfrogg.fortifiedmod.entity.IllagerEntity;
import net.scottishfrogg.fortifiedmod.entity.ConsolerEntity;
import net.scottishfrogg.fortifiedmod.entity.MudGolemEntity;
import net.scottishfrogg.fortifiedmod.entity.VirologerEntity;
import net.scottishfrogg.fortifiedmod.entity.WarlockEntity;
import net.scottishfrogg.fortifiedmod.entity.WarriorEntity;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, FortifiedMod.MOD_ID);
    public static final RegistryObject<EntityType<WarriorEntity>> WARRIOR = ENTITY_TYPES.register("warrior",
            () -> EntityType.Builder.of(WarriorEntity::new, MobCategory.MISC)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(10)
                    .build(FortifiedMod.MOD_ID + ":warrior"));
    public static final RegistryObject<EntityType<ArcherEntity>> ARCHER = ENTITY_TYPES.register("archer",
            () -> EntityType.Builder.of(ArcherEntity::new, MobCategory.MISC)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(10)
                    .build(FortifiedMod.MOD_ID + ":archer"));
    public static final RegistryObject<EntityType<WarlockEntity>> WARLOCK = ENTITY_TYPES.register("warlock",
            () -> EntityType.Builder.of(WarlockEntity::new, MobCategory.MISC)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(10)
                    .build(FortifiedMod.MOD_ID + ":warlock"));
    public static final RegistryObject<EntityType<MudGolemEntity>> MUD_GOLEM = ENTITY_TYPES.register("mud_golem",
            () -> EntityType.Builder.of(MudGolemEntity::new, MobCategory.MISC)
                    .sized(0.7F, 1.05F)
                    .clientTrackingRange(10)
                    .build(FortifiedMod.MOD_ID + ":mud_golem"));
    public static final RegistryObject<EntityType<ConsolerEntity>> CONSOLER = ENTITY_TYPES.register("consoler",
            () -> EntityType.Builder.of(ConsolerEntity::new, MobCategory.MISC)
                    .sized(0.35F, 0.6F)
                    .clientTrackingRange(8)
                    .build(FortifiedMod.MOD_ID + ":consoler"));
    public static final RegistryObject<EntityType<ConjurerEntity>> CONJURER = ENTITY_TYPES.register("conjurer",
            () -> EntityType.Builder.of(ConjurerEntity::new, MobCategory.MISC)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(10)
                    .build(FortifiedMod.MOD_ID + ":conjurer"));
    public static final RegistryObject<EntityType<BruteEntity>> VILLAGER_BRUTE = ENTITY_TYPES.register("villager_brute",
            () -> EntityType.Builder.of(BruteEntity::new, MobCategory.MISC)
                    .sized(1.8F, 3.4F)
                    .clientTrackingRange(10)
                    .build(FortifiedMod.MOD_ID + ":villager_brute"));
    public static final RegistryObject<EntityType<ZombieBruteEntity>> ZOMBIE_BRUTE = ENTITY_TYPES.register("zombie_brute",
            () -> EntityType.Builder.of(ZombieBruteEntity::new, MobCategory.MISC)
                    .sized(1.8F, 3.4F)
                    .clientTrackingRange(10)
                    .build(FortifiedMod.MOD_ID + ":zombie_brute"));
    public static final RegistryObject<EntityType<IllagerBruteEntity>> ILLAGER_BRUTE = ENTITY_TYPES.register("illager_brute",
            () -> EntityType.Builder.of(IllagerBruteEntity::new, MobCategory.MISC)
                    .sized(1.8F, 3.4F)
                    .clientTrackingRange(10)
                    .build(FortifiedMod.MOD_ID + ":illager_brute"));
    public static final RegistryObject<EntityType<IllagerEntity>> ILLAGER = ENTITY_TYPES.register("illager",
            () -> EntityType.Builder.of(IllagerEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(8)
                    .build(FortifiedMod.MOD_ID + ":illager"));
    public static final RegistryObject<EntityType<VirologerEntity>> VIROLOGER = ENTITY_TYPES.register("virologer",
            () -> EntityType.Builder.of(VirologerEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(8)
                    .build(FortifiedMod.MOD_ID + ":virologer"));
    public static final RegistryObject<EntityType<ZombieWarriorEntity>> ZOMBIE_WARRIOR = ENTITY_TYPES.register("zombie_warrior",
            () -> EntityType.Builder.of(ZombieWarriorEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(8)
                    .build(FortifiedMod.MOD_ID + ":zombie_warrior"));
    public static final RegistryObject<EntityType<ZombieArcherEntity>> ZOMBIE_ARCHER = ENTITY_TYPES.register("zombie_archer",
            () -> EntityType.Builder.of(ZombieArcherEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(8)
                    .build(FortifiedMod.MOD_ID + ":zombie_archer"));
    public static final RegistryObject<EntityType<ZombieWarlockEntity>> ZOMBIE_WARLOCK = ENTITY_TYPES.register("zombie_warlock",
            () -> EntityType.Builder.of(ZombieWarlockEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(8)
                    .build(FortifiedMod.MOD_ID + ":zombie_warlock"));
    public static final RegistryObject<EntityType<ZombieConjurerEntity>> ZOMBIE_CONJURER = ENTITY_TYPES.register("zombie_conjurer",
            () -> EntityType.Builder.of(ZombieConjurerEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(8)
                    .build(FortifiedMod.MOD_ID + ":zombie_conjurer"));
    @Mod.EventBusSubscriber(modid = FortifiedMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class Events {
        @SubscribeEvent
        public static void onAttributes(EntityAttributeCreationEvent event) {
            event.put(WARRIOR.get(), WarriorEntity.createAttributes().build());
            event.put(ARCHER.get(), ArcherEntity.createAttributes().build());
            event.put(WARLOCK.get(), WarlockEntity.createAttributes().build());
            event.put(MUD_GOLEM.get(), MudGolemEntity.createAttributes().build());
            event.put(CONSOLER.get(), ConsolerEntity.createAttributes().build());
            event.put(CONJURER.get(), ConjurerEntity.createAttributes().build());
            event.put(VILLAGER_BRUTE.get(), BruteEntity.createAttributes().build());
            event.put(ZOMBIE_WARRIOR.get(), net.minecraft.world.entity.monster.Zombie.createAttributes().build());
            event.put(ZOMBIE_ARCHER.get(), net.minecraft.world.entity.monster.Zombie.createAttributes().build());
            event.put(ZOMBIE_WARLOCK.get(), net.minecraft.world.entity.monster.Zombie.createAttributes().build());
            event.put(ZOMBIE_CONJURER.get(), net.minecraft.world.entity.monster.Zombie.createAttributes().build());
            event.put(ZOMBIE_BRUTE.get(), BruteEntity.createAttributes().build());
            event.put(ILLAGER_BRUTE.get(), BruteEntity.createAttributes().build());
            event.put(ILLAGER.get(), IllagerEntity.createAttributes().build());
            event.put(VIROLOGER.get(), VirologerEntity.createAttributes().build());
        }
    }
}
