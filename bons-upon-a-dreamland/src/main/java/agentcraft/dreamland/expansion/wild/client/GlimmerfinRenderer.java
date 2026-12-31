package agentcraft.dreamland.expansion.wild.client;

import agentcraft.dreamland.expansion.DreamlandExpansion;
import agentcraft.dreamland.expansion.registry.ExRealms;
import agentcraft.dreamland.expansion.wild.Glimmerfin;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.TropicalFishModelA;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Vanilla's small tropical fish with our skins; the stripe glows. */
public class GlimmerfinRenderer extends MobRenderer<Glimmerfin, TropicalFishModelA<Glimmerfin>> {

	/** Height of the body's middle in the model, in blocks. */
	private static final float MIDDLE = 22 / 16F;
	private static final ResourceLocation[] SKIN = new ResourceLocation[3], GLOW = new ResourceLocation[3];
	static {
		for (int i = 0; i < 3; i++) {
			SKIN[i] = DreamlandExpansion.id("textures/entity/glimmerfin_" + ExRealms.CORALS[i] + ".png");
			GLOW[i] = DreamlandExpansion.id("textures/entity/glimmerfin_" + ExRealms.CORALS[i] + "_glow.png");
		}
	}

	public GlimmerfinRenderer(EntityRendererProvider.Context context) {
		super(context, new TropicalFishModelA<>(context.bakeLayer(ModelLayers.TROPICAL_FISH_SMALL)), 0.13F);
		addLayer(new RenderLayer<>(this) {
			@Override
			public void render(PoseStack pose, MultiBufferSource buffers, int light, Glimmerfin fish, float swing, float amount, float partial, float age, float yaw, float pitch) {
				if (!fish.isInvisible()) {
					// A hair larger than the fish: in the very same planes the skin shows through the stripe in lines under a shader.
					pose.pushPose();
					pose.translate(0.0F, MIDDLE, 0.0F);
					pose.scale(1.04F, 1.04F, 1.04F);
					pose.translate(0.0F, -MIDDLE, 0.0F);
					getParentModel().renderToBuffer(pose, buffers.getBuffer(RenderType.eyes(GLOW[fish.colour()])), 0xF00000, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
					pose.popPose();
				}
			}
		});
	}

	@Override
	public ResourceLocation getTextureLocation(Glimmerfin fish) {
		return SKIN[fish.colour()];
	}

	/** The stripe lights the fish it runs along (vanilla's glow squid does the same); by the dark water round it alone it would be a black shape. As bright as the coral. */
	@Override
	protected int getBlockLightLevel(Glimmerfin fish, BlockPos pos) {
		return Math.max(11, super.getBlockLightLevel(fish, pos));
	}

	/** Shaders colour by daylight: with none of it the palest belly comes out brown. */
	@Override
	protected int getSkyLightLevel(Glimmerfin fish, BlockPos pos) {
		return Math.max(11, super.getSkyLightLevel(fish, pos));
	}

	@Override
	protected void setupRotations(Glimmerfin fish, PoseStack pose, float age, float yaw, float partial) {
		super.setupRotations(fish, pose, age, yaw, partial);
		pose.mulPose(Axis.YP.rotationDegrees(4.3F * Mth.sin(0.6F * age)));
		if (!fish.isInWater()) {
			pose.translate(0.2F, 0.1F, 0.0F);
			pose.mulPose(Axis.ZP.rotationDegrees(90.0F));
		}
	}
}
