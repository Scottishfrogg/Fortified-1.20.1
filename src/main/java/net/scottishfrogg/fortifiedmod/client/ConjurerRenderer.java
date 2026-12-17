package net.scottishfrogg.fortifiedmod.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.scottishfrogg.fortifiedmod.FortifiedMod;
import net.scottishfrogg.fortifiedmod.client.model.conjurer;
import net.scottishfrogg.fortifiedmod.entity.ConjurerEntity;

public class ConjurerRenderer extends MobRenderer<ConjurerEntity, conjurer<ConjurerEntity>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(FortifiedMod.MOD_ID, "textures/entity/conjurer_texture.png");
    public ConjurerRenderer(EntityRendererProvider.Context context) {
        super(context, new conjurer<>(context.bakeLayer(conjurer.LAYER_LOCATION)), 0.5F);
    }
    @Override
    public ResourceLocation getTextureLocation(ConjurerEntity entity) {
        return TEXTURE;
    }
}
