package agentcraft.dreamland.expansion.wild;

import javax.annotation.Nullable;

import agentcraft.dreamland.expansion.ExConfig;
import agentcraft.dreamland.expansion.registry.ExItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.animal.AbstractSchoolingFish;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

/** The small fish of the Lucid Reef: schools of one colour, a stripe of light along the side. Behaves like vanilla's schooling fish; a bucket keeps its colour. */
public class Glimmerfin extends AbstractSchoolingFish {

	private static final EntityDataAccessor<Integer> COLOUR = SynchedEntityData.defineId(Glimmerfin.class, EntityDataSerializers.INT);

	public Glimmerfin(EntityType<? extends Glimmerfin> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder attributes() {
		return AbstractFish.createAttributes().add(Attributes.MAX_HEALTH, 3);
	}

	/** Any depth of the reef: vanilla's rule for fish ends 13 blocks under the surface. */
	public static boolean spawnRule(EntityType<? extends WaterAnimal> type, ServerLevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
		return (reason != MobSpawnType.NATURAL && reason != MobSpawnType.CHUNK_GENERATION || ExConfig.creature("glimmerfin"))
				&& level.getFluidState(pos).is(net.minecraft.tags.FluidTags.WATER) && level.getFluidState(pos.above()).is(net.minecraft.tags.FluidTags.WATER) && pos.getY() < level.getSeaLevel() - 1;
	}

	/** 0 rose, 1 teal, 2 gold. */
	public int colour() {
		return entityData.get(COLOUR);
	}

	private void colour(int c) {
		entityData.set(COLOUR, Mth.clamp(c, 0, 2));
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		entityData.define(COLOUR, 0);
	}

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		tag.putInt("Colour", colour());
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		colour(tag.getInt("Colour"));
	}

	@Override
	public void saveToBucketTag(ItemStack bucket) {
		super.saveToBucketTag(bucket);
		bucket.getOrCreateTag().putInt("Colour", colour());
	}

	private static final class School extends SchoolSpawnGroupData {
		final int colour;

		School(Glimmerfin first, int colour) {
			super(first);
			this.colour = colour;
		}
	}

	@Override
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData data, @Nullable CompoundTag tag) {
		super.finalizeSpawn(level, difficulty, reason, data, tag);
		if (reason == MobSpawnType.BUCKET && tag != null && tag.contains("Colour")) {
			colour(tag.getInt("Colour"));
			return data;
		}
		School school = data instanceof School s ? s : new School(this, random.nextInt(3));
		colour(school.colour);
		return school;
	}

	@Override
	public int getMaxSchoolSize() {
		return 9;
	}

	@Override
	public ItemStack getBucketItemStack() {
		return new ItemStack(ExItems.GLIMMERFIN_BUCKET.get());
	}

	@Override
	protected SoundEvent getFlopSound() {
		return SoundEvents.TROPICAL_FISH_FLOP;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.TROPICAL_FISH_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.TROPICAL_FISH_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.TROPICAL_FISH_DEATH;
	}
}
