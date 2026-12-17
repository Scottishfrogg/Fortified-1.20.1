package net.scottishfrogg.fortifiedmod.world;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.scottishfrogg.fortifiedmod.FortifiedMod;

public class WarriorVillageData extends SavedData {
    private static final String NAME = FortifiedMod.MOD_ID + "_warrior_villages";
    private final LongSet warriorBells = new LongOpenHashSet();
    private final LongSet archerBells = new LongOpenHashSet();
    private final LongSet warlockBells = new LongOpenHashSet();
    private final LongSet conjurerBells = new LongOpenHashSet();
    private final LongSet bruteBells = new LongOpenHashSet();
    private final LongSet pillageStarts = new LongOpenHashSet();
    private final LongSet mansionStarts = new LongOpenHashSet();
    public static WarriorVillageData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(WarriorVillageData::load, WarriorVillageData::new, NAME);
    }
    public static WarriorVillageData load(CompoundTag tag) {
        WarriorVillageData data = new WarriorVillageData();
        for (long pos : tag.getLongArray("Bells")) data.warriorBells.add(pos);
        for (long pos : tag.getLongArray("ArcherBells")) data.archerBells.add(pos);
        for (long pos : tag.getLongArray("WarlockBells")) data.warlockBells.add(pos);
        for (long pos : tag.getLongArray("ConjurerBells")) data.conjurerBells.add(pos);
        for (long pos : tag.getLongArray("BruteBells")) data.bruteBells.add(pos);
        for (long pos : tag.getLongArray("PillageStarts")) data.pillageStarts.add(pos);
        for (long pos : tag.getLongArray("MansionStarts")) data.mansionStarts.add(pos);
        return data;
    }
    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putLongArray("Bells", warriorBells.toLongArray());
        tag.putLongArray("ArcherBells", archerBells.toLongArray());
        tag.putLongArray("WarlockBells", warlockBells.toLongArray());
        tag.putLongArray("ConjurerBells", conjurerBells.toLongArray());
        tag.putLongArray("BruteBells", bruteBells.toLongArray());
        tag.putLongArray("PillageStarts", pillageStarts.toLongArray());
        tag.putLongArray("MansionStarts", mansionStarts.toLongArray());
        return tag;
    }
    public boolean hasWarriors(BlockPos pos) { return warriorBells.contains(pos.asLong()); }
    public boolean hasArchers(BlockPos pos) { return archerBells.contains(pos.asLong()); }
    public boolean hasWarlocks(BlockPos pos) { return warlockBells.contains(pos.asLong()); }
    public boolean hasConjurers(BlockPos pos) { return conjurerBells.contains(pos.asLong()); }
    public boolean hasBrutes(BlockPos pos) { return bruteBells.contains(pos.asLong()); }
    public void addBrutes(BlockPos pos) {
        bruteBells.add(pos.asLong());
        setDirty();
    }
    public boolean hasPillage(long chunkPos) { return pillageStarts.contains(chunkPos); }
    public boolean hasMansion(long chunkPos) { return mansionStarts.contains(chunkPos); }
    public void addPillage(long chunkPos) {
        pillageStarts.add(chunkPos);
        setDirty();
    }
    public void addMansion(long chunkPos) {
        mansionStarts.add(chunkPos);
        setDirty();
    }
    public void addWarriors(BlockPos pos) {
        warriorBells.add(pos.asLong());
        setDirty();
    }
    public void addArchers(BlockPos pos) {
        archerBells.add(pos.asLong());
        setDirty();
    }
    public void addConjurers(BlockPos pos) {
        conjurerBells.add(pos.asLong());
        setDirty();
    }
    public void addWarlocks(BlockPos pos) {
        warlockBells.add(pos.asLong());
        setDirty();
    }
}
