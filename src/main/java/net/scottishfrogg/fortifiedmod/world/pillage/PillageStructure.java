package net.scottishfrogg.fortifiedmod.world.pillage;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import java.util.Optional;

public class PillageStructure extends Structure {
    public static final Codec<PillageStructure> CODEC = simpleCodec(PillageStructure::new);
    private static final int SEARCH = 16;
    private static final int STEP = 16;
    private static final int SPAN = 24;
    private static final int MAX_RANGE = 8;
    private static final int MAX_WET = 4;
    public PillageStructure(StructureSettings settings) {
        super(settings);
    }
    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int originX = context.chunkPos().getMiddleBlockX();
        int originZ = context.chunkPos().getMiddleBlockZ();
        Holder<Biome> biome = context.biomeSource().getNoiseBiome(QuartPos.fromBlock(originX), QuartPos.fromBlock(64), QuartPos.fromBlock(originZ), context.randomState().sampler());
        if (!context.validBiome().test(biome)) return Optional.empty();
        PillageHeights heights = new PillageHeights(context);
        int bestX = 0, bestZ = 0, bestCost = Integer.MAX_VALUE;
        for (int dx = -SEARCH; dx <= SEARCH; dx += STEP) {
            for (int dz = -SEARCH; dz <= SEARCH; dz += STEP) {
                int cx = originX + dx, cz = originZ + dz;
                if (heights.wet(cx, cz)) continue;
                int min = Integer.MAX_VALUE, max = Integer.MIN_VALUE, water = 0;
                boolean rough = false;
                for (int ox = -SPAN; ox <= SPAN && !rough; ox += STEP) {
                    for (int oz = -SPAN; oz <= SPAN; oz += STEP) {
                        if (heights.wet(cx + ox, cz + oz)) water++;
                        int surface = heights.surface(cx + ox, cz + oz);
                        min = Math.min(min, surface);
                        max = Math.max(max, surface);
                        if (max - min > MAX_RANGE || water > MAX_WET) {
                            rough = true;
                            break;
                        }
                    }
                }
                if (rough) continue;
                int cost = (max - min + water) * 100 + Math.abs(dx) + Math.abs(dz);
                if (cost < bestCost) {
                    bestCost = cost;
                    bestX = cx;
                    bestZ = cz;
                }
            }
        }
        if (bestCost == Integer.MAX_VALUE) return Optional.empty();
        BlockPos centre = new BlockPos(bestX, heights.surface(bestX, bestZ), bestZ);
        return Optional.of(new GenerationStub(centre, builder -> PillageLayout.generate(context, builder, centre, heights)));
    }
    @Override
    public StructureType<?> type() {
        return ModStructures.PILLAGE.get();
    }
}
