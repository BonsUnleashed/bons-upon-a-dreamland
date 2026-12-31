package agentcraft.dreamland.expansion.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import agentcraft.dreamland.expansion.world.AvoidStructures;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.GeodeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.GeodeConfiguration;

/** Geodes of any mod leave out the spots where they would cut into a place of ours. */
@Mixin(GeodeFeature.class)
public abstract class GeodeFeatureMixin {

	@Inject(method = "place", at = @At("HEAD"), cancellable = true)
	private void dreamlandExpansion$notThroughOurWalls(FeaturePlaceContext<GeodeConfiguration> context, CallbackInfoReturnable<Boolean> cir) {
		if (AvoidStructures.cutsIntoOurs(context.level(), context.origin())) {
			cir.setReturnValue(false);
		}
	}
}
