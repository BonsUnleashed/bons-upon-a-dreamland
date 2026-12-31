package com.github.dragoni7.dreamland.client.model;

import com.github.dragoni7.dreamland.common.entities.mobs.BumbleBeastEntity;
import com.github.dragoni7.dreamland.util.DreamlandLoc;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class BumbleBeastModel extends GeoModel<BumbleBeastEntity> {

	@Override
	public ResourceLocation getAnimationResource(BumbleBeastEntity animatable) {
		return DreamlandLoc.createLoc("animations/bumble_beast.anim.json");
	}

	@Override
	public ResourceLocation getModelResource(BumbleBeastEntity object) {
		return DreamlandLoc.createLoc("geo/bumble_beast.geo.json");
	}

	@Override
	public ResourceLocation getTextureResource(BumbleBeastEntity object) {
		if (object.hasHoney()) {
			return DreamlandLoc.createLoc("textures/entity/bumble_beast_honey.png");
		}
		
		return DreamlandLoc.createLoc("textures/entity/bumble_beast.png");
	}
	
	@Override
	public void setCustomAnimations(BumbleBeastEntity entity, long instanceId, AnimationState<BumbleBeastEntity> animationState) {
		super.setCustomAnimations(entity, instanceId, animationState);
		CoreGeoBone head = this.getAnimationProcessor().getBone("head");
		EntityModelData extraData = animationState.getData(DataTickets.ENTITY_MODEL_DATA);

		if (head != null && extraData != null) {
			head.setRotY((extraData.netHeadYaw()) * ((float) Math.PI / 300F));
		}
	}

}
