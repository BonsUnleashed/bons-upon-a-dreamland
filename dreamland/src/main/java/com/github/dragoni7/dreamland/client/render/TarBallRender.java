package com.github.dragoni7.dreamland.client.render;

import com.github.dragoni7.dreamland.client.model.TarBallModel;
import com.github.dragoni7.dreamland.common.entities.projectiles.TarBall;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

// GeckoLib 4 dropped GeoProjectilesRenderer; this keeps its yaw/pitch alignment.
public class TarBallRender extends GeoEntityRenderer<TarBall> {

	public TarBallRender(Context renderManager) {
		super(renderManager, new TarBallModel());
	}

	@Override
	protected void applyRotations(TarBall animatable, PoseStack poseStack, float ageInTicks, float rotationYaw, float partialTick) {
		poseStack.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partialTick, animatable.yRotO, animatable.getYRot()) - 90.0F));
		poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(partialTick, animatable.xRotO, animatable.getXRot())));
	}

	@Override
	public RenderType getRenderType(TarBall animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
		return RenderType.entityTranslucent(texture);
	}
}
