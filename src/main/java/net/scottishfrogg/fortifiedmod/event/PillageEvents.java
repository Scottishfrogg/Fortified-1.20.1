package net.scottishfrogg.fortifiedmod.event;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.AbstractIllager;
import net.minecraft.world.entity.monster.Evoker;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.scottishfrogg.fortifiedmod.FortifiedMod;
import net.scottishfrogg.fortifiedmod.ModEntities;
import net.scottishfrogg.fortifiedmod.entity.IllagerBruteEntity;
import net.scottishfrogg.fortifiedmod.entity.IllagerEntity;
import net.scottishfrogg.fortifiedmod.entity.IllagerSleepGoal;
import net.scottishfrogg.fortifiedmod.entity.VirologerEntity;
import net.scottishfrogg.fortifiedmod.world.WarriorVillageData;
import net.scottishfrogg.fortifiedmod.world.WarriorVillageSpawner;
import net.scottishfrogg.fortifiedmod.world.pillage.PillageParts;
import net.scottishfrogg.fortifiedmod.world.pillage.PillagePiece;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

@Mod.EventBusSubscriber(modid = FortifiedMod.MOD_ID)
public class PillageEvents {
    private static final int VINDICATORS = 2;
    private static final int PILLAGERS = 2;
    private static final int EVOKERS = 1;
    private static final int CAPTAINS = 1;
    private static final double SECOND_CAPTAIN_CHANCE = 0.4D;
    private static final int VIROLOGERS = 1;
    private static final int RAVAGERS = 1;
    private static final int ILLAGER_BRUTES = 2;
    private static final int OUTDOOR_WORKERS = 1;
    private static final int SCAN_CHUNKS = 6;
    private static final int MAX_POPULATE_TRIES = 6;
    private static final ResourceLocation PILLAGE = new ResourceLocation(FortifiedMod.MOD_ID, "pillage");
    private static final Set<AbstractIllager> SLEEPERS = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Map<Long, Integer> POPULATE_TRIES = new HashMap<>();
    @SubscribeEvent
    public static void onLevelUnload(LevelEvent.Unload event) {
        if (!event.getLevel().isClientSide()) POPULATE_TRIES.clear();
    }
    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide || !(event.getEntity() instanceof AbstractIllager illager)) return;
        if (SLEEPERS.add(illager)) {
            illager.goalSelector.addGoal(0, new IllagerSleepGoal(illager));
        }
    }
    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)
                || level.getGameTime() % 100L != 37L || level.getDifficulty() == Difficulty.PEACEFUL) {
            return;
        }
        Structure pillage = level.registryAccess().registryOrThrow(Registries.STRUCTURE).get(PILLAGE);
        if (pillage == null) return;
        WarriorVillageData data = null;
        for (ServerPlayer player : level.players()) {
            ChunkPos at = player.chunkPosition();
            for (int dx = -SCAN_CHUNKS; dx <= SCAN_CHUNKS; dx++) {
                for (int dz = -SCAN_CHUNKS; dz <= SCAN_CHUNKS; dz++) {
                    ChunkAccess chunk = level.getChunkSource().getChunkNow(at.x + dx, at.z + dz);
                    if (chunk == null) continue;
                    StructureStart start = chunk.getStartForStructure(pillage);
                    if (start == null || !start.isValid()) continue;
                    if (data == null) data = WarriorVillageData.get(level);
                    long key = start.getChunkPos().toLong();
                    BoundingBox box = start.getBoundingBox();
                    if (data.hasPillage(key) || !level.hasChunksAt(box.minX(), box.minZ(), box.maxX(), box.maxZ())) continue;
                    int tries = POPULATE_TRIES.getOrDefault(key, 0);
                    boolean complete = populate(level, start, tries == 0);
                    if (complete || tries + 1 >= MAX_POPULATE_TRIES) {
                        POPULATE_TRIES.remove(key);
                        data.addPillage(key);
                    } else {
                        POPULATE_TRIES.put(key, tries + 1);
                    }
                }
            }
        }
    }
    private static boolean populate(ServerLevel level, StructureStart start, boolean first) {
        List<PillagePiece> pieces = new ArrayList<>();
        for (StructurePiece piece : start.getPieces()) {
            if (piece instanceof PillagePiece p) pieces.add(p);
        }
        if (pieces.isEmpty()) return true;
        BoundingBox middle = pieces.get(0).getBoundingBox();
        BlockPos centre = new BlockPos((middle.minX() + middle.maxX()) / 2, middle.minY() + 1, (middle.minZ() + middle.maxZ()) / 2);
        boolean complete = true;
        if (first) {
            for (PillagePiece piece : pieces) {
                if (PillageParts.HOUSES.contains(piece.templateId())) spawnWorkerByBed(level, piece.getBoundingBox());
            }
            complete = WarriorVillageSpawner.topUp(level, centre, ModEntities.ILLAGER.get(), IllagerEntity.class,
                    countNear(level, centre, IllagerEntity.class) + OUTDOOR_WORKERS, 26, 40, true);
            for (IllagerEntity worker : level.getEntitiesOfClass(IllagerEntity.class, new net.minecraft.world.phys.AABB(centre).inflate(60.0D))) {
                worker.setPillageBorn(true);
            }
        }
        complete &= WarriorVillageSpawner.topUp(level, centre, EntityType.VINDICATOR, Vindicator.class, VINDICATORS, 26, 40, true);
        complete &= WarriorVillageSpawner.topUp(level, centre, EntityType.PILLAGER, Pillager.class, PILLAGERS, 26, 40, true);
        complete &= WarriorVillageSpawner.topUp(level, centre, EntityType.EVOKER, Evoker.class, EVOKERS, 26, 40, true);
        complete &= WarriorVillageSpawner.topUp(level, centre, ModEntities.VIROLOGER.get(), VirologerEntity.class, VIROLOGERS, 26, 40, true);
        complete &= WarriorVillageSpawner.topUp(level, centre, EntityType.RAVAGER, Ravager.class, RAVAGERS, 26, 40, true);
        complete &= WarriorVillageSpawner.topUp(level, centre, ModEntities.ILLAGER_BRUTE.get(), IllagerBruteEntity.class, ILLAGER_BRUTES, 26, 40, true);
        if (first) crownCaptains(level, centre);
        return complete;
    }
    private static void crownCaptains(ServerLevel level, BlockPos centre) {
        List<Raider> candidates = new ArrayList<>(level.getEntitiesOfClass(Raider.class, new net.minecraft.world.phys.AABB(centre).inflate(48.0D),
                r -> (r instanceof Vindicator || r instanceof Pillager || r instanceof Evoker) && !r.isPatrolLeader()));
        Collections.shuffle(candidates);
        int captains = CAPTAINS + (level.random.nextDouble() < SECOND_CAPTAIN_CHANCE ? 1 : 0);
        for (int i = 0; i < captains && i < candidates.size(); i++) {
            Raider captain = candidates.get(i);
            captain.setPatrolLeader(true);
            captain.setItemSlot(EquipmentSlot.HEAD, Raid.getLeaderBannerInstance());
            captain.setDropChance(EquipmentSlot.HEAD, 2.0F);
        }
    }
    private static int countNear(ServerLevel level, BlockPos centre, Class<? extends AbstractIllager> kind) {
        return level.getEntitiesOfClass(kind, new net.minecraft.world.phys.AABB(centre).inflate(48.0D)).size();
    }
    private static void spawnWorkerByBed(ServerLevel level, BoundingBox house) {
        BlockPos head = null;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        search:
        for (int y = house.minY(); y <= house.maxY(); y++) {
            for (int x = house.minX(); x <= house.maxX(); x++) {
                for (int z = house.minZ(); z <= house.maxZ(); z++) {
                    BlockState state = level.getBlockState(p.set(x, y, z));
                    if (state.getBlock() instanceof BedBlock && state.getValue(BedBlock.PART) == BedPart.HEAD) {
                        head = p.immutable();
                        break search;
                    }
                }
            }
        }
        if (head == null) return;
        IllagerEntity worker = ModEntities.ILLAGER.get().create(level);
        if (worker == null) return;
        List<double[]> spots = new ArrayList<>();
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            BlockPos side = head.relative(dir);
            if (level.getBlockState(side).getCollisionShape(level, side).isEmpty()
                    && level.getBlockState(side.above()).getCollisionShape(level, side.above()).isEmpty()
                    && !level.getBlockState(side.below()).getCollisionShape(level, side.below()).isEmpty()) {
                spots.add(new double[]{side.getX() + 0.5D, side.getY(), side.getZ() + 0.5D});
            }
        }
        double[] spot = spots.isEmpty()
                ? new double[]{head.getX() + 0.5D, head.getY() + 0.5625D, head.getZ() + 0.5D}
                : spots.get(level.random.nextInt(spots.size()));
        worker.moveTo(spot[0], spot[1], spot[2], level.random.nextFloat() * 360.0F, 0.0F);
        if (!level.noCollision(worker)) return;
        worker.finalizeSpawn(level, level.getCurrentDifficultyAt(head), MobSpawnType.STRUCTURE, null, null);
        worker.setPersistenceRequired();
        level.addFreshEntityWithPassengers(worker);
    }
}
