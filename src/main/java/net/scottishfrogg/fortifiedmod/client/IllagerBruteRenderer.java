package net.scottishfrogg.fortifiedmod.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.scottishfrogg.fortifiedmod.FortifiedMod;
import net.scottishfrogg.fortifiedmod.entity.BruteEntity;

public class IllagerBruteRenderer extends BruteRenderer {
    private static final ResourceLocation ILLAGER_TEXTURE =
            new ResourceLocation(FortifiedMod.MOD_ID, "textures/entity/illager_brute_texture.png");
    public IllagerBruteRenderer(EntityRendererProvider.Context context) {
        super(context);
    }
    @Override
    public ResourceLocation getTextureLocation(BruteEntity entity) {
        return ILLAGER_TEXTURE;
    }
}
