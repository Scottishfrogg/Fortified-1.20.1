package net.scottishfrogg.fortifiedmod.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import net.scottishfrogg.fortifiedmod.FortifiedMod;
import net.scottishfrogg.fortifiedmod.client.model.warrior;
import net.scottishfrogg.fortifiedmod.entity.WarriorEntity;

public class WarriorRenderer extends MobRenderer<WarriorEntity, warrior<WarriorEntity>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(FortifiedMod.MOD_ID, "textures/entity/warrior_texture.png");
    public WarriorRenderer(EntityRendererProvider.Context context) {
        super(context, new warrior<>(context.bakeLayer(warrior.LAYER_LOCATION)), 0.5F);
        this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
    }
    @Override
    public ResourceLocation getTextureLocation(WarriorEntity entity) {
        return TEXTURE;
    }
}
