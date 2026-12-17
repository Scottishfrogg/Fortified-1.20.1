package net.scottishfrogg.fortifiedmod.brewing;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraftforge.common.brewing.IBrewingRecipe;
import java.util.function.Supplier;

public class FortifiedBrewingRecipe implements IBrewingRecipe {
    private final Supplier<? extends Item> inputItem;
    private final Supplier<? extends Potion> inputPotion;
    private final Supplier<? extends Item> ingredient;
    private final Supplier<? extends Item> outputItem;
    private final Supplier<? extends Potion> outputPotion;
    public FortifiedBrewingRecipe(Supplier<? extends Item> inputItem, Supplier<? extends Potion> inputPotion,
                                  Supplier<? extends Item> ingredient,
                                  Supplier<? extends Item> outputItem, Supplier<? extends Potion> outputPotion) {
        this.inputItem = inputItem;
        this.inputPotion = inputPotion;
        this.ingredient = ingredient;
        this.outputItem = outputItem;
        this.outputPotion = outputPotion;
    }
    @Override
    public boolean isInput(ItemStack stack) {
        return stack.is(inputItem.get()) && PotionUtils.getPotion(stack) == inputPotion.get();
    }
    @Override
    public boolean isIngredient(ItemStack stack) {
        return stack.is(ingredient.get());
    }
    @Override
    public ItemStack getOutput(ItemStack input, ItemStack ingredientStack) {
        if (!isInput(input) || !isIngredient(ingredientStack)) {
            return ItemStack.EMPTY;
        }
        return PotionUtils.setPotion(new ItemStack(outputItem.get()), outputPotion.get());
    }
}
