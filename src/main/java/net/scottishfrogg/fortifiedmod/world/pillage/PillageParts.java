package net.scottishfrogg.fortifiedmod.world.pillage;

import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Rotation;
import net.scottishfrogg.fortifiedmod.FortifiedMod;
import java.util.List;

public final class PillageParts {
    private PillageParts() {}
    public static ResourceLocation id(String name) {
        return new ResourceLocation(FortifiedMod.MOD_ID, "pillage/" + name);
    }
    public static final ResourceLocation LIBRARY = id("library");
    public static final ResourceLocation WELL = id("well");
    public static final int WELL_DEPTH = 3;
    public static final ResourceLocation CHURCH = id("church");
    public static final List<ResourceLocation> HOUSES = List.of(id("house_one"), id("house_two"), id("house_three"),
            id("small_house_1"), id("small_house_2"), id("small_house_3"), id("small_house_4"), id("small_house_5"), id("small_house_6"),
            id("big_house_1"), id("big_house_2"), id("big_house_3"), id("big_house_4"), id("big_house_5"), id("big_house_6"), CHURCH);
    public static final List<ResourceLocation> FIELDS = List.of(id("field"));
    public static ResourceLocation pick(List<ResourceLocation> list, RandomSource random) {
        return list.get(random.nextInt(list.size()));
    }
    public static Rotation turn(ResourceLocation id) {
        if (CHURCH.equals(id)) return Rotation.COUNTERCLOCKWISE_90;
        if (isNewHouse(id)) return Rotation.CLOCKWISE_90;
        return Rotation.NONE;
    }
    public static Direction front(ResourceLocation id) {
        if (CHURCH.equals(id)) return Direction.EAST;
        if (isNewHouse(id)) return Direction.WEST;
        return Direction.NORTH;
    }
    public static boolean isNewHouse(ResourceLocation id) {
        String path = id.getPath();
        return path.startsWith("pillage/small_house_") || path.startsWith("pillage/big_house_");
    }
    public static boolean carves(ResourceLocation id) {
        return CHURCH.equals(id) || isNewHouse(id);
    }
    public static boolean isWell(ResourceLocation id) {
        return WELL.equals(id);
    }
    public static int groundLayer(ResourceLocation id) {
        return isWell(id) ? WELL_DEPTH : 0;
    }
    public static int lift(ResourceLocation id) {
        return LIBRARY.equals(id) || HOUSES.contains(id) ? 1 : 0;
    }
    public static boolean isField(ResourceLocation id) {
        return FIELDS.contains(id);
    }
}
