package net.scottishfrogg.fortifiedmod.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.scottishfrogg.fortifiedmod.FortifiedMod;
import net.scottishfrogg.fortifiedmod.client.FighterAnimations;
import javax.annotation.Nullable;

public class virologer<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(FortifiedMod.MOD_ID, "virologer"), "main");
    private static final String GLTF = "/assets/" + FortifiedMod.MOD_ID + "/models/entity/virologer.gltf";
    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;
    @Nullable
    private final ModelPart rightArm;
    @Nullable
    private final ModelPart leftArm;
    @Nullable
    private final ModelPart crossedArms;
    private final float armsRestXRot;
    public virologer(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
        this.rightArm = root.hasChild("right_arm") ? root.getChild("right_arm") : null;
        this.leftArm = root.hasChild("left_arm") ? root.getChild("left_arm") : null;
        this.crossedArms = root.hasChild("arms") ? root.getChild("arms") : null;
        this.armsRestXRot = crossedArms != null ? crossedArms.xRot : 0.0F;
    }
    public ModelPart getHead() {
        return head;
    }
    public static LayerDefinition createBodyLayer() {
        return GltfCubeModel.load(GLTF).toLayerDefinition();
    }
    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        FighterAnimations.animateVirologer(head, rightArm, leftArm, rightLeg, leftLeg, crossedArms, armsRestXRot,
                limbSwing, limbSwingAmount, netHeadYaw, headPitch);
    }
    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
