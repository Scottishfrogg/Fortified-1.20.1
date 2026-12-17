package net.scottishfrogg.fortifiedmod.client;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.resources.ResourceLocation;
import net.scottishfrogg.fortifiedmod.FortifiedMod;
import net.scottishfrogg.fortifiedmod.client.model.GltfCubeModel;

public final class ZombieAccessories {
    public record Accessory(ModelLayerLocation layer, String gltf, ResourceLocation texture, float dx, float dy, float dz) {
        public LayerDefinition createLayer() {
            return GltfCubeModel.load("/assets/" + FortifiedMod.MOD_ID + "/models/entity/" + gltf + ".gltf").toLayerDefinition();
        }
    }
    public static final Accessory WARLOCK_HAT = new Accessory(
            new ModelLayerLocation(new ResourceLocation(FortifiedMod.MOD_ID, "warlock_hat"), "main"),
            "warlock_hat",
            new ResourceLocation(FortifiedMod.MOD_ID, "textures/entity/warlock_hat_layer.png"),
            0.0F, -31.0F, 0.0F);
    public static final Accessory CONJURER_BEARD = new Accessory(
            new ModelLayerLocation(new ResourceLocation(FortifiedMod.MOD_ID, "conjurer_beard"), "main"),
            "conjurer_beard",
            new ResourceLocation(FortifiedMod.MOD_ID, "textures/entity/conjurer_beard_layer.png"),
            0.0F, -17.0F, -15.0F);
    private ZombieAccessories() {}
}
