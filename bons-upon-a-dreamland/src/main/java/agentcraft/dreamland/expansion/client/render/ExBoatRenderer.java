package agentcraft.dreamland.expansion.client.render;

import org.joml.Quaternionf;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.datafixers.util.Pair;
import com.mojang.math.Axis;

import agentcraft.dreamland.expansion.DreamlandExpansion;
import agentcraft.dreamland.expansion.content.wood.ExBoat;
import agentcraft.dreamland.expansion.content.wood.ExChestBoat;
import agentcraft.dreamland.expansion.registry.ExBlocks;
import net.minecraft.client.model.BoatModel;
import net.minecraft.client.model.ChestBoatModel;
import net.minecraft.client.model.ListModel;
import net.minecraft.client.model.WaterPatchModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.Boat;

/** BoatRenderer's drawing, with the model and texture chosen by the Dreamland wood of the boat. */
public class ExBoatRenderer extends EntityRenderer<Boat> {

	private final Pair<ResourceLocation, ListModel<Boat>>[] models;

	@SuppressWarnings("unchecked")
	public ExBoatRenderer(EntityRendererProvider.Context context, boolean chest) {
		super(context);
		this.shadowRadius = 0.8F;
		this.models = new Pair[ExBlocks.WOOD_NAMES.length];
		for (int i = 0; i < models.length; i++) {
			ResourceLocation texture = DreamlandExpansion.id("textures/entity/" + (chest ? "chest_boat/" : "boat/") + ExBlocks.WOOD_NAMES[i] + ".png");
			ListModel<Boat> model = chest ? new ChestBoatModel(context.bakeLayer(layer(i, true))) : new BoatModel(context.bakeLayer(layer(i, false)));
			models[i] = Pair.of(texture, model);
		}
	}

	public static ModelLayerLocation layer(int wood, boolean chest) {
		return new ModelLayerLocation(DreamlandExpansion.id((chest ? "chest_boat/" : "boat/") + ExBlocks.WOOD_NAMES[wood]), "main");
	}

	private static int wood(Boat boat) {
		if (boat instanceof ExBoat b) {
			return b.getWood();
		}
		if (boat instanceof ExChestBoat b) {
			return b.getWood();
		}
		return 0;
	}

	@Override
	public void render(Boat boat, float yaw, float partialTicks, PoseStack pose, MultiBufferSource buffers, int light) {
		pose.pushPose();
		pose.translate(0.0F, 0.375F, 0.0F);
		pose.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
		float hurt = (float) boat.getHurtTime() - partialTicks;
		float damage = Math.max(0.0F, boat.getDamage() - partialTicks);
		if (hurt > 0.0F) {
			pose.mulPose(Axis.XP.rotationDegrees(Mth.sin(hurt) * hurt * damage / 10.0F * (float) boat.getHurtDir()));
		}
		float bubble = boat.getBubbleAngle(partialTicks);
		if (!Mth.equal(bubble, 0.0F)) {
			pose.mulPose(new Quaternionf().setAngleAxis(bubble * ((float) Math.PI / 180F), 1.0F, 0.0F, 1.0F));
		}
		Pair<ResourceLocation, ListModel<Boat>> pair = models[wood(boat)];
		ListModel<Boat> model = pair.getSecond();
		pose.scale(-1.0F, -1.0F, 1.0F);
		pose.mulPose(Axis.YP.rotationDegrees(90.0F));
		model.setupAnim(boat, partialTicks, 0.0F, -0.1F, 0.0F, 0.0F);
		VertexConsumer consumer = buffers.getBuffer(model.renderType(pair.getFirst()));
		model.renderToBuffer(pose, consumer, light, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
		if (!boat.isUnderWater() && model instanceof WaterPatchModel patch) {
			patch.waterPatch().render(pose, buffers.getBuffer(RenderType.waterMask()), light, OverlayTexture.NO_OVERLAY);
		}
		pose.popPose();
		super.render(boat, yaw, partialTicks, pose, buffers, light);
	}

	@Override
	public ResourceLocation getTextureLocation(Boat boat) {
		return models[wood(boat)].getFirst();
	}
}
