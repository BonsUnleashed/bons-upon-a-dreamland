package agentcraft.dreamland.expansion.content.cave;

import java.util.List;

import agentcraft.dreamland.expansion.registry.ExBlockEntities;
import agentcraft.dreamland.expansion.registry.ExItems;
import agentcraft.dreamland.expansion.registry.ExSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class AvarishroomBlockEntity extends BlockEntity {

	private static final TagKey<net.minecraft.world.item.Item> NUGGETS = ItemTags.create(new ResourceLocation("forge", "nuggets/gold"));
	private static final TagKey<net.minecraft.world.item.Item> INGOTS = ItemTags.create(new ResourceLocation("forge", "ingots/gold"));
	private static final TagKey<net.minecraft.world.item.Item> RAW = ItemTags.create(new ResourceLocation("forge", "raw_materials/gold"));
	private static final TagKey<net.minecraft.world.item.Item> BLOCKS = ItemTags.create(new ResourceLocation("forge", "storage_blocks/gold"));
	private static final TagKey<net.minecraft.world.item.Item> RAW_BLOCKS = ItemTags.create(new ResourceLocation("forge", "storage_blocks/raw_gold"));
	/** Gold (in nuggets) needed to grow from each age to the next; at age 3 the same amount fruits a truffle. */
	private static final int[] THRESHOLD = { 9, 18, 27, 81 };
	private static final double PULL_RANGE = 5.0D;

	private int gold;

	public AvarishroomBlockEntity(BlockPos pos, BlockState state) {
		super(ExBlockEntities.AVARISHROOM.get(), pos, state);
	}

	/** Gold value of one item of the stack, in nuggets; 0 when the mushroom does not eat it. */
	public static int goldValue(ItemStack stack) {
		if (stack.isEmpty()) {
			return 0;
		}
		if (stack.is(Items.GOLD_NUGGET) || stack.is(NUGGETS)) {
			return 1;
		}
		if (stack.is(Items.GOLD_INGOT) || stack.is(Items.RAW_GOLD) || stack.is(INGOTS) || stack.is(RAW)) {
			return 9;
		}
		if (stack.is(Items.GOLD_BLOCK) || stack.is(Items.RAW_GOLD_BLOCK) || stack.is(BLOCKS) || stack.is(RAW_BLOCKS)) {
			return 81;
		}
		return 0;
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, AvarishroomBlockEntity mushroom) {
		if ((level.getGameTime() + pos.asLong()) % 10 != 0) {
			return;
		}
		Vec3 center = Vec3.atBottomCenterOf(pos).add(0, 0.3, 0);
		List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(PULL_RANGE), e -> e.isAlive() && goldValue(e.getItem()) > 0);
		for (ItemEntity item : items) {
			Vec3 to = center.subtract(item.position());
			if (to.lengthSqr() < 0.8D) {
				ItemStack stack = item.getItem();
				mushroom.feed(goldValue(stack) * stack.getCount(), stack.copyWithCount(1));
				item.discard();
			} else {
				item.setDeltaMovement(item.getDeltaMovement().scale(0.5D).add(to.normalize().scale(0.18D)));
				item.hasImpulse = true;
			}
		}
	}

	public void feed(int value, ItemStack shown) {
		if (!(level instanceof ServerLevel server)) {
			return;
		}
		gold += value;
		BlockState state = getBlockState();
		int age = state.getValue(AvarishroomBlock.AGE);
		server.playSound(null, worldPosition, ExSounds.AVARISHROOM_FEED.get(), SoundSource.BLOCKS, 0.8F, 0.8F + server.random.nextFloat() * 0.3F);
		server.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, shown), worldPosition.getX() + 0.5, worldPosition.getY() + 0.6, worldPosition.getZ() + 0.5,
				6, 0.15, 0.15, 0.15, 0.05);
		while (gold >= THRESHOLD[age]) {
			gold -= THRESHOLD[age];
			if (age < 3) {
				age++;
				server.setBlock(worldPosition, state.setValue(AvarishroomBlock.AGE, age), 3);
				state = server.getBlockState(worldPosition);
			} else {
				int truffles = 1 + server.random.nextInt(2);
				Block.popResource(server, worldPosition.above(), new ItemStack(ExItems.AVARICE_TRUFFLE.get(), truffles));
				server.playSound(null, worldPosition, ExSounds.AVARISHROOM_FRUIT.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
				server.sendParticles(ParticleTypes.HAPPY_VILLAGER, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0, worldPosition.getZ() + 0.5, 10, 0.4, 0.3, 0.4, 0.02);
				age = 1;
				server.setBlock(worldPosition, state.setValue(AvarishroomBlock.AGE, age), 3);
				state = server.getBlockState(worldPosition);
				if (!(state.getBlock() instanceof AvarishroomBlock)) {
					break;
				}
			}
		}
		setChanged();
	}

	@Override
	protected void saveAdditional(CompoundTag tag) {
		super.saveAdditional(tag);
		tag.putInt("Gold", gold);
	}

	@Override
	public void load(CompoundTag tag) {
		super.load(tag);
		gold = tag.getInt("Gold");
	}
}
