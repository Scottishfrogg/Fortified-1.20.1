package net.scottishfrogg.fortifiedmod.event;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import net.minecraft.world.level.block.state.pattern.BlockPatternBuilder;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.scottishfrogg.fortifiedmod.FortifiedMod;
import net.scottishfrogg.fortifiedmod.ModEntities;
import net.scottishfrogg.fortifiedmod.entity.MudGolemEntity;

@Mod.EventBusSubscriber(modid = FortifiedMod.MOD_ID)
public class MudGolemEvents {
    private static BlockPattern pattern;
    private static BlockPattern pattern() {
        if (pattern == null) {
            pattern = BlockPatternBuilder.start()
                    .aisle("^", "#")
                    .where('^', BlockInWorld.hasState(state -> state.is(Blocks.CARVED_PUMPKIN)))
                    .where('#', BlockInWorld.hasState(state -> state.is(Blocks.MUD)))
                    .build();
        }
        return pattern;
    }
    @SubscribeEvent
    public static void onBlockPlaced(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        BlockState placed = event.getPlacedBlock();
        if (!placed.is(Blocks.CARVED_PUMPKIN) && !placed.is(Blocks.MUD)) return;
        BlockPattern.BlockPatternMatch match = pattern().find(level, event.getPos());
        if (match == null) return;
        for (int i = 0; i < pattern().getHeight(); i++) {
            BlockInWorld block = match.getBlock(0, i, 0);
            level.setBlock(block.getPos(), Blocks.AIR.defaultBlockState(), 2);
            level.levelEvent(2001, block.getPos(), Block.getId(block.getState()));
        }
        MudGolemEntity golem = ModEntities.MUD_GOLEM.get().create(level);
        if (golem == null) return;
        BlockPos spawn = match.getBlock(0, 1, 0).getPos();
        golem.moveTo(spawn.getX() + 0.5D, spawn.getY() + 0.05D, spawn.getZ() + 0.5D, 0.0F, 0.0F);
        golem.setPlayerCreated(true);
        level.addFreshEntity(golem);
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, golem.getBoundingBox().inflate(5.0D))) {
            CriteriaTriggers.SUMMONED_ENTITY.trigger(player, golem);
        }
        for (int i = 0; i < pattern().getHeight(); i++) {
            level.blockUpdated(match.getBlock(0, i, 0).getPos(), Blocks.AIR);
        }
    }
}
