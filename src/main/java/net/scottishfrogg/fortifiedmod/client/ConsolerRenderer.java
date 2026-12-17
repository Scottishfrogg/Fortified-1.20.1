package net.scottishfrogg.fortifiedmod.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.scottishfrogg.fortifiedmod.FortifiedMod;
import net.scottishfrogg.fortifiedmod.client.model.consoler;
import net.scottishfrogg.fortifiedmod.entity.ConsolerEntity;

public class ConsolerRenderer extends MobRenderer<ConsolerEntity, consoler<ConsolerEntity>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(FortifiedMod.MOD_ID, "textures/entity/consoler_texture.png");
    public ConsolerRenderer(EntityRendererProvider.Context context) {
        super(context, new consoler<>(context.bakeLayer(consoler.LAYER_LOCATION)), 0.2F);
    }
    @Override
    public ResourceLocation getTextureLocation(ConsolerEntity entity) {
        return TEXTURE;
    }
}
