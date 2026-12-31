package com.github.dragoni7.dreamland.client.render;

import com.github.dragoni7.dreamland.client.model.OpalShellModel;
import com.github.dragoni7.dreamland.common.entities.mobs.OpalShellEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class OpalShellRender extends GeoEntityRenderer<OpalShellEntity> {

	public OpalShellRender(Context renderManager) {
		super(renderManager, new OpalShellModel());
	}

	@Override
	public RenderType getRenderType(OpalShellEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
		return RenderType.entityCutout(texture);
	}
}
