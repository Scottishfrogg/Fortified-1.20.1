package net.scottishfrogg.fortifiedmod.item;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.level.Level;
import java.util.function.Supplier;

public class FortifiedPotionItem extends PotionItem {
    private final Supplier<? extends Potion> potion;
    public FortifiedPotionItem(Supplier<? extends Potion> potion, Properties properties) {
        super(properties);
        this.potion = potion;
    }
    @Override
    public ItemStack getDefaultInstance() {
        return PotionUtils.setPotion(super.getDefaultInstance(), potion.get());
    }
    @Override
    public String getDescriptionId(ItemStack stack) {
        return this.getDescriptionId();
    }
    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        ensurePotion(stack, potion.get());
    }
    public static void ensurePotion(ItemStack stack, Potion potion) {
        if (PotionUtils.getPotion(stack) == net.minecraft.world.item.alchemy.Potions.EMPTY) {
            PotionUtils.setPotion(stack, potion);
        }
    }
}
