package net.scottishfrogg.fortifiedmod.item;

import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.scottishfrogg.fortifiedmod.FortifiedMod;
import net.scottishfrogg.fortifiedmod.ModEntities;
import net.scottishfrogg.fortifiedmod.potion.ModPotions;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, FortifiedMod.MOD_ID);
    private static Item.Properties potionProps() {
        return new Item.Properties().stacksTo(1);
    }
    public static final RegistryObject<Item> FORTIFIED_CREATIVE_TAB_ICON = ITEMS.register("fortified_creative_tab_icon",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> MALEVOLENT_SPIRIT = ITEMS.register("malevolent_spirit",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> BOTTLE_OF_MALEVOLENCE = ITEMS.register("bottle_of_malevolence",
            () -> new FortifiedPotionItem(ModPotions.MALEVOLENCE, potionProps()));
    public static final RegistryObject<Item> MALEVOLENT_SPLASH_POTION = ITEMS.register("malevolent_splash_potion",
            () -> new FortifiedSplashPotionItem(ModPotions.MALEVOLENCE, potionProps()));
    public static final RegistryObject<Item> MALEVOLENT_LINGERING_POTION = ITEMS.register("malevolent_lingering_potion",
            () -> new FortifiedLingeringPotionItem(ModPotions.MALEVOLENCE, potionProps()));
    public static final RegistryObject<Item> BOTTLE_OF_PROSPERITY = ITEMS.register("bottle_of_prosperity",
            () -> new FortifiedPotionItem(ModPotions.PROSPERITY, potionProps()));
    public static final RegistryObject<Item> PROSPEROUS_SPLASH_POTION = ITEMS.register("prosperous_splash_potion",
            () -> new FortifiedSplashPotionItem(ModPotions.PROSPERITY, potionProps()));
    public static final RegistryObject<Item> PROSPEROUS_LINGERING_POTION = ITEMS.register("prosperous_lingering_potion",
            () -> new FortifiedLingeringPotionItem(ModPotions.PROSPERITY, potionProps()));
    public static final RegistryObject<Item> BOTTLE_OF_TAINT = ITEMS.register("bottle_of_taint",
            () -> new FortifiedPotionItem(ModPotions.TAINT, potionProps()));
    public static final RegistryObject<Item> TAINTED_SPLASH_POTION = ITEMS.register("tainted_splash_potion",
            () -> new FortifiedSplashPotionItem(ModPotions.TAINT, potionProps()));
    public static final RegistryObject<Item> TAINTED_LINGERING_POTION = ITEMS.register("tainted_lingering_potion",
            () -> new FortifiedLingeringPotionItem(ModPotions.TAINT, potionProps()));
    public static final RegistryObject<Item> WARRIOR_SPAWN_EGG = ITEMS.register("warrior_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.WARRIOR, 0x8B5A2B, 0xA9A9A9, new Item.Properties()));
    public static final RegistryObject<Item> ARCHER_SPAWN_EGG = ITEMS.register("archer_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.ARCHER, 0x5C7A3A, 0x8B5A2B, new Item.Properties()));
    public static final RegistryObject<Item> WARLOCK_SPAWN_EGG = ITEMS.register("warlock_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.WARLOCK, 0x4B2A5E, 0x3FD16B, new Item.Properties()));
    public static final RegistryObject<Item> MUD_GOLEM_SPAWN_EGG = ITEMS.register("mud_golem_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.MUD_GOLEM, 0x5A4630, 0x8B7355, new Item.Properties()));
    public static final RegistryObject<Item> CONSOLER_SPAWN_EGG = ITEMS.register("consoler_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.CONSOLER, 0xF2E6A0, 0x7FD6C2, new Item.Properties()));
    public static final RegistryObject<Item> CONJURER_SPAWN_EGG = ITEMS.register("conjurer_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.CONJURER, 0x3A3F6B, 0xE8D27A, new Item.Properties()));
    public static final RegistryObject<Item> VILLAGER_BRUTE_SPAWN_EGG = ITEMS.register("villager_brute_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.VILLAGER_BRUTE, 0x6B4A2E, 0x2F7A3A, new Item.Properties()));
    public static final RegistryObject<Item> ILLAGER_SPAWN_EGG = ITEMS.register("illager_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.ILLAGER, 0x8C9494, 0x2B5A5E, new Item.Properties()));
    public static final RegistryObject<Item> ZOMBIE_WARRIOR_SPAWN_EGG = ITEMS.register("zombie_warrior_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.ZOMBIE_WARRIOR, 0x4E7A4E, 0x8A8A8A, new Item.Properties()));
    public static final RegistryObject<Item> ZOMBIE_ARCHER_SPAWN_EGG = ITEMS.register("zombie_archer_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.ZOMBIE_ARCHER, 0x4E7A4E, 0x6B4A2E, new Item.Properties()));
    public static final RegistryObject<Item> ZOMBIE_WARLOCK_SPAWN_EGG = ITEMS.register("zombie_warlock_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.ZOMBIE_WARLOCK, 0x4E7A4E, 0x7A2E8A, new Item.Properties()));
    public static final RegistryObject<Item> ZOMBIE_CONJURER_SPAWN_EGG = ITEMS.register("zombie_conjurer_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.ZOMBIE_CONJURER, 0x4E7A4E, 0x3A3F6B, new Item.Properties()));
    public static final RegistryObject<Item> ZOMBIE_BRUTE_SPAWN_EGG = ITEMS.register("zombie_brute_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.ZOMBIE_BRUTE, 0x4E7A4E, 0x6B4A2E, new Item.Properties()));
    public static final RegistryObject<Item> ILLAGER_BRUTE_SPAWN_EGG = ITEMS.register("illager_brute_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.ILLAGER_BRUTE, 0x5E6666, 0x1E3F42, new Item.Properties()));
    public static final RegistryObject<Item> VIROLOGER_SPAWN_EGG = ITEMS.register("virologer_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.VIROLOGER, 0x6A4F5C, 0x2B5A5E, new Item.Properties()));
}
