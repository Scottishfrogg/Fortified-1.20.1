package net.scottishfrogg.fortifiedmod.world.pillage;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

public class PillagePathPiece extends StructurePiece {
    private final int[] segments;
    private final long seed;
    public PillagePathPiece(int[] segments, long seed, int y) {
        super(ModStructures.PILLAGE_PATH_PIECE.get(), 0, boundsOf(segments, y));
        this.segments = segments;
        this.seed = seed;
    }
    public PillagePathPiece(StructurePieceSerializationContext ctx, CompoundTag tag) {
        super(ModStructures.PILLAGE_PATH_PIECE.get(), tag);
        this.segments = tag.getIntArray("Segments");
        this.seed = tag.getLong("Seed");
    }
    private static BoundingBox boundsOf(int[] s, int y) {
        int minX = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE, maxZ = Integer.MIN_VALUE;
        for (int i = 0; i < s.length; i += 2) {
            minX = Math.min(minX, s[i]);
            maxX = Math.max(maxX, s[i]);
            minZ = Math.min(minZ, s[i + 1]);
            maxZ = Math.max(maxZ, s[i + 1]);
        }
        return new BoundingBox(minX - 2, y, minZ - 2, maxX + 2, y, maxZ + 2);
    }
    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext ctx, CompoundTag tag) {
        tag.putIntArray("Segments", segments);
        tag.putLong("Seed", seed);
    }
    @Override
    public void postProcess(WorldGenLevel level, StructureManager structures, ChunkGenerator generator,
                            RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pivot) {
        for (int i = 0; i + 3 < segments.length; i += 4) {
            int x1 = segments[i], z1 = segments[i + 1], x2 = segments[i + 2], z2 = segments[i + 3];
            boolean alongX = z1 == z2;
            int from = alongX ? Math.min(x1, x2) : Math.min(z1, z2);
            int to = alongX ? Math.max(x1, x2) : Math.max(z1, z2);
            for (int t = from; t <= to; t++) {
                for (int off = -1; off <= 1; off++) {
                    int x = alongX ? t : x1 + off;
                    int z = alongX ? z1 + off : t;
                    if (x < box.minX() || x > box.maxX() || z < box.minZ() || z > box.maxZ()) continue;
                    if (off != 0 && edgeSkipped(x, z)) continue;
                    lay(level, x, z);
                }
            }
        }
    }
    private boolean edgeSkipped(int x, int z) {
        long h = seed ^ (x * 341873128712L) ^ (z * 132897987541L);
        h ^= h >>> 29; h *= 0xBF58476D1CE4E5B9L; h ^= h >>> 32;
        return (h & 3L) == 0L;
    }
    private void lay(WorldGenLevel level, int x, int z) {
        int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1;
        BlockPos pos = new BlockPos(x, y, z);
        BlockState ground = level.getBlockState(pos);
        if (!ground.getFluidState().isEmpty()) {
            level.setBlock(pos, Blocks.OAK_PLANKS.defaultBlockState(), 2);
            return;
        }
        if (!(ground.is(Blocks.GRASS_BLOCK) || ground.is(Blocks.DIRT) || ground.is(Blocks.COARSE_DIRT)
                || ground.is(Blocks.PODZOL) || ground.is(Blocks.SAND) || ground.is(Blocks.GRAVEL))) {
            return;
        }
        BlockPos above = pos.above();
        BlockState up = level.getBlockState(above);
        if (!up.isAir() && !up.canBeReplaced()) return;
        if (!up.isAir()) level.setBlock(above, Blocks.AIR.defaultBlockState(), 2);
        level.setBlock(pos, ground.is(Blocks.SAND) || ground.is(Blocks.GRAVEL)
                ? ground : Blocks.DIRT_PATH.defaultBlockState(), 2);
    }
}
