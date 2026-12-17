package net.scottishfrogg.fortifiedmod.event;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.scottishfrogg.fortifiedmod.FortifiedMod;
import net.scottishfrogg.fortifiedmod.ModEntities;
import net.scottishfrogg.fortifiedmod.entity.ArcherEntity;
import net.scottishfrogg.fortifiedmod.entity.BruteEntity;
import net.scottishfrogg.fortifiedmod.entity.ConjurerEntity;
import net.scottishfrogg.fortifiedmod.entity.MudGolemEntity;
import net.scottishfrogg.fortifiedmod.entity.ConsolerEntity;
import net.scottishfrogg.fortifiedmod.entity.FighterEntity;
import net.scottishfrogg.fortifiedmod.entity.WarlockEntity;
import net.scottishfrogg.fortifiedmod.world.WarriorVillageSpawner;

@Mod.EventBusSubscriber(modid = FortifiedMod.MOD_ID)
public class WarriorEvents {
    private static final java.util.Set<Mob> HUNTERS = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());
    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        Player player = event.getEntity();
        ItemStack held = event.getItemStack();
        if (!player.isShiftKeyDown()) return;
        if (event.getTarget() instanceof ArcherEntity archer) {
            if (!held.is(Items.SHIELD) || !archer.getShield().isEmpty()) return;
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.sidedSuccess(player.level().isClientSide));
            if (player.level().isClientSide) return;
            ItemStack given = held.copy();
            given.setCount(1);
            if (archer.acceptItem(given)) {
                if (!player.getAbilities().instabuild) held.shrink(1);
                archer.playSound(SoundEvents.VILLAGER_YES, 1.0F, 1.0F);
            }
            return;
        }
        if (!(event.getTarget() instanceof Villager villager) || villager.isRemoved()) return;
        boolean archerItem = held.is(Items.BOW) || held.is(Items.CROSSBOW);
        boolean warriorItem = held.is(Items.IRON_SWORD) || held.is(Items.IRON_AXE) || held.is(Items.SHIELD);
        boolean warlockItem = held.is(Items.BLAZE_ROD);
        boolean conjurerItem = held.is(Items.TOTEM_OF_UNDYING);
        VillagerProfession profession = villager.getVillagerData().getProfession();
        boolean jobless = profession == VillagerProfession.NONE || profession == VillagerProfession.NITWIT;
        if (!(archerItem || warriorItem || warlockItem || conjurerItem) || villager.isBaby() || !jobless) {
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(player.level().isClientSide));
        if (!(player.level() instanceof ServerLevel level)) return;
        ItemStack given = held.copy();
        given.setCount(1);
        net.minecraft.world.entity.PathfinderMob converted;
        if (conjurerItem) {
            converted = ConjurerEntity.convertFrom(level, villager);
        } else if (warlockItem) {
            converted = WarlockEntity.convertFrom(level, villager);
        } else if (archerItem) {
            converted = FighterEntity.convertFrom(level, villager, ModEntities.ARCHER.get(), given);
        } else {
            converted = FighterEntity.convertFrom(level, villager, ModEntities.WARRIOR.get(), given);
        }
        if (converted == null) return;
        if (!player.getAbilities().instabuild) held.shrink(1);
        level.playSound(null, converted.blockPosition(), SoundEvents.VILLAGER_CELEBRATE, SoundSource.NEUTRAL, 1.0F, 1.0F);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, converted.getX(), converted.getY() + 1.0D, converted.getZ(),
                8, 0.4D, 0.5D, 0.4D, 0.0D);
    }
    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide || !(event.getEntity() instanceof Mob mob)) return;
        boolean hostile = mob instanceof Enemy && !(mob instanceof ZombifiedPiglin) && !(mob instanceof EnderMan);
        if (!hostile || !HUNTERS.add(mob)) return;
        mob.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(mob, FighterEntity.class, false));
        mob.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(mob, WarlockEntity.class, false));
        mob.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(mob, ConjurerEntity.class, false));
        mob.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(mob, MudGolemEntity.class, false));
        mob.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(mob, BruteEntity.class, 10, true, false,
                e -> !(e instanceof net.scottishfrogg.fortifiedmod.entity.IllagerBruteEntity)
                        && !(e instanceof net.scottishfrogg.fortifiedmod.entity.ZombieBruteEntity)));
        mob.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(mob, ConsolerEntity.class, false));
    }
    @SubscribeEvent
    public static void onArcherFriendlyFire(LivingAttackEvent event) {
        if (!(event.getSource().getEntity() instanceof ArcherEntity)) return;
        LivingEntity target = event.getEntity();
        if (target instanceof Enemy || target instanceof Player) return;
        if (target instanceof FighterEntity || target instanceof WarlockEntity || target instanceof ConjurerEntity
                || target instanceof ConsolerEntity || target instanceof IronGolem || target instanceof AbstractVillager) {
            event.setCanceled(true);
        }
    }
    @SubscribeEvent
    public static void onChangeTarget(LivingChangeTargetEvent event) {
        if (event.getEntity() instanceof Enemy && (event.getNewTarget() instanceof net.scottishfrogg.fortifiedmod.entity.IllagerBruteEntity
                || event.getNewTarget() instanceof net.scottishfrogg.fortifiedmod.entity.ZombieBruteEntity)) {
            event.setCanceled(true);
        }
    }
    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.level instanceof ServerLevel level
                && level.getGameTime() % 100L == 0L) {
            WarriorVillageSpawner.tick(level);
        }
    }
}
