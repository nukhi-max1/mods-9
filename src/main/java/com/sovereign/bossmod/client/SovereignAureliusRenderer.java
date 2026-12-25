package com.sovereign.bossmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sovereign.bossmod.entity.SovereignAureliusEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class SovereignAureliusRenderer extends GeoEntityRenderer<SovereignAureliusEntity> {
    public SovereignAureliusRenderer(EntityRendererProvider.Context context) {
        super(context, new SovereignAureliusModel());
        this.shadowRadius = 1.15F;
        // Mengaktifkan efek emissive glow (_glowmask.png) untuk mata, core dada, halo, Ea, dan portal Gate of Babylon
        this.addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }

    @Override
    public RenderType getRenderType(SovereignAureliusEntity animatable, ResourceLocation texture,
                                    MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityTranslucent(getTextureLocation(animatable));
    }

    @Override
    public void scaleModelForRender(float widthScale, float heightScale, PoseStack poseStack, SovereignAureliusEntity animatable,
                                    software.bernie.geckolib.cache.object.BakedGeoModel model, boolean isReRender,
                                    float partialTick, int packedLight, int packedOverlay) {
        float divineScale = 1.35F;
        super.scaleModelForRender(divineScale, divineScale, poseStack, animatable, model, isReRender, partialTick, packedLight, packedOverlay);
    }
}
