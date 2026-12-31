package com.github.dragoni7.dreamland.common.blocks.tiles;

import com.github.dragoni7.dreamland.core.registry.DreamlandTiles;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class AncientEggTile extends BlockEntity implements GeoBlockEntity {

	private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.ancient_egg.idle");
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

	private PlayState predicate(AnimationState<AncientEggTile> event) {
		event.getController().setAnimation(IDLE);
		return PlayState.CONTINUE;
	}

	public AncientEggTile(BlockPos pos, BlockState state) {
		super(DreamlandTiles.ANCIENT_EGG.get(), pos, state);
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		controllers.add(new AnimationController<>(this, "AncientEggController", 0, this::predicate));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return this.cache;
	}
}
