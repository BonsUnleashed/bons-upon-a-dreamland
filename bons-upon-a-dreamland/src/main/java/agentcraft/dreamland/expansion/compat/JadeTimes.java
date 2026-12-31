package agentcraft.dreamland.expansion.compat;

import agentcraft.dreamland.expansion.DreamlandExpansion;
import agentcraft.dreamland.expansion.wild.WildAnimal;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.theme.IThemeHelper;

/**
 * What Jade tells about Minecraft's own animals, for ours: how long a young one still grows, how long a pair rests after
 * one; and when a Moldmane has its puffs or a Pearlmaw its pearl again. Jade finds this class itself; without Jade
 * nobody loads it.
 */
@WailaPlugin
public final class JadeTimes implements IWailaPlugin {

	@Override
	public void register(IWailaCommonRegistration registration) {
		registration.registerEntityDataProvider(Times.INSTANCE, WildAnimal.class);
	}

	@Override
	public void registerClient(IWailaClientRegistration registration) {
		registration.registerEntityComponent(Times.INSTANCE, WildAnimal.class);
	}

	private enum Times implements IEntityComponentProvider, IServerDataProvider<EntityAccessor> {
		INSTANCE;

		private static final String[][] LINES = { { "DlxGrowing", "jade.mobgrowth.time" }, { "DlxResting", "jade.mobbreeding.time" }, { "DlxRegrowing", "jade.dreamland_expansion.regrowing" } };

		@Override
		public void appendServerData(CompoundTag data, EntityAccessor accessor) {
			if (accessor.getEntity() instanceof WildAnimal a) {
				int[] ticks = { -a.age(), a.age(), a.regrowing() };
				for (int i = 0; i < ticks.length; i++) {
					if (ticks[i] > 0) {
						data.putInt(LINES[i][0], ticks[i]);
					}
				}
			}
		}

		@Override
		public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
			for (String[] line : LINES) {
				int ticks = accessor.getServerData().getInt(line[0]);
				if (ticks > 0) {
					tooltip.add(Component.translatable(line[1], IThemeHelper.get().seconds(ticks)));
				}
			}
		}

		@Override
		public ResourceLocation getUid() {
			return DreamlandExpansion.id("times");
		}
	}
}
