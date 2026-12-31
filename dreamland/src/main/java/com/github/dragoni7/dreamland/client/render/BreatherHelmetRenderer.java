package com.github.dragoni7.dreamland.client.render;

import com.github.dragoni7.dreamland.client.model.BreatherHelmetArmorModel;
import com.github.dragoni7.dreamland.common.items.BreatherHelmetArmorItem;

import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class BreatherHelmetRenderer extends GeoArmorRenderer<BreatherHelmetArmorItem> {

	public BreatherHelmetRenderer() {
		super(new BreatherHelmetArmorModel());
	}

	// Bone names of the 1.19 model; only the helmet bone is used.
	@Override
	public GeoBone getHeadBone() {
		return this.model.getBone("helmet").orElse(null);
	}

	@Override
	public GeoBone getBodyBone() {
		return null;
	}

	@Override
	public GeoBone getRightArmBone() {
		return null;
	}

	@Override
	public GeoBone getLeftArmBone() {
		return null;
	}

	@Override
	public GeoBone getRightLegBone() {
		return null;
	}

	@Override
	public GeoBone getLeftLegBone() {
		return null;
	}

	@Override
	public GeoBone getRightBootBone() {
		return null;
	}

	@Override
	public GeoBone getLeftBootBone() {
		return null;
	}
}
