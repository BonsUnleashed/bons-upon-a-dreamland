package com.github.dragoni7.dreamland.client.render;

import com.github.dragoni7.dreamland.common.entities.mobs.BumbleBeastEntity;
import com.github.dragoni7.dreamland.util.DreamlandLoc;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

// Glowing angry eyes: the whole model drawn again with the eyes render type, as in 1.19.
public class BumbleBeastEyeFeatureRenderer extends GeoRenderLayer<BumbleBeastEntity> {

	private ResourceLocation bumbleBeastAngryLayer = DreamlandLoc.createLoc("textures/entity/bumble_beast_angry_layer.png");

	public BumbleBeastEyeFeatureRenderer(GeoRenderer<BumbleBeastEntity> entityRendererIn) {
		super(entityRendererIn);
	}

	@Override
	public void render(PoseStack poseStack, BumbleBeastEntity bumbleBeastEntity, BakedGeoModel bakedModel, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
		if (bumbleBeastEntity.isAngry()) {
			RenderType eyes = RenderType.eyes(bumbleBeastAngryLayer);
			getRenderer().reRender(bakedModel, poseStack, bufferSource, bumbleBeastEntity, eyes, bufferSource.getBuffer(eyes), partialTick, 15728640, OverlayTexture.RED_OVERLAY_V, 1.0F, 1.0F, 1.0F, 1.0F);
		}
	}
}
