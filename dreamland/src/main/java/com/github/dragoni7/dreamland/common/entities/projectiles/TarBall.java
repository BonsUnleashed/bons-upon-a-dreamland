package com.github.dragoni7.dreamland.common.entities.projectiles;

import com.github.dragoni7.dreamland.common.entities.mobs.OozeEntity;
import com.github.dragoni7.dreamland.core.registry.DreamlandEffects;
import com.github.dragoni7.dreamland.core.registry.DreamlandEntities;
import com.github.dragoni7.dreamland.core.registry.DreamlandParticles;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class TarBall extends AbstractHurtingProjectile implements GeoEntity {

	private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.tar_ball.idle");
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	
	private PlayState predicate(AnimationState<TarBall> event) {
		
		event.getController().setAnimation(IDLE);
		return PlayState.CONTINUE;
	}

	public TarBall(EntityType<? extends TarBall> type, Level level) {
		super(type, level);
	}
	
	public TarBall(Level level, LivingEntity entity, double x, double y, double z) {
		super(DreamlandEntities.TAR_BALL.get(), entity, x, y, z, level);
	}
	
	public TarBall(LivingEntity owner, Level level) {
		super(DreamlandEntities.TAR_BALL.get(), level);
	}
	
	protected void onHitEntity(EntityHitResult hitResult) {
	      super.onHitEntity(hitResult);
	      if (!this.level().isClientSide) {
	         Entity entity = hitResult.getEntity();
	         Entity owner = this.getOwner();
	         
	         if (!(entity instanceof OozeEntity)) {
	        	 if (owner instanceof LivingEntity) {
	 	        	entity.hurt(this.damageSources().mobProjectile(this, (LivingEntity) owner), 2.0F);
	 	            this.doEnchantDamageEffects((LivingEntity)owner, entity);
	 	         }
	 	         
	 	         if (entity instanceof LivingEntity) {
	 	        	 ((LivingEntity) entity).addEffect(new MobEffectInstance(DreamlandEffects.TARRED.get(), 40));
	 	         } 
	         }

	      }
	   }
	
	@Override
	protected ParticleOptions getTrailParticle() {
	      return DreamlandParticles.TAR_BUBBLE.get();
	}
	
	@Override
	protected float getInertia() {
	      return 0.95F;
	}
	
	@Override
	protected boolean shouldBurn() {
	      return false;
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		controllers.add(new AnimationController<>(this, "TarBall Controller", 0, this::predicate));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return this.cache;
	}

}
