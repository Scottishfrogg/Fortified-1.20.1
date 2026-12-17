package net.scottishfrogg.fortifiedmod.world.pillage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import javax.annotation.Nullable;

public class PillageProcessor extends StructureProcessor {
    public static final Codec<PillageProcessor> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.LONG.fieldOf("seed").forGetter(p -> p.seed),
            Codec.BOOL.fieldOf("field").forGetter(p -> p.field),
            Codec.BOOL.optionalFieldOf("well", false).forGetter(p -> p.well)
    ).apply(i, PillageProcessor::new));
    private static final int DIRT = 0, GRASS = 1, FARMLAND = 2;
    private static final CropBlock[] CROPS = {
            (CropBlock) Blocks.WHEAT, (CropBlock) Blocks.CARROTS, (CropBlock) Blocks.POTATOES, (CropBlock) Blocks.BEETROOTS};
    private final long seed;
    private final boolean field;
    private final boolean well;
    public PillageProcessor(long seed, boolean field, boolean well) {
        this.seed = seed;
        this.field = field;
        this.well = well;
    }
    @Nullable
    @Override
    public StructureBlockInfo processBlock(LevelReader level, BlockPos offset, BlockPos pivot,
                                           StructureBlockInfo raw, StructureBlockInfo info, StructurePlaceSettings settings) {
        BlockPos local = raw.pos();
        BlockState state = raw.state();
        boolean shaftCore = local.getX() >= 2 && local.getX() <= 3 && local.getZ() >= 2 && local.getZ() <= 3;
        if (state.isAir() && (well ? local.getY() < PillageParts.WELL_DEPTH && !shaftCore : local.getY() == 0)) {
            return null;
        }
        if (!field) {
            return info;
        }
        if (local.getY() == 0 && state.is(Blocks.DIRT)) {
            BlockState ground = switch (pick(local.getX(), local.getZ())) {
                case GRASS -> Blocks.GRASS_BLOCK.defaultBlockState();
                case FARMLAND -> Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE, 0);
                default -> Blocks.DIRT.defaultBlockState();
            };
            return new StructureBlockInfo(info.pos(), ground, null);
        }
        if (local.getY() == 1 && state.isAir() && isInterior(local) && pick(local.getX(), local.getZ()) == FARMLAND) {
            RandomSource r = RandomSource.create(hash(local.getX(), local.getZ(), 7));
            CropBlock crop = CROPS[(int) ((seed >>> 8) & 3)];
            int age = Math.max(0, crop.getMaxAge() - r.nextInt(3));
            return new StructureBlockInfo(info.pos(), crop.getStateForAge(age), null);
        }
        return info;
    }
    private static boolean isInterior(BlockPos local) {
        return local.getX() >= 1 && local.getX() <= 7 && local.getZ() >= 1 && local.getZ() <= 8;
    }
    private int pick(int x, int z) {
        RandomSource weights = RandomSource.create(seed);
        float wd = 0.2F + weights.nextFloat();
        float wg = 0.2F + weights.nextFloat();
        float wf = 0.2F + weights.nextFloat();
        float roll = RandomSource.create(hash(x, z, 1)).nextFloat() * (wd + wg + wf);
        if (roll < wd) return DIRT;
        if (roll < wd + wg) return GRASS;
        return FARMLAND;
    }
    private long hash(int x, int z, int salt) {
        long h = seed ^ (x * 341873128712L) ^ (z * 132897987541L) ^ (salt * 0x9E3779B97F4A7C15L);
        h ^= h >>> 30; h *= 0xBF58476D1CE4E5B9L;
        h ^= h >>> 27; h *= 0x94D049BB133111EBL;
        h ^= h >>> 31;
        return h;
    }
    @Override
    protected StructureProcessorType<?> getType() {
        return ModStructures.PILLAGE_PROCESSOR.get();
    }
}
