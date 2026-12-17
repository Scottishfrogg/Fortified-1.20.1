package net.scottishfrogg.fortifiedmod.event;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Evoker;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.scottishfrogg.fortifiedmod.FortifiedMod;
import net.scottishfrogg.fortifiedmod.ModEntities;
import net.scottishfrogg.fortifiedmod.entity.VirologerEntity;
import net.scottishfrogg.fortifiedmod.world.WarriorVillageData;
import java.util.HashMap;
import java.util.Map;

@Mod.EventBusSubscriber(modid = FortifiedMod.MOD_ID)
public class VirologerEvents {
    private static final int[] PER_WAVE = {0, 0, 1, 1, 1, 2, 2};
    private static final int MANSION_ILLAGERS = 4;
    private static final int MANSION_BRUTES = 2;
    private static final Map<Integer, Integer> HANDLED_WAVES = new HashMap<>();
    @SubscribeEvent
    public static void onLevelUnload(LevelEvent.Unload event) {
        if (!event.getLevel().isClientSide()) HANDLED_WAVES.clear();
    }
    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)
                || level.getGameTime() % 20L != 0L) {
            return;
        }
        for (ServerPlayer player : level.players()) {
            Raid raid = level.getRaidAt(player.blockPosition());
            if (raid != null) handleRaid(level, raid);
            if (level.getGameTime() % 100L == 0L) seedMansion(level, player);
        }
    }
    private static void handleRaid(ServerLevel level, Raid raid) {
        int id = raid.getId();
        if (raid.isStopped() || raid.isOver()) {
            HANDLED_WAVES.remove(id);
            return;
        }
        int waves = raid.getGroupsSpawned();
        Integer seen = HANDLED_WAVES.putIfAbsent(id, waves > 0 ? waves - 1 : 0);
        if (seen == null) seen = HANDLED_WAVES.get(id);
        if (waves <= seen) return;
        HANDLED_WAVES.put(id, waves);
        int count = PER_WAVE[Math.min(waves, PER_WAVE.length) - 1];
        if (count <= 0) return;
        BlockPos center = raid.getCenter();
        Raider base = null;
        for (Raider raider : level.getEntitiesOfClass(Raider.class, new AABB(center).inflate(96.0D))) {
            if (raider.getCurrentRaid() == raid && !(raider instanceof VirologerEntity) && raider.isAlive()) {
                base = raider;
                break;
            }
        }
        if (base == null) return;
        for (int i = 0; i < count; i++) {
            VirologerEntity virologer = ModEntities.VIROLOGER.get().create(level);
            if (virologer == null) return;
            int x = base.getBlockX() + level.random.nextInt(7) - 3;
            int z = base.getBlockZ() + level.random.nextInt(7) - 3;
            BlockPos pos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z));
            raid.joinRaid(waves, virologer, pos, false);
        }
    }
    private static void seedMansion(ServerLevel level, ServerPlayer player) {
        StructureStart start = level.structureManager()
                .getStructureWithPieceAt(player.blockPosition(), BuiltinStructures.WOODLAND_MANSION);
        if (!start.isValid()) return;
        WarriorVillageData data = WarriorVillageData.get(level);
        long key = start.getChunkPos().toLong();
        if (data.hasMansion(key)) return;
        BoundingBox box = start.getBoundingBox();
        int evokers = level.getEntitiesOfClass(Evoker.class, AABB.of(box)).size();
        int spawned = spawnInMansion(level, start, ModEntities.VIROLOGER.get(), evokers)
                + spawnInMansion(level, start, ModEntities.ILLAGER.get(), MANSION_ILLAGERS)
                + spawnInMansion(level, start, ModEntities.ILLAGER_BRUTE.get(), MANSION_BRUTES);
        if (spawned > 0) data.addMansion(key);
    }
    private static boolean insidePiece(StructureStart start, BlockPos pos) {
        for (var piece : start.getPieces()) {
            if (piece.getBoundingBox().isInside(pos)) return true;
        }
        return false;
    }
    private static int spawnInMansion(ServerLevel level, StructureStart start, EntityType<? extends Mob> type, int wanted) {
        BoundingBox box = start.getBoundingBox();
        int spawned = 0;
        for (int attempt = 0; attempt < 400 && spawned < wanted; attempt++) {
            BlockPos pos = new BlockPos(
                    box.minX() + level.random.nextInt(box.getXSpan()),
                    box.minY() + level.random.nextInt(box.getYSpan()),
                    box.minZ() + level.random.nextInt(box.getZSpan()));
            if (!level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)) continue;
            if (level.canSeeSky(pos) || !insidePiece(start, pos)) continue;
            Mob mob = type.create(level);
            if (mob == null) return spawned;
            mob.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, level.random.nextFloat() * 360.0F, 0.0F);
            if (!level.noCollision(mob)) continue;
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.STRUCTURE, null, null);
            mob.setPersistenceRequired();
            level.addFreshEntityWithPassengers(mob);
            spawned++;
        }
        return spawned;
    }
}
