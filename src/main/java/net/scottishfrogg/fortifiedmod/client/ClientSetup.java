package net.scottishfrogg.fortifiedmod.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.scottishfrogg.fortifiedmod.FortifiedMod;
import net.scottishfrogg.fortifiedmod.ModEntities;
import net.scottishfrogg.fortifiedmod.client.model.archer;
import net.scottishfrogg.fortifiedmod.client.model.brute;
import net.scottishfrogg.fortifiedmod.client.model.conjurer;
import net.scottishfrogg.fortifiedmod.client.model.illager;
import net.scottishfrogg.fortifiedmod.client.model.consoler;
import net.scottishfrogg.fortifiedmod.client.model.mud_golem;
import net.scottishfrogg.fortifiedmod.client.model.virologer;
import net.scottishfrogg.fortifiedmod.client.model.warlock;
import net.scottishfrogg.fortifiedmod.client.model.warrior;

@Mod.EventBusSubscriber(modid = FortifiedMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.WARRIOR.get(), WarriorRenderer::new);
        event.registerEntityRenderer(ModEntities.ARCHER.get(), ArcherRenderer::new);
        event.registerEntityRenderer(ModEntities.WARLOCK.get(), WarlockRenderer::new);
        event.registerEntityRenderer(ModEntities.MUD_GOLEM.get(), MudGolemRenderer::new);
        event.registerEntityRenderer(ModEntities.CONSOLER.get(), ConsolerRenderer::new);
        event.registerEntityRenderer(ModEntities.CONJURER.get(), ConjurerRenderer::new);
        event.registerEntityRenderer(ModEntities.VILLAGER_BRUTE.get(), BruteRenderer::new);
        event.registerEntityRenderer(ModEntities.ZOMBIE_WARRIOR.get(), ctx -> new FortifiedZombieRenderer(ctx, "warrior_layer", null));
        event.registerEntityRenderer(ModEntities.ZOMBIE_ARCHER.get(), ctx -> new FortifiedZombieRenderer(ctx, "archer_layer", null));
        event.registerEntityRenderer(ModEntities.ZOMBIE_WARLOCK.get(), ctx -> new FortifiedZombieRenderer(ctx, "warlock_layer", ZombieAccessories.WARLOCK_HAT));
        event.registerEntityRenderer(ModEntities.ZOMBIE_CONJURER.get(), ctx -> new FortifiedZombieRenderer(ctx, "conjurer_layer", ZombieAccessories.CONJURER_BEARD));
        event.registerEntityRenderer(ModEntities.ZOMBIE_BRUTE.get(), ZombieBruteRenderer::new);
        event.registerEntityRenderer(ModEntities.ILLAGER_BRUTE.get(), IllagerBruteRenderer::new);
        event.registerEntityRenderer(ModEntities.ILLAGER.get(), IllagerWorkerRenderer::new);
        event.registerEntityRenderer(ModEntities.VIROLOGER.get(), VirologerRenderer::new);
    }
    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(warrior.LAYER_LOCATION, warrior::createBodyLayer);
        event.registerLayerDefinition(archer.LAYER_LOCATION, archer::createBodyLayer);
        event.registerLayerDefinition(warlock.LAYER_LOCATION, warlock::createBodyLayer);
        event.registerLayerDefinition(mud_golem.LAYER_LOCATION, mud_golem::createBodyLayer);
        event.registerLayerDefinition(consoler.LAYER_LOCATION, consoler::createBodyLayer);
        event.registerLayerDefinition(conjurer.LAYER_LOCATION, conjurer::createBodyLayer);
        event.registerLayerDefinition(brute.LAYER_LOCATION, brute::createBodyLayer);
        event.registerLayerDefinition(illager.LAYER_LOCATION, illager::createBodyLayer);
        event.registerLayerDefinition(ZombieAccessories.WARLOCK_HAT.layer(), ZombieAccessories.WARLOCK_HAT::createLayer);
        event.registerLayerDefinition(ZombieAccessories.CONJURER_BEARD.layer(), ZombieAccessories.CONJURER_BEARD::createLayer);
        event.registerLayerDefinition(virologer.LAYER_LOCATION, virologer::createBodyLayer);
    }
}
