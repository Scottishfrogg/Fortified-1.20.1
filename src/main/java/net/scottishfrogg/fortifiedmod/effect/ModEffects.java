package net.scottishfrogg.fortifiedmod.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.scottishfrogg.fortifiedmod.FortifiedMod;

public class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, FortifiedMod.MOD_ID);
    public static final RegistryObject<MobEffect> MALEVOLENCE = EFFECTS.register("malevolence",
            () -> new FortifiedMobEffect(MobEffectCategory.HARMFUL, 0x6B1E2E)
                    .addAttributeModifier(Attributes.LUCK, "6f1b3f1e-8d2a-4a6e-9a51-3c7d0b2e4f11",
                            -1.0D, AttributeModifier.Operation.ADDITION));
    public static final RegistryObject<MobEffect> PROSPERITY = EFFECTS.register("prosperity",
            () -> new FortifiedMobEffect(MobEffectCategory.BENEFICIAL, 0x3FD16B)
                    .addAttributeModifier(Attributes.LUCK, "a2c9d7e4-5b1f-4c38-8e6a-91d4f0b7c322",
                            1.0D, AttributeModifier.Operation.ADDITION));
    public static final RegistryObject<MobEffect> TAINT = EFFECTS.register("taint",
            () -> new FortifiedMobEffect(MobEffectCategory.HARMFUL, 0x4A5D23)
                    .addAttributeModifier(Attributes.ATTACK_DAMAGE, "d4e8b6a3-7c2f-4f19-b5d0-0a3e9c1f7e33",
                            -4.0D, AttributeModifier.Operation.ADDITION));
}
