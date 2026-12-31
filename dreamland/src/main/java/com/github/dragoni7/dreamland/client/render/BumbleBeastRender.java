package com.github.dragoni7.dreamland.client.render;

import com.github.dragoni7.dreamland.client.model.BumbleBeastModel;
import com.github.dragoni7.dreamland.common.entities.mobs.BumbleBeastEntity;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class BumbleBeastRender extends GeoEntityRenderer<BumbleBeastEntity> {

	public BumbleBeastRender(Context renderManager) {
		super(renderManager, new BumbleBeastModel());
		this.addRenderLayer(new BumbleBeastEyeFeatureRenderer(this));
	}

	@Override
	public RenderType getRenderType(BumbleBeastEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
		return RenderType.entityCutoutNoCull(texture);
	}

	// 1.3.1: a baby Bumble Beast (Dreamland never makes one itself, add-ons may) renders at half size like its hitbox.
	@Override
	public void scaleModelForRender(float widthScale, float heightScale, PoseStack poseStack, BumbleBeastEntity animatable, BakedGeoModel model, boolean isReRender, float partialTick, int packedLight, int packedOverlay) {
		float baby = animatable.isBaby() ? 0.5F : 1.0F;
		super.scaleModelForRender(widthScale * baby, heightScale * baby, poseStack, animatable, model, isReRender, partialTick, packedLight, packedOverlay);
	}
}
