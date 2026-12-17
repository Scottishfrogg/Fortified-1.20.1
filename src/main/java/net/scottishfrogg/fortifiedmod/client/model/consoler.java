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
import net.minecraft.world.entity.Mob;
import net.scottishfrogg.fortifiedmod.FortifiedMod;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class consoler<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(FortifiedMod.MOD_ID, "consoler"), "main");
    private static final float DEG = (float) Math.PI / 180F;
    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart body;
    @Nullable private final ModelPart rightWing;
    @Nullable private final ModelPart leftWing;
    @Nullable private final ModelPart rightArm;
    @Nullable private final ModelPart leftArm;
    private final List<ModelPart> leaning = new ArrayList<>();
    private final List<float[]> leaningRest = new ArrayList<>();
    private final float pivotY;
    private final float pivotZ;
    public consoler(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.rightWing = first(root, "rightwing", "right_wing");
        this.leftWing = first(root, "leftwing", "left_wing");
        this.rightArm = first(root, "right_arm", "rightarm");
        this.leftArm = first(root, "left_arm", "leftarm");
        this.pivotY = body.y;
        this.pivotZ = body.z;
        for (ModelPart part : new ModelPart[]{body, rightWing, leftWing, rightArm, leftArm}) {
            if (part != null) {
                leaning.add(part);
                leaningRest.add(new float[]{part.y, part.z});
            }
        }
    }
    @Nullable
    private static ModelPart first(ModelPart root, String... names) {
        for (String name : names) {
            if (root.hasChild(name)) return root.getChild(name);
        }
        return null;
    }
    public static LayerDefinition createBodyLayer() {
        return GltfCubeModel.load("/assets/" + FortifiedMod.MOD_ID + "/models/entity/consoler.gltf").toLayerDefinition();
    }
    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        head.yRot = netHeadYaw * DEG;
        head.xRot = headPitch * DEG;
        float flap = Mth.cos(ageInTicks * 20.0F * DEG + limbSwing) * (float) Math.PI * 0.15F + limbSwingAmount;
        float moving = Math.min(limbSwingAmount / 0.3F, 1.0F);
        float armSway = Mth.cos(ageInTicks * 5.5F * DEG) * 0.1F;
        boolean charging = entity instanceof Mob mob && mob.isAggressive();
        root.y = Mth.cos(ageInTicks * 9.0F * DEG) * 0.25F * (1.0F - moving);
        if (rightWing != null && leftWing != null) {
            rightWing.xRot = 0.43633232F;
            rightWing.yRot = 0.61086524F - flap;
            leftWing.xRot = 0.43633232F;
            leftWing.yRot = -0.61086524F + flap;
        }
        if (rightArm != null && leftArm != null) {
            if (charging) {
                rightArm.xRot = -1.2217305F;
                rightArm.yRot = 0.2617994F;
                rightArm.zRot = -0.47123888F - armSway;
                leftArm.xRot = -1.2217305F;
                leftArm.yRot = -0.2617994F;
                leftArm.zRot = 0.47123888F + armSway;
            } else {
                rightArm.xRot = 0.0F;
                rightArm.yRot = 0.0F;
                rightArm.zRot = (float) Math.PI / 5F + armSway;
                leftArm.xRot = 0.0F;
                leftArm.yRot = 0.0F;
                leftArm.zRot = -((float) Math.PI / 5F + armSway);
            }
        }
        float tilt = charging ? 0.15F : (float) Math.PI / 20F + moving * 0.55F;
        float cos = Mth.cos(tilt);
        float sin = Mth.sin(tilt);
        body.xRot = tilt;
        for (int i = 0; i < leaning.size(); i++) {
            ModelPart part = leaning.get(i);
            if (part == body) continue;
            float dy = leaningRest.get(i)[0] - pivotY;
            float dz = leaningRest.get(i)[1] - pivotZ;
            part.y = pivotY + dy * cos - dz * sin;
            part.z = pivotZ + dy * sin + dz * cos;
            part.xRot += tilt;
        }
    }
    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
