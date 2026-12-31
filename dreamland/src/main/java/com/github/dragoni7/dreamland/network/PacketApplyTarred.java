package com.github.dragoni7.dreamland.network;

import java.util.function.Supplier;

import com.github.dragoni7.dreamland.core.registry.DreamlandEffects;
import com.github.dragoni7.dreamland.core.registry.DreamlandFluids;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.network.NetworkEvent;

public class PacketApplyTarred {

	private int entity;
	
	public PacketApplyTarred(FriendlyByteBuf buf) {
		entity = buf.readInt();
	}
	
	public PacketApplyTarred(int entity) {
		this.entity = entity;
	}
	
	public void toBytes(FriendlyByteBuf buf) {
		buf.writeInt(entity);
	}
	
	public boolean handle(Supplier<NetworkEvent.Context> context) {
		context.get().enqueueWork(() -> {
			if (context.get().getDirection().getReceptionSide().isServer()) {
				Entity target = context.get().getSender().serverLevel().getEntity(entity);
				// Port hardening: only tar entities that really are in tar (the client asks, the server checks).
				if(target instanceof LivingEntity && target.isInFluidType(DreamlandFluids.TAR_FLUID_TYPE.get())) {
					((LivingEntity) target).addEffect(new MobEffectInstance(DreamlandEffects.TARRED.get(), 600));
				}
			}
		});
		
		return true;
	}
}
