package net.scottishfrogg.fortifiedmod.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.AbstractIllager;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import java.util.Comparator;
import java.util.EnumSet;

public class IllagerSleepGoal extends Goal {
    private static final long BEDTIME = 12000L;
    private static final long WAKE_UP = 23000L;
    private static final int BED_RANGE = 48;
    private static final int GIVE_UP_TICKS = 600;
    private final AbstractIllager illager;
    private BlockPos bed;
    private int giveUp;
    private int cooldown;
    public IllagerSleepGoal(AbstractIllager illager) {
        this.illager = illager;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }
    private boolean bedtime() {
        if (!illager.level().dimensionType().natural()) return false;
        long time = illager.level().getDayTime() % 24000L;
        return time >= BEDTIME && time < WAKE_UP;
    }
    private boolean disturbed() {
        if (!bedtime() || illager.getTarget() != null || illager.isAggressive() || illager.isInWaterOrBubble() || illager.isPassenger()) {
            return true;
        }
        if (illager.tickCount - illager.getLastHurtByMobTimestamp() < 200 && illager.getLastHurtByMob() != null) return true;
        if (illager.getCurrentRaid() != null) return true;
        return illager.level() instanceof ServerLevel level && level.getRaidAt(illager.blockPosition()) != null;
    }
    private boolean bedIsFree(BlockPos pos) {
        BlockState state = illager.level().getBlockState(pos);
        return state.getBlock() instanceof BedBlock && !state.getValue(BedBlock.OCCUPIED);
    }
    @Override
    public boolean canUse() {
        if (cooldown > 0) {
            cooldown--;
            return false;
        }
        if (disturbed() || illager.getRandom().nextInt(10) != 0 || !(illager.level() instanceof ServerLevel level)) {
            return false;
        }
        BlockPos from = illager.blockPosition();
        bed = level.getPoiManager()
                .getInRange(holder -> holder.is(PoiTypes.HOME), from, BED_RANGE, PoiManager.Occupancy.ANY)
                .map(PoiRecord::getPos)
                .filter(this::bedIsFree)
                .min(Comparator.comparingDouble(pos -> pos.distSqr(from)))
                .orElse(null);
        if (bed == null) {
            cooldown = 200;
            return false;
        }
        Path path = illager.getNavigation().createPath(bed, 1);
        if (path == null || !path.canReach()) {
            bed = null;
            cooldown = 200;
            return false;
        }
        return true;
    }
    @Override
    public void start() {
        giveUp = GIVE_UP_TICKS;
        illager.getNavigation().moveTo(bed.getX() + 0.5D, bed.getY(), bed.getZ() + 0.5D, 0.6D);
    }
    @Override
    public boolean canContinueToUse() {
        if (disturbed()) return false;
        if (illager.isSleeping()) return true;
        return bed != null && --giveUp > 0 && bedIsFree(bed);
    }
    @Override
    public void tick() {
        if (illager.isSleeping() || bed == null) return;
        double dx = illager.getX() - (bed.getX() + 0.5D);
        double dz = illager.getZ() - (bed.getZ() + 0.5D);
        if (dx * dx + dz * dz < 2.25D && Math.abs(illager.getY() - bed.getY()) < 1.5D) {
            illager.getNavigation().stop();
            illager.startSleeping(bed);
        } else {
            PathNavigation navigation = illager.getNavigation();
            if (navigation.isDone()) navigation.moveTo(bed.getX() + 0.5D, bed.getY(), bed.getZ() + 0.5D, 0.6D);
        }
    }
    @Override
    public void stop() {
        if (illager.isSleeping()) illager.stopSleeping();
        illager.getNavigation().stop();
        bed = null;
        cooldown = 0;
    }
}
