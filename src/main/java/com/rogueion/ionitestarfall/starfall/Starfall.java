package com.rogueion.ionitestarfall.starfall;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.GenerationStep;

import com.rogueion.ionitestarfall.IoniteStarfall;
import com.rogueion.ionitestarfall.block.ModBlocks;

public final class Starfall {
	public static void initialize() {
		Registry.register(BuiltInRegistries.FEATURE_TYPE, IoniteStarfall.id("meteor_crater"),
				MeteorCraterFeature.CODEC);

		BiomeModifications.addFeature(
				BiomeSelectors.foundInOverworld(),
				GenerationStep.Decoration.TOP_LAYER_MODIFICATION,
				ResourceKey.create(Registries.PLACED_FEATURE, IoniteStarfall.id("meteor_crater")));

		PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
			if (!level.isClientSide() && state.is(ModBlocks.METEOR_CORE)) {
				wakeGuardian(level, player, pos);
			}
		});
	}

	// Placeholder: spawn the guardian here once the mob is ready.
	private static void wakeGuardian(Level level, Player player, BlockPos pos) {
		level.playSound(null, pos, SoundEvents.WARDEN_EMERGE, SoundSource.HOSTILE, 1.0F, 1.0F);
		player.sendSystemMessage(Component.translatable("message.ionitestarfall.guardian_wakes"));
	}

	private Starfall() {
	}
}
