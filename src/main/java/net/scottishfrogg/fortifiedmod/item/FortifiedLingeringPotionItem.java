package net.scottishfrogg.fortifiedmod.item;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.LingeringPotionItem;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.level.Level;
import java.util.function.Supplier;

public class FortifiedLingeringPotionItem extends LingeringPotionItem {
    private final Supplier<? extends Potion> potion;
    public FortifiedLingeringPotionItem(Supplier<? extends Potion> potion, Properties properties) {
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
        FortifiedPotionItem.ensurePotion(stack, potion.get());
    }
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!level.isClientSide) {
            ThrownPotion thrown = new ThrownPotion(level, player);
            thrown.setItem(PotionUtils.setPotion(new ItemStack(Items.LINGERING_POTION), potion.get()));
            thrown.shootFromRotation(player, player.getXRot(), player.getYRot(), -20.0F, 0.5F, 1.0F);
            level.addFreshEntity(thrown);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.LINGERING_POTION_THROW, SoundSource.NEUTRAL, 0.5F,
                0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
        player.awardStat(Stats.ITEM_USED.get(this));
        if (!player.getAbilities().instabuild) {
            held.shrink(1);
        }
        return InteractionResultHolder.sidedSuccess(held, level.isClientSide());
    }
}
