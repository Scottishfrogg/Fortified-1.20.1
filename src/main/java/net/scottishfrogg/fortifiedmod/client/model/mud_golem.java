package net.scottishfrogg.fortifiedmod.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.IronGolem;
import net.scottishfrogg.fortifiedmod.FortifiedMod;

public class mud_golem<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(FortifiedMod.MOD_ID, "mud_golem"), "main");
    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;
    public mud_golem(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }
    public static LayerDefinition createBodyLayer() {
        return GltfCubeModel.load("/assets/" + FortifiedMod.MOD_ID + "/models/entity/mud_golem.gltf").toLayerDefinition();
    }
    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        head.yRot = netHeadYaw * ((float) Math.PI / 180F);
        head.xRot = headPitch * ((float) Math.PI / 180F);
        if (limbSwingAmount < 0.01F) {
            rightLeg.xRot = 0.0F;
            leftLeg.xRot = 0.0F;
        } else {
            rightLeg.xRot = -1.5F * Mth.triangleWave(limbSwing, 13.0F) * limbSwingAmount;
            leftLeg.xRot = 1.5F * Mth.triangleWave(limbSwing, 13.0F) * limbSwingAmount;
        }
    }
    @Override
    public void prepareMobModel(T entity, float limbSwing, float limbSwingAmount, float partialTick) {
        if (!(entity instanceof IronGolem golem)) return;
        int attackTick = golem.getAttackAnimationTick();
        if (attackTick > 0) {
            rightArm.xRot = -2.0F + 1.5F * Mth.triangleWave((float) attackTick - partialTick, 10.0F);
            leftArm.xRot = -2.0F + 1.5F * Mth.triangleWave((float) attackTick - partialTick, 10.0F);
        } else {
            int flowerTick = golem.getOfferFlowerTick();
            if (flowerTick > 0) {
                rightArm.xRot = -0.8F + 0.025F * Mth.triangleWave((float) flowerTick, 70.0F);
                leftArm.xRot = 0.0F;
            } else {
                rightArm.xRot = (-0.2F + 1.5F * Mth.triangleWave(limbSwing, 13.0F)) * limbSwingAmount;
                leftArm.xRot = (-0.2F - 1.5F * Mth.triangleWave(limbSwing, 13.0F)) * limbSwingAmount;
            }
        }
    }
    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
