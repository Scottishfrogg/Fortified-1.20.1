package net.scottishfrogg.fortifiedmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.scottishfrogg.fortifiedmod.FortifiedMod;
import net.scottishfrogg.fortifiedmod.client.model.mud_golem;
import net.scottishfrogg.fortifiedmod.entity.MudGolemEntity;

public class MudGolemRenderer extends MobRenderer<MudGolemEntity, mud_golem<MudGolemEntity>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(FortifiedMod.MOD_ID, "textures/entity/mud_golem_texture.png");
    public MudGolemRenderer(EntityRendererProvider.Context context) {
        super(context, new mud_golem<>(context.bakeLayer(mud_golem.LAYER_LOCATION)), 0.4F);
    }
    @Override
    public ResourceLocation getTextureLocation(MudGolemEntity entity) {
        return TEXTURE;
    }
    @Override
    protected void setupRotations(MudGolemEntity entity, PoseStack poseStack, float ageInTicks,
                                  float rotationYaw, float partialTicks) {
        super.setupRotations(entity, poseStack, ageInTicks, rotationYaw, partialTicks);
        if (entity.walkAnimation.speed() >= 0.01F) {
            float phase = entity.walkAnimation.position(partialTicks) + 6.0F;
            float sway = (Math.abs(phase % 13.0F - 6.5F) - 3.25F) / 3.25F;
            poseStack.mulPose(Axis.ZP.rotationDegrees(6.5F * sway));
        }
    }
}
