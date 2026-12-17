package net.scottishfrogg.fortifiedmod.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import net.scottishfrogg.fortifiedmod.FortifiedMod;
import net.scottishfrogg.fortifiedmod.client.model.archer;
import net.scottishfrogg.fortifiedmod.entity.ArcherEntity;

public class ArcherRenderer extends MobRenderer<ArcherEntity, archer<ArcherEntity>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(FortifiedMod.MOD_ID, "textures/entity/archer_texture.png");
    public ArcherRenderer(EntityRendererProvider.Context context) {
        super(context, new archer<>(context.bakeLayer(archer.LAYER_LOCATION)), 0.5F);
        this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
    }
    @Override
    public ResourceLocation getTextureLocation(ArcherEntity entity) {
        return TEXTURE;
    }
}
