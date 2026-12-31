package agentcraft.dreamland.expansion.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import agentcraft.dreamland.expansion.registry.ExPots;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.DecoratedPotPatterns;

/** Maps the three Dreamland sherds to their pot patterns; 1.20.1 keeps that map immutable and has no Forge hook. */
@Mixin(DecoratedPotPatterns.class)
public abstract class DecoratedPotPatternsMixin {

	@Inject(method = "getResourceKey", at = @At("HEAD"), cancellable = true)
	private static void dreamlandExpansion$sherds(Item item, CallbackInfoReturnable<ResourceKey<String>> cir) {
		ResourceKey<String> key = ExPots.patternFor(item);
		if (key != null) {
			cir.setReturnValue(key);
		}
	}
}
