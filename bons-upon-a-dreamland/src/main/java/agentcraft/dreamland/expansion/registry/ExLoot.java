package agentcraft.dreamland.expansion.registry;

import com.google.common.base.Suppliers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import agentcraft.dreamland.expansion.DreamlandExpansion;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

/** Global loot modifiers: one generic "add an item with a chance" modifier, configured in data/.../loot_modifiers. */
public final class ExLoot {

	public static final DeferredRegister<Codec<? extends IGlobalLootModifier>> MODIFIERS = DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, DreamlandExpansion.MODID);

	public static final RegistryObject<Codec<AddItem>> ADD_ITEM = MODIFIERS.register("add_item", () -> AddItem.CODEC.get());

	public static final class AddItem extends LootModifier {
		public static final Supplier<Codec<AddItem>> CODEC = Suppliers.memoize(() -> RecordCodecBuilder.create(i -> codecStart(i).and(i.group(
				ForgeRegistries.ITEMS.getCodec().fieldOf("item").forGetter(m -> m.item),
				Codec.INT.optionalFieldOf("min", 1).forGetter(m -> m.min),
				Codec.INT.optionalFieldOf("max", 1).forGetter(m -> m.max),
				Codec.FLOAT.optionalFieldOf("chance", 1.0F).forGetter(m -> m.chance))).apply(i, AddItem::new)));

		private final Item item;
		private final int min;
		private final int max;
		private final float chance;

		public AddItem(LootItemCondition[] conditions, Item item, int min, int max, float chance) {
			super(conditions);
			this.item = item;
			this.min = min;
			this.max = Math.max(min, max);
			this.chance = chance;
		}

		@Override
		protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
			if (context.getRandom().nextFloat() < chance) {
				int count = min + (max > min ? context.getRandom().nextInt(max - min + 1) : 0);
				if (count > 0) {
					loot.add(new ItemStack(item, count));
				}
			}
			return loot;
		}

		@Override
		public Codec<? extends IGlobalLootModifier> codec() {
			return CODEC.get();
		}
	}

	private ExLoot() {
	}
}
