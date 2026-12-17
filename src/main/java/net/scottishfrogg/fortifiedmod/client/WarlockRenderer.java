package net.scottishfrogg.fortifiedmod.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.scottishfrogg.fortifiedmod.FortifiedMod;
import net.scottishfrogg.fortifiedmod.client.model.warlock;
import net.scottishfrogg.fortifiedmod.entity.WarlockEntity;

public class WarlockRenderer extends MobRenderer<WarlockEntity, warlock<WarlockEntity>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(FortifiedMod.MOD_ID, "textures/entity/warlock_texture.png");
    public WarlockRenderer(EntityRendererProvider.Context context) {
        super(context, new warlock<>(context.bakeLayer(warlock.LAYER_LOCATION)), 0.5F);
        this.addLayer(new WarlockHeldItemLayer(this, context.getItemInHandRenderer()));
    }
    @Override
    public ResourceLocation getTextureLocation(WarlockEntity entity) {
        return TEXTURE;
    }
}
