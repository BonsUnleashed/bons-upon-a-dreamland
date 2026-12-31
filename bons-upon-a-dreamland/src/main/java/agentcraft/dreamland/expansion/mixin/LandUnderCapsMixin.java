package agentcraft.dreamland.expansion.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import agentcraft.dreamland.expansion.content.creature.CapSpawns;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.NaturalSpawner;

/** Creatures born with new land stand on the ground under a giant mushroom, not on top of it. */
@Mixin(NaturalSpawner.class)
public abstract class LandUnderCapsMixin {

	@Inject(method = "getTopNonCollidingPos", at = @At("RETURN"), cancellable = true)
	private static void dreamlandExpansion$underTheCap(LevelReader level, EntityType<?> type, int x, int z, CallbackInfoReturnable<BlockPos> cir) {
		BlockPos top = cir.getReturnValue(), at = CapSpawns.landing(level, type, top);
		if (at != top) {
			cir.setReturnValue(at);
		}
	}
}
