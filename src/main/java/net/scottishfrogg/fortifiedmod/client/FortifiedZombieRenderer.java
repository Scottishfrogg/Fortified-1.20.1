package net.scottishfrogg.fortifiedmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.ZombieVillagerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.ZombieVillagerRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.layers.VillagerProfessionLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.scottishfrogg.fortifiedmod.FortifiedMod;
import javax.annotation.Nullable;

public class FortifiedZombieRenderer extends ZombieVillagerRenderer {
    private static final ResourceLocation VANILLA_ZOMBIE_VILLAGER =
            new ResourceLocation("minecraft", "textures/entity/zombie_villager/zombie_villager.png");
    public FortifiedZombieRenderer(EntityRendererProvider.Context context, String layerName,
                                   @Nullable ZombieAccessories.Accessory accessory) {
        super(context);
        this.layers.removeIf(layer -> layer instanceof VillagerProfessionLayer);
        this.addLayer(new ClothesLayer(this,
                new ResourceLocation(FortifiedMod.MOD_ID, "textures/entity/" + layerName + ".png")));
        if (accessory != null) {
            this.addLayer(new AccessoryLayer(this, context.bakeLayer(accessory.layer()), accessory));
        }
    }
    @Override
    public ResourceLocation getTextureLocation(ZombieVillager entity) {
        return VANILLA_ZOMBIE_VILLAGER;
    }
    private static class ClothesLayer extends RenderLayer<ZombieVillager, ZombieVillagerModel<ZombieVillager>> {
        private final ResourceLocation texture;
        ClothesLayer(RenderLayerParent<ZombieVillager, ZombieVillagerModel<ZombieVillager>> parent, ResourceLocation texture) {
            super(parent);
            this.texture = texture;
        }
        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, ZombieVillager entity,
                           float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                           float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            renderColoredCutoutModel(getParentModel(), texture, poseStack, buffer, packedLight, entity, 1.0F, 1.0F, 1.0F);
        }
    }
    private static class AccessoryLayer extends RenderLayer<ZombieVillager, ZombieVillagerModel<ZombieVillager>> {
        private final ModelPart part;
        private final ZombieAccessories.Accessory accessory;
        AccessoryLayer(RenderLayerParent<ZombieVillager, ZombieVillagerModel<ZombieVillager>> parent,
                       ModelPart part, ZombieAccessories.Accessory accessory) {
            super(parent);
            this.part = part;
            this.accessory = accessory;
        }
        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, ZombieVillager entity,
                           float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                           float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            poseStack.pushPose();
            getParentModel().getHead().translateAndRotate(poseStack);
            poseStack.translate(accessory.dx() / 16.0F, accessory.dy() / 16.0F, accessory.dz() / 16.0F);
            VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(accessory.texture()));
            part.render(poseStack, consumer, packedLight, LivingEntityRenderer.getOverlayCoords(entity, 0.0F),
                    1.0F, 1.0F, 1.0F, 1.0F);
            poseStack.popPose();
        }
    }
}
