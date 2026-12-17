package net.scottishfrogg.fortifiedmod.potion;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.scottishfrogg.fortifiedmod.FortifiedMod;
import net.scottishfrogg.fortifiedmod.effect.ModEffects;

public class ModPotions {
    public static final DeferredRegister<Potion> POTIONS =
            DeferredRegister.create(ForgeRegistries.POTIONS, FortifiedMod.MOD_ID);
    public static final int DURATION = 3 * 60 * 20;
    public static final RegistryObject<Potion> MALEVOLENCE = POTIONS.register("malevolence",
            () -> new Potion("malevolence", new MobEffectInstance(ModEffects.MALEVOLENCE.get(), DURATION)));
    public static final RegistryObject<Potion> PROSPERITY = POTIONS.register("prosperity",
            () -> new Potion("prosperity", new MobEffectInstance(ModEffects.PROSPERITY.get(), DURATION)));
    public static final RegistryObject<Potion> TAINT = POTIONS.register("taint",
            () -> new Potion("taint", new MobEffectInstance(ModEffects.TAINT.get(), DURATION)));
}
