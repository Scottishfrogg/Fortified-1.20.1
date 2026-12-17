package net.scottishfrogg.fortifiedmod.world;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.StructureTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.scottishfrogg.fortifiedmod.ModEntities;
import net.scottishfrogg.fortifiedmod.entity.ArcherEntity;
import net.scottishfrogg.fortifiedmod.entity.BruteEntity;
import net.scottishfrogg.fortifiedmod.entity.ConjurerEntity;
import net.scottishfrogg.fortifiedmod.entity.WarlockEntity;
import net.scottishfrogg.fortifiedmod.entity.WarriorEntity;
import java.util.List;

public class WarriorVillageSpawner {
    private static final int WARRIORS_PER_VILLAGE = 2;
    private static final int ARCHERS_PER_VILLAGE = 2;
    private static final int WARLOCKS_PER_VILLAGE = 1;
    private static final int CONJURERS_PER_VILLAGE = 1;
    private static final int BRUTES_PER_VILLAGE = 1;
    public static void tick(ServerLevel level) {
        WarriorVillageData data = null;
        for (ServerPlayer player : level.players()) {
            List<BlockPos> bells = level.getPoiManager()
                    .getInRange(holder -> holder.is(PoiTypes.MEETING), player.blockPosition(), 48, PoiManager.Occupancy.ANY)
                    .map(PoiRecord::getPos)
                    .toList();
            for (BlockPos bell : bells) {
                if (data == null) data = WarriorVillageData.get(level);
                if (!level.isLoaded(bell) || !level.structureManager().getStructureWithPieceAt(bell, StructureTags.VILLAGE).isValid()) continue;
                if (!data.hasWarriors(bell) && topUp(level, bell, ModEntities.WARRIOR.get(), WarriorEntity.class, WARRIORS_PER_VILLAGE)) {
                    data.addWarriors(bell);
                }
                if (!data.hasArchers(bell) && topUp(level, bell, ModEntities.ARCHER.get(), ArcherEntity.class, ARCHERS_PER_VILLAGE)) {
                    data.addArchers(bell);
                }
                if (!data.hasConjurers(bell) && topUp(level, bell, ModEntities.CONJURER.get(), ConjurerEntity.class, CONJURERS_PER_VILLAGE)) {
                    data.addConjurers(bell);
                }
                if (!data.hasBrutes(bell) && topUp(level, bell, ModEntities.VILLAGER_BRUTE.get(), BruteEntity.class, BRUTES_PER_VILLAGE, 8, 24, true)) {
                    data.addBrutes(bell);
                }
                if (!data.hasWarlocks(bell) && topUp(level, bell, ModEntities.WARLOCK.get(), WarlockEntity.class, WARLOCKS_PER_VILLAGE)) {
                    data.addWarlocks(bell);
                }
            }
        }
    }
    private static <T extends PathfinderMob> boolean topUp(ServerLevel level, BlockPos bell, EntityType<T> type, Class<T> kind, int wanted) {
        return topUp(level, bell, type, kind, wanted, 8, 24, false);
    }
    public static <T extends PathfinderMob> boolean topUp(ServerLevel level, BlockPos centre, EntityType<T> type, Class<T> kind,
                                                           int wanted, int radius, int restrict, boolean persistent) {
        int existing = level.getEntitiesOfClass(kind, new AABB(centre).inflate(48.0D), e -> e.getType() == type).size();
        int needed = wanted - existing;
        for (int attempt = 0; attempt < 60 && needed > 0; attempt++) {
            int x = centre.getX() + level.random.nextInt(radius * 2 + 1) - radius;
            int z = centre.getZ() + level.random.nextInt(radius * 2 + 1) - radius;
            BlockPos pos = findGround(level, centre, x, z);
            if (pos == null) continue;
            T fighter = type.create(level);
            if (fighter == null) return false;
            fighter.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, level.random.nextFloat() * 360.0F, 0.0F);
            if (!level.noCollision(fighter) || !level.getEntities(fighter, fighter.getBoundingBox()).isEmpty()) continue;
            fighter.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.STRUCTURE, null, null);
            fighter.restrictTo(centre, restrict);
            if (persistent) fighter.setPersistenceRequired();
            level.addFreshEntityWithPassengers(fighter);
            needed--;
        }
        return needed <= 0;
    }
    private static BlockPos findGround(ServerLevel level, BlockPos bell, int x, int z) {
        int surface = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        for (int y = bell.getY() + 6; y >= bell.getY() - 6; y--) {
            if (y < surface) continue;
            BlockPos feet = new BlockPos(x, y, z);
            if (!isNaturalGround(level.getBlockState(feet.below()))) continue;
            if (!level.getBlockState(feet).getCollisionShape(level, feet).isEmpty()
                    || !level.getBlockState(feet.above()).getCollisionShape(level, feet.above()).isEmpty()
                    || !level.getFluidState(feet).isEmpty()) {
                continue;
            }
            return feet;
        }
        return null;
    }
    private static boolean isNaturalGround(BlockState state) {
        return state.is(BlockTags.DIRT) || state.is(BlockTags.SAND) || state.is(BlockTags.BASE_STONE_OVERWORLD)
                || state.is(Blocks.DIRT_PATH) || state.is(Blocks.GRAVEL) || state.is(Blocks.SNOW_BLOCK);
    }
}
