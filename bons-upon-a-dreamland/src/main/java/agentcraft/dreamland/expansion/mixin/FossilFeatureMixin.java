package agentcraft.dreamland.expansion.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import agentcraft.dreamland.expansion.world.AvoidStructures;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

/** The same for the fossils and petrified trees of Unusual Prehistory, when it is there (m_142674_ is Feature.place in the released game). */
@Pseudo
@Mixin(targets = "com.barlinc.unusual_prehistory.worldgen.feature.StructureFeature", remap = false)
public abstract class FossilFeatureMixin {

	@Inject(method = "m_142674_", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
	private void dreamlandExpansion$notThroughOurWalls(FeaturePlaceContext<?> context, CallbackInfoReturnable<Boolean> cir) {
		if (AvoidStructures.cutsIntoOurs(context.level(), context.origin())) {
			cir.setReturnValue(false);
		}
	}
}
