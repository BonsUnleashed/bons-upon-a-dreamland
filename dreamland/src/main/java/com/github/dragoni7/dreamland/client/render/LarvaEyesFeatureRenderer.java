package com.github.dragoni7.dreamland.client.render;

import com.github.dragoni7.dreamland.common.entities.mobs.LarvaEntity;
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

// Glowing eyes (red when angry): the whole model drawn again with the eyes render type, as in 1.19.
public class LarvaEyesFeatureRenderer extends GeoRenderLayer<LarvaEntity> {

	private ResourceLocation larvaLayer = DreamlandLoc.createLoc("textures/entity/larva_layer.png");
	private ResourceLocation larvaAngryLayer = DreamlandLoc.createLoc("textures/entity/larva_angry_layer.png");

	public LarvaEyesFeatureRenderer(GeoRenderer<LarvaEntity> entityRendererIn) {
		super(entityRendererIn);
	}

	@Override
	public void render(PoseStack poseStack, LarvaEntity larvaEntity, BakedGeoModel bakedModel, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
		ResourceLocation txt = larvaLayer;

		if (larvaEntity.isAngry()) {
			txt = larvaAngryLayer;
		}

		RenderType eyes = RenderType.eyes(txt);
		getRenderer().reRender(bakedModel, poseStack, bufferSource, larvaEntity, eyes, bufferSource.getBuffer(eyes), partialTick, 15728640, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
	}
}
