package agentcraft.dreamland.expansion.client;

import javax.annotation.Nullable;

import agentcraft.dreamland.expansion.content.scenery.TelescopeBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraftforge.client.event.ComputeFovModifierEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;

/**
 * Looking through a telescope is looking through a spyglass that somebody else holds: the player counts as scoping
 * (mixin/ScopingMixin), so the round frame, the slow mouse and the hidden hand are the game's own. The zoom it only gives to an item in use, so that is
 * added here. It ends with the key, or when the player walks off, sneaks or is hurt. In VR it does nothing: a headset has no field of view to narrow.
 */
public final class TelescopeView {

	private static @Nullable BlockPos at;

	public static void register(IEventBus forge) {
		TelescopeBlock.look = TelescopeView::look;
		forge.addListener(TelescopeView::tick);
		forge.addListener(TelescopeView::key);
		forge.addListener(EventPriority.LOWEST, TelescopeView::zoom);
	}

	public static boolean looking() {
		return at != null;
	}

	private static void look(BlockPos pos, Direction facing) {
		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null || at != null || player.isShiftKeyDown() || inVr()) {
			return;
		}
		at = pos.immutable();
		player.setYRot(facing.toYRot());
		player.setXRot(-5);
		player.playSound(SoundEvents.SPYGLASS_USE, 1, 1);
	}

	private static void tick(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.START || at == null) {
			return;
		}
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (player == null || mc.level == null) {
			at = null;
		} else if (!mc.options.keyUse.isDown() || mc.screen != null || player.isShiftKeyDown() || player.hurtTime > 0 || !player.isAlive()
				|| player.getEyePosition().distanceToSqr(at.getCenter()) > 9 || !(mc.level.getBlockState(at).getBlock() instanceof TelescopeBlock)) {
			at = null;
			player.playSound(SoundEvents.SPYGLASS_STOP_USING, 1, 1);
		}
	}

	/** While the key is held the game would use whatever comes into view, again and again. */
	private static void key(InputEvent.InteractionKeyMappingTriggered event) {
		if (at != null) {
			event.setCanceled(true);
			event.setSwingHand(false);
		}
	}

	/** The spyglass' own factor (AbstractClientPlayer.getFieldOfViewModifier). */
	private static void zoom(ComputeFovModifierEvent event) {
		if (at != null && event.getPlayer() == Minecraft.getInstance().player && Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
			event.setNewFovModifier(0.1F);
		}
	}

	private static boolean inVr() {
		try {
			return Class.forName("org.vivecraft.client_vr.VRState").getField("VR_RUNNING").getBoolean(null);
		} catch (ReflectiveOperationException | LinkageError none) {
			return false;
		}
	}

	private TelescopeView() {
	}
}
