package com.github.dragoni7.dreamland.client.render;

import com.github.dragoni7.dreamland.client.model.AncientEggModel;
import com.github.dragoni7.dreamland.common.blocks.tiles.AncientEggTile;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

public class AncientEggRender extends GeoBlockRenderer<AncientEggTile> {

	public AncientEggRender(BlockEntityRendererProvider.Context rendererDispatcherIn) {
		super(new AncientEggModel());
	}

	@Override
	public RenderType getRenderType(AncientEggTile animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
		return RenderType.entityCutout(texture);
	}
}
