package agentcraft.dreamland.expansion.client.render;

import agentcraft.dreamland.expansion.DreamlandExpansion;
import agentcraft.dreamland.expansion.entity.shade.ShadeEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/**
 * The Shade: dragoni7's model (dreamland:geo/shade.geo.json) with this mod's finished texture, ember-eye glow mask
 * (shade_glowmask.png, drawn full bright) and animation set.
 */
public class ShadeRenderer extends GeoEntityRenderer<ShadeEntity> {

	public ShadeRenderer(EntityRendererProvider.Context context) {
		super(context, new Model());
		this.shadowRadius = 0.45F;
		this.addRenderLayer(new AutoGlowingGeoLayer<>(this));
	}

	/** The death animation lays the Shade on its side itself; GeckoLib's vanilla-style death roll would add another 90 degrees. */
	@Override
	protected float getDeathMaxRotation(ShadeEntity shade) {
		return 0.0F;
	}

	static final class Model extends GeoModel<ShadeEntity> {
		@Override
		public ResourceLocation getModelResource(ShadeEntity shade) {
			return DreamlandExpansion.id("geo/shade.geo.json");
		}

		@Override
		public ResourceLocation getTextureResource(ShadeEntity shade) {
			return DreamlandExpansion.id("textures/entity/shade.png");
		}

		@Override
		public ResourceLocation getAnimationResource(ShadeEntity shade) {
			return DreamlandExpansion.id("animations/shade.animation.json");
		}

		@Override
		public void setCustomAnimations(ShadeEntity shade, long instanceId, AnimationState<ShadeEntity> state) {
			super.setCustomAnimations(shade, instanceId, state);
			CoreGeoBone head = this.getAnimationProcessor().getBone("head");
			EntityModelData data = state.getData(DataTickets.ENTITY_MODEL_DATA);
			if (head != null && data != null && !shade.isDeadOrDying()) {
				head.setRotY(head.getRotY() + data.netHeadYaw() * ((float) Math.PI / 180F) * 0.6F);
				head.setRotX(head.getRotX() - data.headPitch() * ((float) Math.PI / 180F) * 0.6F);
			}
		}
	}
}
