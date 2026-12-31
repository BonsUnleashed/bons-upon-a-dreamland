package com.github.dragoni7.dreamland.client.render;

import com.github.dragoni7.dreamland.client.model.LarvaModel;
import com.github.dragoni7.dreamland.common.entities.mobs.LarvaEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class LarvaRender extends GeoEntityRenderer<LarvaEntity> {

	public LarvaRender(Context renderManager) {
		super(renderManager, new LarvaModel());
		this.addRenderLayer(new LarvaEyesFeatureRenderer(this));
	}

	@Override
	public RenderType getRenderType(LarvaEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
		return RenderType.entityCutout(texture);
	}

	@Override
	protected float getDeathMaxRotation(LarvaEntity entityLivingBaseIn) {
		return 0.0F;
	}
}
