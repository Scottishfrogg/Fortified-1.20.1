package net.scottishfrogg.fortifiedmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.scottishfrogg.fortifiedmod.client.model.warlock;
import net.scottishfrogg.fortifiedmod.entity.WarlockEntity;

public class WarlockHeldItemLayer extends RenderLayer<WarlockEntity, warlock<WarlockEntity>> {
    private final ItemInHandRenderer itemInHandRenderer;
    public WarlockHeldItemLayer(RenderLayerParent<WarlockEntity, warlock<WarlockEntity>> parent,
                                ItemInHandRenderer itemInHandRenderer) {
        super(parent);
        this.itemInHandRenderer = itemInHandRenderer;
    }
    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, WarlockEntity entity,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        ItemStack stack = entity.getMainHandItem();
        if (stack.isEmpty()) return;
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.4F, -0.4F);
        poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
        itemInHandRenderer.renderItem(entity, stack, ItemDisplayContext.GROUND, false, poseStack, buffer, packedLight);
        poseStack.popPose();
    }
}
