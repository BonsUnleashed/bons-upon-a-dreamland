package com.github.dragoni7.dreamland.client.model;

import com.github.dragoni7.dreamland.common.entities.mobs.OpalShellEntity;
import com.github.dragoni7.dreamland.util.DreamlandLoc;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class OpalShellModel extends GeoModel<OpalShellEntity> {

	@Override
	public ResourceLocation getAnimationResource(OpalShellEntity animatable) {
		return DreamlandLoc.createLoc("animations/opal_shell.anim.json");
	}

	@Override
	public ResourceLocation getModelResource(OpalShellEntity object) {
		
		if (object.isBaby()) {
			return DreamlandLoc.createLoc("geo/opal_shell_baby.geo.json");
		}
		return DreamlandLoc.createLoc("geo/opal_shell.geo.json");
	}

	@Override
	public ResourceLocation getTextureResource(OpalShellEntity object) {
		
		switch (object.getOpalAmount()) {
			case 0: {
				return DreamlandLoc.createLoc("textures/entity/opal_shell_0.png");
			}
			case 1: {
				return DreamlandLoc.createLoc("textures/entity/opal_shell_1.png");
			}
			case 2: {
				return DreamlandLoc.createLoc("textures/entity/opal_shell_2.png");
			}
			case 3: {
				return DreamlandLoc.createLoc("textures/entity/opal_shell_3.png");
			}
			case 4: {
				return DreamlandLoc.createLoc("textures/entity/opal_shell_4.png");
			}
			default: {
				return DreamlandLoc.createLoc("textures/entity/opal_shell_0.png");
			}
		}
	}
	
	@Override
	public void setCustomAnimations(OpalShellEntity entity, long instanceId, AnimationState<OpalShellEntity> animationState) {
		super.setCustomAnimations(entity, instanceId, animationState);
		CoreGeoBone head = this.getAnimationProcessor().getBone("head");
		EntityModelData extraData = animationState.getData(DataTickets.ENTITY_MODEL_DATA);

		if (head != null && extraData != null) {
			head.setRotY((extraData.netHeadYaw()) * ((float) Math.PI / 360F));
		}
	}

}
