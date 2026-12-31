package agentcraft.dreamland.expansion.registry;

import java.util.Arrays;

import agentcraft.dreamland.expansion.DreamlandExpansion;
import agentcraft.dreamland.expansion.content.archaeology.TarBrushableBlockEntity;
import agentcraft.dreamland.expansion.content.cave.AvarishroomBlockEntity;
import agentcraft.dreamland.expansion.content.egg.AncientNestBlockEntity;
import agentcraft.dreamland.expansion.content.wood.ExSigns;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ExBlockEntities {

	public static final DeferredRegister<BlockEntityType<?>> TYPES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, DreamlandExpansion.MODID);

	public static final RegistryObject<BlockEntityType<ExSigns.SignEntity>> SIGN = TYPES.register("sign",
			() -> BlockEntityType.Builder.of(ExSigns.SignEntity::new, blocks(ExBlocks.SIGN, ExBlocks.WALL_SIGN)).build(null));
	public static final RegistryObject<BlockEntityType<ExSigns.HangingSignEntity>> HANGING_SIGN = TYPES.register("hanging_sign",
			() -> BlockEntityType.Builder.of(ExSigns.HangingSignEntity::new, blocks(ExBlocks.HANGING_SIGN, ExBlocks.WALL_HANGING_SIGN)).build(null));
	public static final RegistryObject<BlockEntityType<AncientNestBlockEntity>> ANCIENT_NEST = TYPES.register("ancient_nest",
			() -> BlockEntityType.Builder.of(AncientNestBlockEntity::new, ExBlocks.ANCIENT_NEST.get()).build(null));
	public static final RegistryObject<BlockEntityType<AvarishroomBlockEntity>> AVARISHROOM = TYPES.register("avarishroom",
			() -> BlockEntityType.Builder.of(AvarishroomBlockEntity::new, ExBlocks.AVARISHROOM.get()).build(null));
	public static final RegistryObject<BlockEntityType<TarBrushableBlockEntity>> BRUSHABLE = TYPES.register("brushable",
			() -> BlockEntityType.Builder.of(TarBrushableBlockEntity::new, ExBlocks.SUSPICIOUS_TAR_MUD.get()).build(null));

	@SafeVarargs
	private static Block[] blocks(RegistryObject<Block>[]... groups) {
		return Arrays.stream(groups).flatMap(Arrays::stream).map(RegistryObject::get).toArray(Block[]::new);
	}

	private ExBlockEntities() {
	}
}
