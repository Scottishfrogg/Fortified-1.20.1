package net.scottishfrogg.fortifiedmod.brewing;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.scottishfrogg.fortifiedmod.item.ModItems;
import net.scottishfrogg.fortifiedmod.potion.ModPotions;
import java.util.function.Supplier;

public class ModBrewing {
    private record Tier(Supplier<? extends Item> bottle, Supplier<? extends Item> splash,
                        Supplier<? extends Item> lingering, Supplier<? extends Potion> potion) {}
    private static final Tier MALEVOLENCE = new Tier(ModItems.BOTTLE_OF_MALEVOLENCE,
            ModItems.MALEVOLENT_SPLASH_POTION, ModItems.MALEVOLENT_LINGERING_POTION, ModPotions.MALEVOLENCE);
    private static final Tier PROSPERITY = new Tier(ModItems.BOTTLE_OF_PROSPERITY,
            ModItems.PROSPEROUS_SPLASH_POTION, ModItems.PROSPEROUS_LINGERING_POTION, ModPotions.PROSPERITY);
    private static final Tier TAINT = new Tier(ModItems.BOTTLE_OF_TAINT,
            ModItems.TAINTED_SPLASH_POTION, ModItems.TAINTED_LINGERING_POTION, ModPotions.TAINT);
    public static void register() {
        add(() -> Items.POTION, () -> Potions.AWKWARD, ModItems.MALEVOLENT_SPIRIT,
                MALEVOLENCE.bottle, MALEVOLENCE.potion);
        addTierUps(MALEVOLENCE);
        addTierUps(PROSPERITY);
        addTierUps(TAINT);
        convert(MALEVOLENCE, PROSPERITY, () -> Items.GLOWSTONE_DUST);
        convert(MALEVOLENCE, TAINT, () -> Items.ROTTEN_FLESH);
    }
    private static void addTierUps(Tier t) {
        add(t.bottle, t.potion, () -> Items.GUNPOWDER, t.splash, t.potion);
        add(t.splash, t.potion, () -> Items.DRAGON_BREATH, t.lingering, t.potion);
    }
    private static void convert(Tier from, Tier to, Supplier<? extends Item> ingredient) {
        add(from.bottle, from.potion, ingredient, to.bottle, to.potion);
        add(from.splash, from.potion, ingredient, to.splash, to.potion);
        add(from.lingering, from.potion, ingredient, to.lingering, to.potion);
    }
    private static void add(Supplier<? extends Item> inItem, Supplier<? extends Potion> inPotion,
                            Supplier<? extends Item> ingredient,
                            Supplier<? extends Item> outItem, Supplier<? extends Potion> outPotion) {
        BrewingRecipeRegistry.addRecipe(new FortifiedBrewingRecipe(inItem, inPotion, ingredient, outItem, outPotion));
    }
}
