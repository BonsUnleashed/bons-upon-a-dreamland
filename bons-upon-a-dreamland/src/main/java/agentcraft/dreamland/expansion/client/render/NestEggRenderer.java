package agentcraft.dreamland.expansion.client.render;

import com.mojang.blaze3d.vertex.PoseStack;

import agentcraft.dreamland.expansion.DreamlandExpansion;
import agentcraft.dreamland.expansion.content.egg.AncientNestBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

/**
 * The Ancient Egg in its nest: dragoni7's own egg model and texture, with this mod's rest/warm/hatching animations,
 * sitting three pixels up in the nest. Nothing is drawn while the nest is empty.
 */
public class NestEggRenderer implements BlockEntityRenderer<AncientNestBlockEntity> {

	private final GeoBlockRenderer<AncientNestBlockEntity> egg = new GeoBlockRenderer<>(new GeoModel<>() {
		@Override
		public ResourceLocation getModelResource(AncientNestBlockEntity animatable) {
			return new ResourceLocation("dreamland", "geo/ancient_egg.geo.json");
		}

		@Override
		public ResourceLocation getTextureResource(AncientNestBlockEntity animatable) {
			return new ResourceLocation("dreamland", "textures/block/ancient_egg.png");
		}

		@Override
		public ResourceLocation getAnimationResource(AncientNestBlockEntity animatable) {
			return DreamlandExpansion.id("animations/ancient_nest_egg.animation.json");
		}
	});

	@Override
	public void render(AncientNestBlockEntity nest, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
		if (!nest.hasEgg()) {
			return;
		}
		pose.pushPose();
		pose.translate(0.09F, 3.0F / 16.0F, 0.09F);
		pose.scale(0.82F, 0.82F, 0.82F);
		egg.render(nest, partialTick, pose, buffers, light, overlay);
		pose.popPose();
	}
}
