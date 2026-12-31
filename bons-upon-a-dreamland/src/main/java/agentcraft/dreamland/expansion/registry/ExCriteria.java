package agentcraft.dreamland.expansion.registry;

import com.google.gson.JsonObject;

import agentcraft.dreamland.expansion.DreamlandExpansion;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.SerializationContext;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.player.Player;

/** One advancement trigger for the expansion's actions (#26): {"trigger":"dreamland_expansion:action","conditions":{"action":"hatch_egg"}}. */
public final class ExCriteria {

	public static final ActionTrigger ACTION = new ActionTrigger();
	private static boolean registered;

	public static void register() {
		if (!registered) {
			CriteriaTriggers.register(ACTION);
			registered = true;
		}
	}

	/** Server side only; does nothing for client players or fake players without advancements. */
	public static void award(Player player, String action) {
		if (player instanceof ServerPlayer server) {
			ACTION.trigger(server, action);
		}
	}

	public static final class ActionTrigger extends SimpleCriterionTrigger<ActionTrigger.Instance> {
		private static final ResourceLocation ID = DreamlandExpansion.id("action");

		@Override
		public ResourceLocation getId() {
			return ID;
		}

		@Override
		protected Instance createInstance(JsonObject json, ContextAwarePredicate player, DeserializationContext context) {
			return new Instance(player, GsonHelper.getAsString(json, "action"));
		}

		public void trigger(ServerPlayer player, String action) {
			this.trigger(player, instance -> instance.action.equals(action));
		}

		public static final class Instance extends AbstractCriterionTriggerInstance {
			private final String action;

			public Instance(ContextAwarePredicate player, String action) {
				super(ID, player);
				this.action = action;
			}

			@Override
			public JsonObject serializeToJson(SerializationContext context) {
				JsonObject json = super.serializeToJson(context);
				json.addProperty("action", action);
				return json;
			}
		}
	}

	private ExCriteria() {
	}
}
