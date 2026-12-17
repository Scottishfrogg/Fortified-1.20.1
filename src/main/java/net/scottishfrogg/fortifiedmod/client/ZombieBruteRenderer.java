package net.scottishfrogg.fortifiedmod.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.scottishfrogg.fortifiedmod.FortifiedMod;
import net.scottishfrogg.fortifiedmod.entity.BruteEntity;
import net.scottishfrogg.fortifiedmod.entity.ZombieBruteEntity;

public class ZombieBruteRenderer extends BruteRenderer {
    private static final ResourceLocation ZOMBIE_TEXTURE =
            new ResourceLocation(FortifiedMod.MOD_ID, "textures/entity/zombie_brute_texture.png");
    public ZombieBruteRenderer(EntityRendererProvider.Context context) {
        super(context);
    }
    @Override
    public ResourceLocation getTextureLocation(BruteEntity entity) {
        return ZOMBIE_TEXTURE;
    }
    @Override
    protected boolean isShaking(BruteEntity entity) {
        return (entity instanceof ZombieBruteEntity zombie && zombie.isConverting()) || super.isShaking(entity);
    }
}
