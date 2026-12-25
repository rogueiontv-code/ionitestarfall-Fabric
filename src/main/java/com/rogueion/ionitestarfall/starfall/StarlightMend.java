package com.rogueion.ionitestarfall.starfall;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;

import com.rogueion.ionitestarfall.item.ModItems;

/** Full Ionite armor blocks fire and lava, and slowly heals its wearer under the night sky. */
public final class StarlightMend {
	private static final int INTERVAL_TICKS = 60; // 3 seconds
	private static final float HEAL_AMOUNT = 1.0F; // half a heart

	public static void initialize() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				// Refreshed often, so it wears off shortly after a piece is removed.
				if (player.tickCount % 10 == 0 && wearsFullSet(player)) {
					player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 40, 0, true, false, true));
					player.clearFire();
				}

				if (player.tickCount % INTERVAL_TICKS == 0 && canMend(player)) {
					player.heal(HEAL_AMOUNT);
					((ServerLevel) player.level()).sendParticles(ParticleTypes.END_ROD,
							player.getX(), player.getY() + 1.0, player.getZ(), 8, 0.4, 0.6, 0.4, 0.01);
				}
			}
		});
	}

	private static boolean canMend(ServerPlayer player) {
		return player.isAlive()
				&& player.getHealth() < player.getMaxHealth()
				&& player.level().isDarkOutside()
				&& player.level().canSeeSky(player.blockPosition())
				&& wearsFullSet(player);
	}

	private static boolean wearsFullSet(ServerPlayer player) {
		return player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.IONITE_HELMET)
				&& player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.IONITE_CHESTPLATE)
				&& player.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.IONITE_LEGGINGS)
				&& player.getItemBySlot(EquipmentSlot.FEET).is(ModItems.IONITE_BOOTS);
	}

	private StarlightMend() {
	}
}
