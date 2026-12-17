package net.scottishfrogg.fortifiedmod.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.scottishfrogg.fortifiedmod.FortifiedMod;
import net.scottishfrogg.fortifiedmod.client.model.virologer;
import net.scottishfrogg.fortifiedmod.entity.VirologerEntity;

public class VirologerRenderer extends MobRenderer<VirologerEntity, virologer<VirologerEntity>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(FortifiedMod.MOD_ID, "textures/entity/virologer_texture.png");
    public VirologerRenderer(EntityRendererProvider.Context context) {
        super(context, new virologer<>(context.bakeLayer(virologer.LAYER_LOCATION)), 0.5F);
        this.addLayer(new FoldedArmsHeldItemLayer<>(this, context.getItemInHandRenderer()));
    }
    @Override
    public ResourceLocation getTextureLocation(VirologerEntity entity) {
        return TEXTURE;
    }
}
