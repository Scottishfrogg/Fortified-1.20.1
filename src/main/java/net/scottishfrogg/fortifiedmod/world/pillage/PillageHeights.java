package net.scottishfrogg.fortifiedmod.world.pillage;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure.GenerationContext;
import java.util.HashMap;
import java.util.Map;

public final class PillageHeights {
    private static final int LIMIT = 2600;
    private final GenerationContext ctx;
    private final Map<Long, int[]> cache = new HashMap<>();
    private int computed;
    public PillageHeights(GenerationContext ctx) {
        this.ctx = ctx;
    }
    public int[] at(int x, int z) {
        long key = BlockPos.asLong(x, 0, z);
        int[] value = cache.get(key);
        if (value == null) {
            computed++;
            int surface = ctx.chunkGenerator().getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, ctx.heightAccessor(), ctx.randomState());
            int floor = ctx.chunkGenerator().getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, ctx.heightAccessor(), ctx.randomState());
            value = new int[]{surface, surface != floor ? 1 : 0};
            cache.put(key, value);
        }
        return value;
    }
    public int surface(int x, int z) {
        return at(x, z)[0];
    }
    public boolean wet(int x, int z) {
        return at(x, z)[1] != 0;
    }
    public boolean exhausted() {
        return computed > LIMIT;
    }
}
