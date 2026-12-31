package com.github.dragoni7.dreamland.client.render;

import com.github.dragoni7.dreamland.client.model.NecratheneArmorModel;
import com.github.dragoni7.dreamland.common.items.NecratheneArmorItem;

import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class NecratheneArmorRenderer extends GeoArmorRenderer<NecratheneArmorItem> {

	public NecratheneArmorRenderer() {
		super(new NecratheneArmorModel());
	}

	// Bone names of the 1.19 model, including its crossed leg/boot assignment.
	@Override
	public GeoBone getHeadBone() {
		return this.model.getBone("helmet").orElse(null);
	}

	@Override
	public GeoBone getBodyBone() {
		return this.model.getBone("chestplate").orElse(null);
	}

	@Override
	public GeoBone getRightArmBone() {
		return this.model.getBone("rightArmArmor").orElse(null);
	}

	@Override
	public GeoBone getLeftArmBone() {
		return this.model.getBone("leftArmArmor").orElse(null);
	}

	@Override
	public GeoBone getRightLegBone() {
		return this.model.getBone("leftLegArmor").orElse(null);
	}

	@Override
	public GeoBone getLeftLegBone() {
		return this.model.getBone("rightLegArmor").orElse(null);
	}

	@Override
	public GeoBone getRightBootBone() {
		return this.model.getBone("leftBootArmor").orElse(null);
	}

	@Override
	public GeoBone getLeftBootBone() {
		return this.model.getBone("rightBootArmor").orElse(null);
	}
}
