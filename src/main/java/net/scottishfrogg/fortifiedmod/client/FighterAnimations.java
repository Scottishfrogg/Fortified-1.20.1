package net.scottishfrogg.fortifiedmod.client;

import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.scottishfrogg.fortifiedmod.entity.ArcherEntity;
import net.scottishfrogg.fortifiedmod.entity.ConjurerEntity;
import net.scottishfrogg.fortifiedmod.entity.FighterEntity;
import net.scottishfrogg.fortifiedmod.entity.IllagerEntity;
import net.scottishfrogg.fortifiedmod.entity.WarriorEntity;
import javax.annotation.Nullable;

public final class FighterAnimations {
    private FighterAnimations() {}
    public static void animateWarrior(WarriorEntity warrior, ModelPart head, ModelPart rightArm, ModelPart leftArm,
                                      ModelPart rightLeg, ModelPart leftLeg, @Nullable ModelPart crossedArms,
                                      float limbSwing, float limbSwingAmount, float ageInTicks,
                                      float netHeadYaw, float headPitch, float attackTime) {
        walk(head, rightArm, leftArm, rightLeg, leftLeg, limbSwing, limbSwingAmount, netHeadYaw, headPitch);
        boolean usingItem = warrior.isUsingItem();
        boolean aggressive = warrior.isAggressive();
        showCrossedArms(crossedArms, rightArm, leftArm, !aggressive && !usingItem);
        if (aggressive) {
            AnimationUtils.swingWeaponDown(rightArm, leftArm, warrior, attackTime, ageInTicks);
        }
        useItemPoses(warrior, rightArm, leftArm, ageInTicks);
    }
    public static void animateArcher(ArcherEntity archer, ModelPart head, ModelPart rightArm, ModelPart leftArm,
                                     ModelPart rightLeg, ModelPart leftLeg, @Nullable ModelPart crossedArms,
                                     float limbSwing, float limbSwingAmount, float ageInTicks,
                                     float netHeadYaw, float headPitch, float attackTime) {
        walk(head, rightArm, leftArm, rightLeg, leftLeg, limbSwing, limbSwingAmount, netHeadYaw, headPitch);
        showCrossedArms(crossedArms, rightArm, leftArm, false);
        ItemStack main = archer.getMainHandItem();
        boolean usingMain = archer.isUsingItem() && archer.getUsedItemHand() == InteractionHand.MAIN_HAND;
        if (usingMain && main.getItem() instanceof BowItem) {
            rightArm.yRot = -0.1F + head.yRot;
            leftArm.yRot = 0.1F + head.yRot + 0.4F;
            rightArm.xRot = (-(float) Math.PI / 2F) + head.xRot;
            leftArm.xRot = (-(float) Math.PI / 2F) + head.xRot;
        } else if (usingMain && main.getItem() instanceof CrossbowItem) {
            AnimationUtils.animateCrossbowCharge(rightArm, leftArm, archer, true);
        } else if (main.getItem() instanceof CrossbowItem) {
            AnimationUtils.animateCrossbowHold(rightArm, leftArm, head, true);
        } else if (main.getItem() instanceof BowItem && archer.isAggressive() && !archer.isEating()) {
            AnimationUtils.animateCrossbowHold(rightArm, leftArm, head, true);
        }
        useItemPoses(archer, rightArm, leftArm, ageInTicks);
    }
    public static void animateWarlock(net.minecraft.world.entity.LivingEntity warlock, ModelPart head, @Nullable ModelPart rightArm,
                                      @Nullable ModelPart leftArm, ModelPart rightLeg, ModelPart leftLeg,
                                      @Nullable ModelPart crossedArms, float armsRestXRot,
                                      float limbSwing, float limbSwingAmount, float ageInTicks,
                                      float netHeadYaw, float headPitch, float attackTime) {
        walk(head, rightArm, leftArm, rightLeg, leftLeg, limbSwing, limbSwingAmount, netHeadYaw, headPitch);
        boolean drinking = warlock.isUsingItem();
        boolean throwing = attackTime > 0.0F;
        if (crossedArms != null) {
            if (rightArm != null && leftArm != null) {
                showCrossedArms(crossedArms, rightArm, leftArm, !drinking && !throwing);
            } else {
                crossedArms.visible = true;
                float x = armsRestXRot;
                if (drinking) x -= 0.35F;
                if (throwing) x -= Mth.sin(attackTime * (float) Math.PI) * 1.2F;
                crossedArms.xRot = x;
            }
        }
        if (rightArm != null) {
            if (drinking) {
                rightArm.xRot = -1.2F + Mth.sin(ageInTicks * 1.5F) * 0.1F;
                rightArm.yRot = -0.4F;
            }
            if (throwing) {
                rightArm.xRot -= Mth.sin(attackTime * (float) Math.PI) * 2.4F;
            }
        }
    }
    public static void animateVirologer(ModelPart head, @Nullable ModelPart rightArm, @Nullable ModelPart leftArm,
                                        ModelPart rightLeg, ModelPart leftLeg, @Nullable ModelPart crossedArms,
                                        float armsRestXRot, float limbSwing, float limbSwingAmount,
                                        float netHeadYaw, float headPitch) {
        walk(head, rightArm, leftArm, rightLeg, leftLeg, limbSwing, limbSwingAmount, netHeadYaw, headPitch);
        if (crossedArms != null) {
            crossedArms.visible = true;
            crossedArms.xRot = armsRestXRot;
        }
        if (rightArm != null) rightArm.visible = crossedArms == null;
        if (leftArm != null) leftArm.visible = crossedArms == null;
    }
    public static void animateConjurer(ConjurerEntity conjurer, ModelPart head, ModelPart rightArm, ModelPart leftArm,
                                       ModelPart rightLeg, ModelPart leftLeg, @Nullable ModelPart crossedArms,
                                       float limbSwing, float limbSwingAmount, float ageInTicks,
                                       float netHeadYaw, float headPitch) {
        walk(head, rightArm, leftArm, rightLeg, leftLeg, limbSwing, limbSwingAmount, netHeadYaw, headPitch);
        boolean casting = conjurer.isCastingSpell();
        showCrossedArms(crossedArms, rightArm, leftArm, !casting);
        rightArm.setPos(rightArm.getInitialPose().x, rightArm.getInitialPose().y, rightArm.getInitialPose().z);
        leftArm.setPos(leftArm.getInitialPose().x, leftArm.getInitialPose().y, leftArm.getInitialPose().z);
        if (casting) {
            rightArm.setPos(rightArm.getInitialPose().x + 2.0F, rightArm.getInitialPose().y + 1.0F, rightArm.getInitialPose().z);
            leftArm.setPos(leftArm.getInitialPose().x - 2.0F, leftArm.getInitialPose().y + 1.0F, leftArm.getInitialPose().z);
            rightArm.xRot = Mth.cos(ageInTicks * 0.6662F) * 0.25F;
            leftArm.xRot = Mth.cos(ageInTicks * 0.6662F) * 0.25F;
            rightArm.yRot = 0.0F;
            leftArm.yRot = 0.0F;
            rightArm.zRot = 2.3561945F;
            leftArm.zRot = -2.3561945F;
        }
    }
    public static void animateIllager(IllagerEntity illager, ModelPart head, ModelPart rightArm, ModelPart leftArm,
                                      ModelPart rightLeg, ModelPart leftLeg, @Nullable ModelPart crossedArms,
                                      float limbSwing, float limbSwingAmount, float ageInTicks,
                                      float netHeadYaw, float headPitch, float attackTime) {
        walk(head, rightArm, leftArm, rightLeg, leftLeg, limbSwing, limbSwingAmount, netHeadYaw, headPitch);
        var pose = illager.getArmPose();
        showCrossedArms(crossedArms, rightArm, leftArm, pose == net.minecraft.world.entity.monster.AbstractIllager.IllagerArmPose.CROSSED);
        switch (pose) {
            case ATTACKING -> {
                if (illager.getMainHandItem().isEmpty()) {
                    AnimationUtils.animateZombieArms(leftArm, rightArm, true, attackTime, ageInTicks);
                } else {
                    AnimationUtils.swingWeaponDown(rightArm, leftArm, illager, attackTime, ageInTicks);
                }
            }
            case CELEBRATING -> {
                rightArm.xRot = Mth.cos(ageInTicks * 0.6662F) * 0.05F;
                rightArm.yRot = 0.0F;
                rightArm.zRot = 2.670354F;
                leftArm.xRot = Mth.cos(ageInTicks * 0.6662F) * 0.05F;
                leftArm.yRot = 0.0F;
                leftArm.zRot = -2.3561945F;
            }
            default -> { }
        }
    }
    private static void walk(ModelPart head, @Nullable ModelPart rightArm, @Nullable ModelPart leftArm,
                             ModelPart rightLeg, ModelPart leftLeg, float limbSwing, float limbSwingAmount,
                             float netHeadYaw, float headPitch) {
        head.yRot = netHeadYaw * ((float) Math.PI / 180F);
        head.xRot = headPitch * ((float) Math.PI / 180F);
        if (rightArm != null) {
            rightArm.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 2.0F * limbSwingAmount * 0.5F;
            rightArm.yRot = 0.0F;
            rightArm.zRot = 0.0F;
        }
        if (leftArm != null) {
            leftArm.xRot = Mth.cos(limbSwing * 0.6662F) * 2.0F * limbSwingAmount * 0.5F;
            leftArm.yRot = 0.0F;
            leftArm.zRot = 0.0F;
        }
        rightLeg.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount * 0.5F;
        rightLeg.yRot = 0.0F;
        rightLeg.zRot = 0.0F;
        leftLeg.xRot = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount * 0.5F;
        leftLeg.yRot = 0.0F;
        leftLeg.zRot = 0.0F;
    }
    private static void showCrossedArms(@Nullable ModelPart crossedArms, ModelPart rightArm, ModelPart leftArm,
                                        boolean crossed) {
        if (crossedArms == null) return;
        crossedArms.visible = crossed;
        rightArm.visible = !crossed;
        leftArm.visible = !crossed;
    }
    private static void useItemPoses(FighterEntity entity, ModelPart rightArm, ModelPart leftArm, float ageInTicks) {
        if (!entity.isUsingItem()) return;
        if (entity.getUsedItemHand() == InteractionHand.OFF_HAND) {
            leftArm.xRot = leftArm.xRot * 0.5F - 0.9424779F;
            leftArm.yRot = (float) Math.PI / 6F;
        } else if (entity.isEating()) {
            rightArm.xRot = -1.2F + Mth.sin(ageInTicks * 1.5F) * 0.1F;
            rightArm.yRot = -0.4F;
        }
    }
}
