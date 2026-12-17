package net.scottishfrogg.fortifiedmod.event;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.village.ReputationEventType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.AbstractIllager;
import net.minecraft.world.entity.monster.Evoker;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootTableReference;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.event.village.VillagerTradesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.scottishfrogg.fortifiedmod.FortifiedMod;
import net.scottishfrogg.fortifiedmod.ModEntities;
import net.scottishfrogg.fortifiedmod.effect.ModEffects;
import net.scottishfrogg.fortifiedmod.entity.ArcherEntity;
import net.scottishfrogg.fortifiedmod.entity.BruteEntity;
import net.scottishfrogg.fortifiedmod.entity.ConjurerEntity;
import net.scottishfrogg.fortifiedmod.entity.IllagerBruteEntity;
import net.scottishfrogg.fortifiedmod.entity.VirologerEntity;
import net.scottishfrogg.fortifiedmod.entity.WarlockEntity;
import net.scottishfrogg.fortifiedmod.entity.WarriorEntity;
import net.scottishfrogg.fortifiedmod.item.ModItems;

@Mod.EventBusSubscriber(modid = FortifiedMod.MOD_ID)
public class ModEvents {
    private static final String PROSPERITY_GIVER = FortifiedMod.MOD_ID + "_prosperity_giver";
    private static final TagKey<Structure> PILLAGE_MAPS = TagKey.create(Registries.STRUCTURE,
            new ResourceLocation(FortifiedMod.MOD_ID, "on_pillage_explorer_maps"));
    private static final ResourceLocation PILLAGE_MAP_LOOT = new ResourceLocation(FortifiedMod.MOD_ID, "chests/pillage_map");
    private static final float OUTPOST_MAP_CHANCE = 0.3F;
    private static final float MANSION_MAP_CHANCE = 0.1F;
    private static final String CONVERT_AT = FortifiedMod.MOD_ID + "_convert_at";
    private static final int CONVERT_DELAY = 60;
    private static final String PULSE_START = FortifiedMod.MOD_ID + "_pulse_start";
    private static final int PULSE_INTERVAL = 20;
    private static final int PULSE_TOTAL = 100;
    private static final int PULSE_HARM_LEVEL = 0;
    private static final int PULSE_HEAL_LEVEL = 0;
    private static final float SPIRIT_BASE_CHANCE = 0.10F;
    private static final float SPIRIT_LOOTING_BONUS = 0.05F;
    @SubscribeEvent
    public static void onLootTableLoad(LootTableLoadEvent event) {
        ResourceLocation name = event.getName();
        float chance = name.equals(BuiltInLootTables.PILLAGER_OUTPOST) ? OUTPOST_MAP_CHANCE
                : name.equals(BuiltInLootTables.WOODLAND_MANSION) ? MANSION_MAP_CHANCE : 0.0F;
        if (chance > 0.0F) {
            event.getTable().addPool(LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1.0F))
                    .when(LootItemRandomChanceCondition.randomChance(chance))
                    .add(LootTableReference.lootTableReference(PILLAGE_MAP_LOOT))
                    .build());
        }
    }
    @SubscribeEvent
    public static void onVillagerTrades(VillagerTradesEvent event) {
        if (event.getType() == VillagerProfession.CARTOGRAPHER) {
            event.getTrades().get(3).add(new PillageMapTrade());
        }
    }
    private static MobEffect[] conversionEffects() {
        return new MobEffect[]{ModEffects.MALEVOLENCE.get(), ModEffects.PROSPERITY.get(), ModEffects.TAINT.get()};
    }
    private static class PillageMapTrade implements VillagerTrades.ItemListing {
        @Override
        public MerchantOffer getOffer(Entity trader, RandomSource random) {
            if (!(trader.level() instanceof ServerLevel level)) return null;
            BlockPos pos = level.findNearestMapStructure(PILLAGE_MAPS, trader.blockPosition(), 100, true);
            if (pos == null) return null;
            ItemStack map = MapItem.create(level, pos.getX(), pos.getZ(), (byte) 2, true, true);
            MapItem.renderBiomePreviewMap(level, map);
            MapItemSavedData.addTargetDecoration(map, pos, "+", MapDecoration.Type.RED_X);
            map.setHoverName(Component.translatable("filled_map.fortifiedmod_pillage"));
            return new MerchantOffer(new ItemStack(Items.EMERALD, 14), new ItemStack(Items.COMPASS), map, 12, 10, 0.2F);
        }
    }
    @SubscribeEvent
    public static void onEffectAdded(MobEffectEvent.Added event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide) {
            return;
        }
        MobEffect added = event.getEffectInstance().getEffect();
        if (target instanceof Player) {
            if ((added == ModEffects.MALEVOLENCE.get() || added == ModEffects.PROSPERITY.get())
                    && !target.getPersistentData().contains(PULSE_START)) {
                target.getPersistentData().putLong(PULSE_START, target.level().getGameTime());
            }
            return;
        }
        for (MobEffect effect : conversionEffects()) {
            if (effect == added && !target.getPersistentData().contains(CONVERT_AT)) {
                target.getPersistentData().putLong(CONVERT_AT, target.level().getGameTime() + CONVERT_DELAY);
            }
        }
        if (added != ModEffects.PROSPERITY.get() || !(target instanceof AbstractIllager illager)) {
            return;
        }
        Entity source = event.getEffectSource();
        if (source instanceof AreaEffectCloud cloud) source = cloud.getOwner();
        if (source instanceof Player player) {
            illager.getPersistentData().putUUID(PROSPERITY_GIVER, player.getUUID());
        }
    }
    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        if (!(entity.level() instanceof ServerLevel level)) {
            return;
        }
        if (entity instanceof Player player) {
            pulse(level, player);
            return;
        }
        if (!entity.getPersistentData().contains(CONVERT_AT)) {
            return;
        }
        MobEffect active = null;
        for (MobEffect effect : conversionEffects()) {
            if (active == null && entity.hasEffect(effect)) active = effect;
        }
        if (active == null) {
            entity.getPersistentData().remove(CONVERT_AT);
            return;
        }
        long left = entity.getPersistentData().getLong(CONVERT_AT) - level.getGameTime();
        if (left > 0) {
            if (left % 3 == 0) {
                int color = active.getColor();
                level.sendParticles(ParticleTypes.ENTITY_EFFECT,
                        entity.getX() + (entity.getRandom().nextDouble() - 0.5D) * 0.5D,
                        entity.getY() + entity.getBbHeight() + 0.3D + entity.getRandom().nextDouble() * 0.2D,
                        entity.getZ() + (entity.getRandom().nextDouble() - 0.5D) * 0.5D, 0,
                        (color >> 16 & 255) / 255.0D, (color >> 8 & 255) / 255.0D, (color & 255) / 255.0D, 1.0D);
            }
            return;
        }
        entity.getPersistentData().remove(CONVERT_AT);
        entity.removeEffect(active);
        convert(level, entity, active);
    }
    private static void pulse(ServerLevel level, Player player) {
        if (!player.getPersistentData().contains(PULSE_START)) {
            return;
        }
        long elapsed = level.getGameTime() - player.getPersistentData().getLong(PULSE_START);
        if (elapsed >= PULSE_TOTAL) {
            player.getPersistentData().remove(PULSE_START);
            return;
        }
        if (elapsed % PULSE_INTERVAL != 0) {
            return;
        }
        if (player.hasEffect(ModEffects.MALEVOLENCE.get())) {
            player.addEffect(new MobEffectInstance(MobEffects.HARM, 1, PULSE_HARM_LEVEL));
        }
        if (player.hasEffect(ModEffects.PROSPERITY.get())) {
            player.addEffect(new MobEffectInstance(MobEffects.HEAL, 1, PULSE_HEAL_LEVEL));
        }
    }
    @SubscribeEvent
    public static void onEffectExpired(MobEffectEvent.Expired event) {
        MobEffectInstance instance = event.getEffectInstance();
        LivingEntity entity = event.getEntity();
        if (instance == null || !(entity.level() instanceof ServerLevel level)) {
            return;
        }
        convert(level, entity, instance.getEffect());
    }
    private static void convert(ServerLevel level, LivingEntity entity, MobEffect effect) {
        if (effect == ModEffects.MALEVOLENCE.get()
                && (entity instanceof Villager || entity instanceof WarriorEntity
                || entity instanceof ArcherEntity || entity instanceof ConjurerEntity
                || entity instanceof WarlockEntity)) {
            malevolenceConvert(level, (Mob) entity);
        } else if (effect == ModEffects.MALEVOLENCE.get() && entity instanceof BruteEntity
                && !(entity instanceof IllagerBruteEntity)) {
            IllagerBruteEntity.convertFrom(level, (Mob) entity);
        } else if (effect == ModEffects.MALEVOLENCE.get() && entity instanceof AbstractIllager
                && !(entity instanceof VirologerEntity)) {
            IllagerBruteEntity.convertFrom(level, (Mob) entity);
        } else if (effect == ModEffects.PROSPERITY.get() && entity instanceof IllagerBruteEntity) {
            BruteEntity.convertFrom(level, (Mob) entity);
        } else if (effect == ModEffects.PROSPERITY.get() && entity instanceof AbstractIllager prosperousIllager) {
            prosperityConvert(level, prosperousIllager);
        } else if (effect == ModEffects.PROSPERITY.get()
                && (entity instanceof Villager || entity instanceof ArcherEntity || entity instanceof WarriorEntity
                || entity instanceof ConjurerEntity || entity instanceof WarlockEntity)) {
            BruteEntity.convertFrom(level, (net.minecraft.world.entity.Mob) entity);
        } else if (effect == ModEffects.TAINT.get() && entity instanceof Villager taintedVillager) {
            villagerToZombieVillager(level, taintedVillager);
        } else if (effect == ModEffects.TAINT.get() && entity instanceof Mob customVillager) {
            ZombieEvents.infect(level, customVillager);
        }
    }
    private static void malevolenceConvert(ServerLevel level, Mob old) {
        Mob converted;
        ItemStack keptWeapon = ItemStack.EMPTY;
        if (old instanceof Villager) {
            converted = old.convertTo(ModEntities.ILLAGER.get(), false);
        } else if (old instanceof WarriorEntity warrior) {
            keptWeapon = (warrior.getSword().isEmpty() ? warrior.getAxe() : warrior.getSword()).copy();
            converted = old.convertTo(EntityType.VINDICATOR, false);
        } else if (old instanceof ArcherEntity) {
            converted = old.convertTo(EntityType.PILLAGER, false);
        } else if (old instanceof ConjurerEntity) {
            converted = old.convertTo(EntityType.EVOKER, false);
        } else if (old instanceof WarlockEntity) {
            converted = old.convertTo(ModEntities.VIROLOGER.get(), false);
        } else {
            return;
        }
        if (converted == null) return;
        converted.finalizeSpawn(level, level.getCurrentDifficultyAt(converted.blockPosition()),
                MobSpawnType.STRUCTURE, null, null);
        if (!keptWeapon.isEmpty()) converted.setItemSlot(EquipmentSlot.MAINHAND, keptWeapon);
        converted.setPersistenceRequired();
        level.playSound(null, converted.blockPosition(), SoundEvents.EVOKER_PREPARE_ATTACK,
                SoundSource.HOSTILE, 1.0F, 1.0F);
    }
    private static void prosperityConvert(ServerLevel level, AbstractIllager illager) {
        Mob converted;
        if (illager instanceof Vindicator) {
            converted = illager.convertTo(ModEntities.WARRIOR.get(), false);
        } else if (illager instanceof Pillager) {
            converted = illager.convertTo(ModEntities.ARCHER.get(), false);
        } else if (illager instanceof Evoker) {
            converted = illager.convertTo(ModEntities.CONJURER.get(), false);
        } else if (illager instanceof VirologerEntity) {
            converted = illager.convertTo(ModEntities.WARLOCK.get(), false);
        } else {
            illagerToVillager(level, illager);
            return;
        }
        if (converted == null) return;
        converted.finalizeSpawn(level, level.getCurrentDifficultyAt(converted.blockPosition()),
                MobSpawnType.STRUCTURE, null, null);
        converted.setPersistenceRequired();
        level.playSound(null, converted.blockPosition(), SoundEvents.ZOMBIE_VILLAGER_CONVERTED, SoundSource.NEUTRAL, 1.0F, 1.0F);
    }
    private static void illagerToVillager(ServerLevel level, AbstractIllager illager) {
        java.util.UUID giver = illager.getPersistentData().hasUUID(PROSPERITY_GIVER)
                ? illager.getPersistentData().getUUID(PROSPERITY_GIVER) : null;
        Villager villager = illager.convertTo(EntityType.VILLAGER, false);
        if (villager == null) return;
        BlockPos pos = villager.blockPosition();
        villager.setVillagerData(villager.getVillagerData()
                .setType(VillagerType.byBiome(level.getBiome(pos)))
                .setProfession(VillagerProfession.NONE));
        villager.refreshBrain(level);
        Player player = giver == null ? null : level.getPlayerByUUID(giver);
        if (player != null) {
            level.onReputationEvent(ReputationEventType.ZOMBIE_VILLAGER_CURED, player, villager);
        }
        level.playSound(null, pos, SoundEvents.ZOMBIE_VILLAGER_CONVERTED, SoundSource.NEUTRAL, 1.0F, 1.0F);
    }
    private static void villagerToZombieVillager(ServerLevel level, Villager villager) {
        ZombieVillager zombie = villager.convertTo(EntityType.ZOMBIE_VILLAGER, false);
        if (zombie == null) return;
        zombie.finalizeSpawn(level, level.getCurrentDifficultyAt(zombie.blockPosition()),
                MobSpawnType.CONVERSION, new Zombie.ZombieGroupData(villager.isBaby(), false), null);
        zombie.setVillagerData(villager.getVillagerData());
        zombie.setGossips(villager.getGossips().store(NbtOps.INSTANCE));
        zombie.setTradeOffers(villager.getOffers().createTag());
        zombie.setVillagerXp(villager.getVillagerXp());
        level.levelEvent(null, 1026, zombie.blockPosition(), 0);
    }
    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide || !(event.getSource().getEntity() instanceof Player)) {
            return;
        }
        if (entity instanceof AbstractIllager) {
            float chance = SPIRIT_BASE_CHANCE + SPIRIT_LOOTING_BONUS * event.getLootingLevel();
            if (entity.getRandom().nextFloat() < chance) {
                addDrop(event, entity, new ItemStack(ModItems.MALEVOLENT_SPIRIT.get()));
            }
        }
        if (entity instanceof Raider raider && raider.isPatrolLeader()) {
            addDrop(event, entity, ModItems.BOTTLE_OF_MALEVOLENCE.get().getDefaultInstance());
        }
    }
    private static void addDrop(LivingDropsEvent event, LivingEntity entity, ItemStack stack) {
        event.getDrops().add(new ItemEntity(entity.level(), entity.getX(), entity.getY(), entity.getZ(), stack));
    }
}
