package net.scottishfrogg.fortifiedmod.world.pillage;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public class PillagePiece extends TemplateStructurePiece {
    private final long seed;
    public PillagePiece(StructureTemplateManager manager, ResourceLocation id, BlockPos pos, Rotation rotation, long seed) {
        super(ModStructures.PILLAGE_PIECE.get(), 0, manager, id, id.toString(),
                settings(manager, id, rotation, seed), pos);
        this.seed = seed;
    }
    public PillagePiece(StructurePieceSerializationContext ctx, CompoundTag tag) {
        super(ModStructures.PILLAGE_PIECE.get(), tag, ctx.structureTemplateManager(),
                id -> settings(ctx.structureTemplateManager(), id, Rotation.valueOf(tag.getString("Rot")), tag.getLong("Seed")));
        this.seed = tag.getLong("Seed");
    }
    private static StructurePlaceSettings settings(StructureTemplateManager manager, ResourceLocation id, Rotation rotation, long seed) {
        StructureTemplate template = manager.getOrCreate(id);
        Vec3i size = template.getSize();
        return new StructurePlaceSettings()
                .setRotation(rotation)
                .setMirror(Mirror.NONE)
                .setRotationPivot(new BlockPos(size.getX() / 2, 0, size.getZ() / 2))
                .addProcessor(new PillageProcessor(seed, PillageParts.isField(id), PillageParts.isWell(id)));
    }
    private void clearTerrain(WorldGenLevel level, BoundingBox box) {
        BoundingBox bb = this.boundingBox;
        int floorY = this.templatePosition.getY();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int x = Math.max(bb.minX(), box.minX()); x <= Math.min(bb.maxX(), box.maxX()); x++) {
            for (int z = Math.max(bb.minZ(), box.minZ()); z <= Math.min(bb.maxZ(), box.maxZ()); z++) {
                for (int y = floorY + 1; y <= bb.maxY(); y++) {
                    p.set(x, y, z);
                    BlockState state = level.getBlockState(p);
                    if (state.isAir() || !state.getFluidState().isEmpty()) continue;
                    if (state.is(BlockTags.DIRT) || state.is(BlockTags.SAND) || state.is(BlockTags.BASE_STONE_OVERWORLD) || state.canBeReplaced()) {
                        level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }
        }
    }
    public ResourceLocation templateId() {
        return new ResourceLocation(this.templateName);
    }
    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext ctx, CompoundTag tag) {
        super.addAdditionalSaveData(ctx, tag);
        tag.putString("Rot", this.placeSettings.getRotation().name());
        tag.putLong("Seed", this.seed);
    }
    @Override
    protected void handleDataMarker(String marker, BlockPos pos, ServerLevelAccessor level, RandomSource random, BoundingBox box) {
    }
    @Override
    public void postProcess(WorldGenLevel level, StructureManager structures, ChunkGenerator generator,
                            RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pivot) {
        super.postProcess(level, structures, generator, random, box, chunkPos, pivot);
        BoundingBox bb = this.boundingBox;
        int groundLayer = PillageParts.groundLayer(templateId());
        if (PillageParts.carves(templateId())) clearTerrain(level, box);
        int floorY = this.templatePosition.getY() + groundLayer;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int x = Math.max(bb.minX(), box.minX()); x <= Math.min(bb.maxX(), box.maxX()); x++) {
            for (int z = Math.max(bb.minZ(), box.minZ()); z <= Math.min(bb.maxZ(), box.maxZ()); z++) {
                p.set(x, floorY, z);
                BlockState floor = level.getBlockState(p);
                if (groundLayer > 0 || floor.isAir() || !floor.getFluidState().isEmpty()) continue;
                int solid = 0;
                for (int y = floorY - 1; y >= floorY - 32 && y > level.getMinBuildHeight() && solid < 3; y--) {
                    p.setY(y);
                    BlockState below = level.getBlockState(p);
                    if (below.isAir() || below.canBeReplaced() || !below.getFluidState().isEmpty()) {
                        level.setBlock(p, Blocks.DIRT.defaultBlockState(), 2);
                        solid = 0;
                    } else {
                        solid++;
                    }
                }
            }
        }
    }
}
