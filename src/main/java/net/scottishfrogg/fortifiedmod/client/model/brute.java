package net.scottishfrogg.fortifiedmod.client.model;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.scottishfrogg.fortifiedmod.FortifiedMod;
import net.scottishfrogg.fortifiedmod.client.BrutesAnimation;
import net.scottishfrogg.fortifiedmod.entity.BruteEntity;

public class brute<T extends BruteEntity> extends HierarchicalModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(FortifiedMod.MOD_ID, "brute"), "main");
    private static final float WALK_SWING = 0.6F;
    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;
    public brute(ModelPart root) {
        this.root = root;
        this.head = part("head");
        this.rightArm = part("right_arm");
        this.leftArm = part("left_arm");
        this.rightLeg = part("right_leg");
        this.leftLeg = part("left_leg");
    }
    private ModelPart part(String name) {
        return getAnyDescendantWithName(name)
                .orElseThrow(() -> new IllegalStateException("brute model has no part named " + name));
    }
    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(1.0F, 7.0F, -3.0F));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(32, 33).addBox(-9.0F, -2.0F, -5.0F, 16.0F, 7.0F, 11.0F, new CubeDeformation(0.0F))
                .texOffs(0, 0).addBox(-12.0F, -18.0F, -7.0F, 22.0F, 18.0F, 15.0F, new CubeDeformation(0.0F)), PartPose.offset(-1.0F, -8.0F, 3.0F));
        body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(32, 51).addBox(-5.0F, -14.0F, -6.5F, 10.0F, 14.0F, 10.0F, new CubeDeformation(0.0F))
                .texOffs(74, 0).addBox(-5.0F, -5.8F, -7.0F, 10.0F, 2.0F, 1.0F, new CubeDeformation(0.2F))
                .texOffs(0, 74).addBox(-2.0F, -4.0F, -9.5F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.2F)), PartPose.offset(-1.0F, -17.0F, -3.0F));
        body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 33).mirror().addBox(-6.0F, -4.0F, -4.0F, 7.0F, 32.0F, 9.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-13.0F, -13.0F, 0.0F));
        body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(0, 33).addBox(-1.0F, -4.0F, -5.0F, 7.0F, 32.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offset(11.0F, -13.0F, 1.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(72, 51).addBox(-5.0F, 0.0F, -3.0F, 8.0F, 22.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(4.0F, -5.0F, 2.5F));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(72, 51).mirror().addBox(-3.0F, 0.0F, -4.0F, 8.0F, 22.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offset(-8.0F, -5.0F, 3.5F));
        return LayerDefinition.create(meshdefinition, 128, 128);
    }
    @Override
    public ModelPart root() {
        return root;
    }
    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        root().getAllParts().forEach(ModelPart::resetPose);
        head.yRot = netHeadYaw * ((float) Math.PI / 180F);
        head.xRot = headPitch * ((float) Math.PI / 180F);
        if (limbSwingAmount >= 0.01F) {
            rightLeg.xRot = -1.5F * WALK_SWING * Mth.triangleWave(limbSwing, 13.0F) * limbSwingAmount;
            leftLeg.xRot = 1.5F * WALK_SWING * Mth.triangleWave(limbSwing, 13.0F) * limbSwingAmount;
        }
        if (!entity.slamAnimationState.isStarted()) {
            float partialTick = ageInTicks - entity.tickCount;
            int attackTick = entity.getAttackAnimationTick();
            if (attackTick > 0) {
                rightArm.xRot = -2.0F + 1.5F * Mth.triangleWave((float) attackTick - partialTick, 10.0F);
                leftArm.xRot = -2.0F + 1.5F * Mth.triangleWave((float) attackTick - partialTick, 10.0F);
            } else {
                int flowerTick = entity.getOfferFlowerTick();
                if (flowerTick > 0) {
                    rightArm.xRot = -0.8F + 0.025F * Mth.triangleWave((float) flowerTick, 70.0F);
                    leftArm.xRot = 0.0F;
                } else {
                    rightArm.xRot = (-0.2F + 1.5F * WALK_SWING * Mth.triangleWave(limbSwing, 13.0F)) * limbSwingAmount;
                    leftArm.xRot = (-0.2F - 1.5F * WALK_SWING * Mth.triangleWave(limbSwing, 13.0F)) * limbSwingAmount;
                }
            }
        }
        this.animate(entity.slamAnimationState, BrutesAnimation.smash, ageInTicks);
    }
}
