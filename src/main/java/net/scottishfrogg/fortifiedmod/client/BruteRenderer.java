package net.scottishfrogg.fortifiedmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.scottishfrogg.fortifiedmod.FortifiedMod;
import net.scottishfrogg.fortifiedmod.client.model.brute;
import net.scottishfrogg.fortifiedmod.entity.BruteEntity;

public class BruteRenderer extends MobRenderer<BruteEntity, brute<BruteEntity>> {
    private static final float WADDLE_DEGREES = 1.5F;
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(FortifiedMod.MOD_ID, "textures/entity/villager_brute_texture.png");
    public BruteRenderer(EntityRendererProvider.Context context) {
        super(context, new brute<>(context.bakeLayer(brute.LAYER_LOCATION)), 0.9F);
    }
    @Override
    public ResourceLocation getTextureLocation(BruteEntity entity) {
        return TEXTURE;
    }
    @Override
    protected void setupRotations(BruteEntity entity, PoseStack poseStack, float ageInTicks,
                                  float rotationYaw, float partialTicks) {
        super.setupRotations(entity, poseStack, ageInTicks, rotationYaw, partialTicks);
        if (entity.walkAnimation.speed() >= 0.01F) {
            float phase = entity.walkAnimation.position(partialTicks) + 6.0F;
            float sway = (Math.abs(phase % 13.0F - 6.5F) - 3.25F) / 3.25F;
            poseStack.mulPose(Axis.ZP.rotationDegrees(WADDLE_DEGREES * sway));
        }
    }
}
