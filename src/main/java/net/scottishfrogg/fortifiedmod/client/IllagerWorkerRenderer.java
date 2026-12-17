package net.scottishfrogg.fortifiedmod.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import net.scottishfrogg.fortifiedmod.FortifiedMod;
import net.scottishfrogg.fortifiedmod.client.model.illager;
import net.scottishfrogg.fortifiedmod.entity.IllagerEntity;

public class IllagerWorkerRenderer extends MobRenderer<IllagerEntity, illager<IllagerEntity>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(FortifiedMod.MOD_ID, "textures/entity/illager_texture.png");
    private static final ResourceLocation PILLAGE_TEXTURE =
            new ResourceLocation(FortifiedMod.MOD_ID, "textures/entity/illager_pillage_texture.png");
    public IllagerWorkerRenderer(EntityRendererProvider.Context context) {
        super(context, new illager<>(context.bakeLayer(illager.LAYER_LOCATION)), 0.5F);
        this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
    }
    @Override
    public ResourceLocation getTextureLocation(IllagerEntity entity) {
        return entity.isPillageBorn() ? PILLAGE_TEXTURE : TEXTURE;
    }
}
