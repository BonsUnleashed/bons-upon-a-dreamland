package com.github.dragoni7.dreamland.client.render;

import com.github.dragoni7.dreamland.client.model.OozeModel;
import com.github.dragoni7.dreamland.common.entities.mobs.OozeEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class OozeRender extends GeoEntityRenderer<OozeEntity> {

	public OozeRender(Context renderManager) {
		super(renderManager, new OozeModel());
	}

	@Override
	public RenderType getRenderType(OozeEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
		return RenderType.entityTranslucent(texture);
	}
}
