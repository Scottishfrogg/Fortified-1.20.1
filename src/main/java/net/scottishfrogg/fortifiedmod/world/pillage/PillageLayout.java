package net.scottishfrogg.fortifiedmod.world.pillage;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure.GenerationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class PillageLayout {
    private PillageLayout() {}
    private static final int MAX_SLOPE = 5;
    private static final int FLAT_RANGE = 2;
    private static final int REACH = 76;
    private static final int STRIDE = 3;
    private static final int TRIES = 40;
    private static final int WELL_RANGE = 30;
    private static final int MIN_BUILDINGS = 7;
    private static final int MAX_BUILDINGS = 30;
    private static final int TARGET_MIN = 16;
    private static final int ATTEMPTS = 6;
    private static final int GAP = 6;
    private static final int[][] SIDES = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};
    public static void generate(GenerationContext ctx, StructurePiecesBuilder builder, BlockPos centre, PillageHeights heights) {
        PillagePiece library = place(ctx, heights, PillageParts.LIBRARY, centre.getX(), centre.getZ(), Rotation.NONE, ctx.random());
        if (library == null) return;
        for (int attempt = 0; attempt < ATTEMPTS && !heights.exhausted(); attempt++) {
            Layout layout = layout(ctx, heights, library, centre);
            if (layout.buildings().size() < MIN_BUILDINGS) continue;
            int[] flat = new int[layout.segments().size() * 4];
            for (int i = 0; i < layout.segments().size(); i++) System.arraycopy(layout.segments().get(i), 0, flat, i * 4, 4);
            builder.addPiece(new PillagePathPiece(flat, ctx.random().nextLong(), centre.getY() - 1));
            layout.buildings().forEach(builder::addPiece);
            return;
        }
    }
    private record Layout(List<int[]> segments, List<PillagePiece> buildings) {}
    private static Layout layout(GenerationContext ctx, PillageHeights heights, PillagePiece library, BlockPos centre) {
        RandomSource random = ctx.random();
        java.util.Random shuffler = new java.util.Random(random.nextLong());
        int cx = centre.getX(), cz = centre.getZ();
        List<PillagePiece> buildings = new ArrayList<>();
        buildings.add(library);
        List<int[]> footprints = new ArrayList<>();
        footprints.add(rect(cx, cz, ctx.structureTemplateManager().getOrCreate(PillageParts.LIBRARY).getSize(), Rotation.NONE));
        List<int[]> segments = new ArrayList<>();
        List<int[]> spokes = new ArrayList<>();
        segments.add(new int[]{cx - 8, cz - 7, cx + 7, cz - 7});
        segments.add(new int[]{cx + 7, cz - 7, cx + 7, cz + 7});
        segments.add(new int[]{cx + 7, cz + 7, cx - 8, cz + 7});
        segments.add(new int[]{cx - 8, cz + 7, cx - 8, cz - 7});
        List<int[]> sides = new ArrayList<>(List.of(SIDES));
        Collections.shuffle(sides, shuffler);
        int roads = 4;
        for (int i = 0; i < roads; i++) {
            int[] side = sides.get(i);
            int lateral = random.nextInt(7) - 3;
            int sx = cx + (side[0] > 0 ? 7 : side[0] < 0 ? -8 : lateral);
            int sz = cz + (side[1] != 0 ? side[1] * 7 : lateral);
            road(segments, spokes, random, cx, cz, sx, sz, side[0], side[1]);
        }
        List<int[]> spots = new ArrayList<>();
        for (int[] s : spokes) {
            int dx = Integer.signum(s[2] - s[0]), dz = Integer.signum(s[3] - s[1]);
            int length = Math.abs(s[2] - s[0]) + Math.abs(s[3] - s[1]);
            for (int t = 2; t <= length - 2; t += STRIDE) {
                int px = s[0] + dx * t, pz = s[1] + dz * t;
                spots.add(new int[]{px, pz, dz, -dx});
                spots.add(new int[]{px, pz, -dz, dx});
            }
        }
        Collections.shuffle(spots, shuffler);
        int total = TARGET_MIN + random.nextInt(MAX_BUILDINGS - TARGET_MIN + 1);
        int fields = 2 + random.nextInt(2) + (total - TARGET_MIN) / 4;
        int houses = total - 2 - fields;
        List<ResourceLocation> wanted = new ArrayList<>();
        wanted.add(PillageParts.WELL);
        for (int i = 0; i < houses; i++) wanted.add(PillageParts.pick(PillageParts.HOUSES, random));
        for (int i = 0; i < fields; i++) wanted.add(PillageParts.pick(PillageParts.FIELDS, random));
        for (ResourceLocation id : wanted) {
            Vec3i size = ctx.structureTemplateManager().getOrCreate(id).getSize();
            int range = PillageParts.isWell(id) ? WELL_RANGE : REACH + 12;
            int tries = 0;
            for (int[] spot : spots) {
                if (tries >= TRIES || heights.exhausted()) break;
                Rotation rotation = facing(-spot[2], -spot[3]).getRotated(PillageParts.turn(id));
                boolean turned = rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90;
                int depth = spot[2] != 0 ? (turned ? size.getZ() : size.getX()) : (turned ? size.getX() : size.getZ());
                int offset = depth / 2 + 3;
                int x = spot[0] + spot[2] * offset, z = spot[1] + spot[3] * offset;
                if (Math.max(Math.abs(x - cx), Math.abs(z - cz)) > range) continue;
                int[] rect = rect(x, z, size, rotation);
                if (blocked(rect, footprints, segments)) continue;
                tries++;
                PillagePiece piece = place(ctx, heights, id, x, z, rotation, random);
                if (piece == null) continue;
                buildings.add(piece);
                BoundingBox bb = piece.getBoundingBox();
                footprints.add(new int[]{bb.minX(), bb.minZ(), bb.maxX(), bb.maxZ()});
                if (!PillageParts.isField(id)) {
                    int ex = spot[2] > 0 ? bb.minX() - 1 : spot[2] < 0 ? bb.maxX() + 1 : spot[0];
                    int ez = spot[3] > 0 ? bb.minZ() - 1 : spot[3] < 0 ? bb.maxZ() + 1 : spot[1];
                    segments.add(new int[]{spot[0], spot[1], ex, ez});
                }
                break;
            }
        }
        return new Layout(segments, buildings);
    }
    private static void road(List<int[]> segments, List<int[]> spokes, RandomSource random,
                             int cx, int cz, int x, int z, int dx, int dz) {
        int count = 4 + random.nextInt(3);
        for (int i = 0; i < count; i++) {
            int length = 8 + random.nextInt(7);
            int ex = x + dx * length, ez = z + dz * length;
            if (Math.max(Math.abs(ex - cx), Math.abs(ez - cz)) > REACH) break;
            int[] segment = {x, z, ex, ez};
            segments.add(segment);
            spokes.add(segment);
            x = ex;
            z = ez;
            boolean left = random.nextBoolean();
            int ndx = left ? dz : -dz;
            int ndz = left ? -dx : dx;
            dx = ndx;
            dz = ndz;
        }
    }
    private static Rotation facing(int fx, int fz) {
        if (fx > 0) return Rotation.CLOCKWISE_90;
        if (fx < 0) return Rotation.COUNTERCLOCKWISE_90;
        return fz > 0 ? Rotation.CLOCKWISE_180 : Rotation.NONE;
    }
    private static int[] rect(int x, int z, Vec3i size, Rotation rotation) {
        boolean turned = rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90;
        int w = turned ? size.getZ() : size.getX();
        int d = turned ? size.getX() : size.getZ();
        int x0 = x - w / 2, z0 = z - d / 2;
        return new int[]{x0, z0, x0 + w - 1, z0 + d - 1};
    }
    private static boolean overlaps(int[] a, int[] b, int margin) {
        return a[0] - margin <= b[2] && a[2] + margin >= b[0] && a[1] - margin <= b[3] && a[3] + margin >= b[1];
    }
    private static boolean blocked(int[] rect, List<int[]> footprints, List<int[]> segments) {
        for (int[] f : footprints) {
            if (overlaps(rect, f, GAP)) return true;
        }
        for (int[] s : segments) {
            int[] road = {Math.min(s[0], s[2]) - 1, Math.min(s[1], s[3]) - 1, Math.max(s[0], s[2]) + 1, Math.max(s[1], s[3]) + 1};
            if (overlaps(rect, road, 0)) return true;
        }
        return false;
    }
    private static PillagePiece place(GenerationContext ctx, PillageHeights heights, ResourceLocation id,
                                      int centreX, int centreZ, Rotation rotation, RandomSource random) {
        Vec3i size = ctx.structureTemplateManager().getOrCreate(id).getSize();
        int hx = size.getX() / 2;
        int hz = size.getZ() / 2;
        int reach = Math.max(hx, hz) + 2;
        int[][] samples = {{0, 0}, {-reach, -reach}, {0, -reach}, {reach, -reach}, {-reach, 0}, {reach, 0}, {-reach, reach}, {0, reach}, {reach, reach}};
        int min = Integer.MAX_VALUE, max = Integer.MIN_VALUE;
        int[] levels = new int[samples.length];
        int count = 0;
        for (int[] s : samples) {
            int x = centreX + s[0], z = centreZ + s[1];
            int surface = heights.surface(x, z);
            if (heights.wet(x, z)) return null;
            levels[count++] = surface;
            min = Math.min(min, surface);
            max = Math.max(max, surface);
        }
        if (max - min > MAX_SLOPE) return null;
        int centreSurface = heights.surface(centreX, centreZ);
        Holder<Biome> biome = ctx.biomeSource().getNoiseBiome(QuartPos.fromBlock(centreX), QuartPos.fromBlock(centreSurface), QuartPos.fromBlock(centreZ), ctx.randomState().sampler());
        if (!ctx.validBiome().test(biome)) return null;
        java.util.Arrays.sort(levels);
        int ground = levels[levels.length / 2];
        if (PillageParts.lift(id) > 0) {
            int half = Math.max(hx, hz) + 1;
            int low = Integer.MAX_VALUE, high = Integer.MIN_VALUE;
            for (int dx = -half; dx <= half; dx += 2) {
                for (int dz = -half; dz <= half; dz += 2) {
                    int h = heights.surface(centreX + dx, centreZ + dz);
                    low = Math.min(low, h);
                    high = Math.max(high, h);
                }
            }
            if (high - low > FLAT_RANGE) return null;
            boolean turned = rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90;
            Direction face = rotation.rotate(PillageParts.front(id));
            int extent = (face.getAxis() == Direction.Axis.X ? (turned ? size.getZ() : size.getX()) : (turned ? size.getX() : size.getZ())) / 2 + 2;
            int frontX = centreX + face.getStepX() * extent;
            int frontZ = centreZ + face.getStepZ() * extent;
            if (heights.wet(frontX, frontZ)) return null;
            ground = Math.max(low, Math.min(high, heights.surface(frontX, frontZ)));
        }
        int y = ground - 1 - PillageParts.groundLayer(id) + PillageParts.lift(id);
        BlockPos origin = new BlockPos(centreX - hx, y, centreZ - hz);
        return new PillagePiece(ctx.structureTemplateManager(), id, origin, rotation, random.nextLong());
    }
}
