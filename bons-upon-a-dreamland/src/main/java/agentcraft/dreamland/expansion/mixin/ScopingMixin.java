package agentcraft.dreamland.expansion.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import agentcraft.dreamland.expansion.client.TelescopeView;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;

/** Client only: whoever looks through a telescope counts as looking through a spyglass. */
@Mixin(Player.class)
public abstract class ScopingMixin {

	@Inject(method = "isScoping", at = @At("HEAD"), cancellable = true)
	private void dreamlandExpansion$telescope(CallbackInfoReturnable<Boolean> cir) {
		if (TelescopeView.looking() && (Object) this instanceof LocalPlayer) {
			cir.setReturnValue(true);
		}
	}
}
