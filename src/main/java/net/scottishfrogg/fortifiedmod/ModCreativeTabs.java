package net.scottishfrogg.fortifiedmod;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import net.scottishfrogg.fortifiedmod.item.ModItems;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, FortifiedMod.MOD_ID);
    public static final RegistryObject<CreativeModeTab> FORTIFIED_TAB = TABS.register("fortified_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + FortifiedMod.MOD_ID))
                    .icon(() -> new ItemStack(ModItems.FORTIFIED_CREATIVE_TAB_ICON.get()))
                    .displayItems((params, output) -> {
                        output.accept(ModItems.WARRIOR_SPAWN_EGG.get());
                        output.accept(ModItems.ARCHER_SPAWN_EGG.get());
                        output.accept(ModItems.WARLOCK_SPAWN_EGG.get());
                        output.accept(ModItems.MUD_GOLEM_SPAWN_EGG.get());
                        output.accept(ModItems.CONSOLER_SPAWN_EGG.get());
                        output.accept(ModItems.CONJURER_SPAWN_EGG.get());
                        output.accept(ModItems.VILLAGER_BRUTE_SPAWN_EGG.get());
                        output.accept(ModItems.ILLAGER_SPAWN_EGG.get());
                        output.accept(ModItems.ILLAGER_BRUTE_SPAWN_EGG.get());
                        output.accept(ModItems.VIROLOGER_SPAWN_EGG.get());
                        output.accept(ModItems.ZOMBIE_WARRIOR_SPAWN_EGG.get());
                        output.accept(ModItems.ZOMBIE_ARCHER_SPAWN_EGG.get());
                        output.accept(ModItems.ZOMBIE_WARLOCK_SPAWN_EGG.get());
                        output.accept(ModItems.ZOMBIE_CONJURER_SPAWN_EGG.get());
                        output.accept(ModItems.ZOMBIE_BRUTE_SPAWN_EGG.get());
                        output.accept(ModItems.MALEVOLENT_SPIRIT.get());
                        output.accept(ModItems.BOTTLE_OF_MALEVOLENCE.get().getDefaultInstance());
                        output.accept(ModItems.MALEVOLENT_SPLASH_POTION.get().getDefaultInstance());
                        output.accept(ModItems.MALEVOLENT_LINGERING_POTION.get().getDefaultInstance());
                        output.accept(ModItems.BOTTLE_OF_PROSPERITY.get().getDefaultInstance());
                        output.accept(ModItems.PROSPEROUS_SPLASH_POTION.get().getDefaultInstance());
                        output.accept(ModItems.PROSPEROUS_LINGERING_POTION.get().getDefaultInstance());
                        output.accept(ModItems.BOTTLE_OF_TAINT.get().getDefaultInstance());
                        output.accept(ModItems.TAINTED_SPLASH_POTION.get().getDefaultInstance());
                        output.accept(ModItems.TAINTED_LINGERING_POTION.get().getDefaultInstance());
                    })
                    .build());
}
