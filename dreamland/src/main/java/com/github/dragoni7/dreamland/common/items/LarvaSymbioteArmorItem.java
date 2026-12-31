package com.github.dragoni7.dreamland.common.items;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import com.github.dragoni7.dreamland.client.render.LarvaSymbioteRenderer;
import com.github.dragoni7.dreamland.core.registry.DreamlandItems;
import com.github.dragoni7.dreamland.core.registry.DreamlandSoundEvents;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import software.bernie.geckolib.util.GeckoLibUtil;

public class LarvaSymbioteArmorItem extends ArmorItem implements GeoItem {
	
	private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.larva_symbiote.idle");
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	
	public LarvaSymbioteArmorItem(ArmorMaterial materialIn, ArmorItem.Type type, Properties builder) {
		super(materialIn, type, builder);
	}
	
	@Override
	public void initializeClient(Consumer<IClientItemExtensions> consumer) {
		consumer.accept(new IClientItemExtensions() {
			private GeoArmorRenderer<?> renderer;
			
			@Override
			public HumanoidModel<?> getHumanoidArmorModel(LivingEntity livingEntity, ItemStack itemStack, EquipmentSlot equipmentSlot, HumanoidModel<?> original) {
				if (this.renderer == null) {
					this.renderer = new LarvaSymbioteRenderer();
				}
				
				this.renderer.prepForRender(livingEntity, itemStack, equipmentSlot, original);
				return this.renderer;
			}
		});
	}
	
	// The GeckoLib model draws with its own texture. Give vanilla's armor layer that texture too, instead of a
	// minecraft:textures/models/armor/<material>_layer_N.png that does not exist (it logged a warning per layer).
	@Override
	public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
		return "dreamland:textures/model/armor/larva_symbiote.png";
	}
	
	private PlayState predicate(AnimationState<LarvaSymbioteArmorItem> event) {
		Entity entity = event.getData(DataTickets.ENTITY);
		
		event.getController().setAnimation(IDLE);
		
		if (entity instanceof ArmorStand) {
			return PlayState.CONTINUE;
		}
		
		if (!(entity instanceof LivingEntity livingEntity)) {
			return PlayState.STOP;
		}
		
		List<Item> armorList = new ArrayList<>(4);
		
		for (EquipmentSlot slot : EquipmentSlot.values()) {
			if (slot.getType() == EquipmentSlot.Type.ARMOR) {
				if (livingEntity.getItemBySlot(slot) != null) {
					armorList.add(livingEntity.getItemBySlot(slot).getItem());
				}
			}
		}
		
		boolean isWearing = armorList.contains(DreamlandItems.LARVA_HELMET.get());
		return isWearing ? PlayState.CONTINUE : PlayState.STOP;
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		controllers.add(new AnimationController<>(this, "LarvaSymbioteController", 20, this::predicate));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return this.cache;
	}
	
	@Override
	public SoundEvent getEquipSound() {
	   return DreamlandSoundEvents.LARVA_HIT.get();
	}
}
