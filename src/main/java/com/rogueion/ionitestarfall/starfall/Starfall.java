package com.rogueion.ionitestarfall.starfall;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.GenerationStep;

import com.rogueion.ionitestarfall.IoniteStarfall;
import com.rogueion.ionitestarfall.block.ModBlocks;

public final class Starfall {
	private static final ResourceKey<EntityType<?>> SENTINEL_KEY =
			ResourceKey.create(Registries.ENTITY_TYPE, IoniteStarfall.id("starfall_sentinel"));

	public static final EntityType<StarfallSentinel> SENTINEL = Registry.register(
			BuiltInRegistries.ENTITY_TYPE, SENTINEL_KEY,
			EntityType.Builder.<StarfallSentinel>of(StarfallSentinel::new, MobCategory.MONSTER)
					.sized(1.3F, 2.5F)
					.fireImmune()
					.notInPeaceful()
					.build(SENTINEL_KEY));

	public static void initialize() {
		FabricDefaultAttributeRegistry.register(SENTINEL, StarfallSentinel.createAttributes());

		Registry.register(BuiltInRegistries.FEATURE_TYPE, IoniteStarfall.id("meteor_crater"),
				MeteorCraterFeature.CODEC);

		BiomeModifications.addFeature(
				BiomeSelectors.foundInOverworld(),
				GenerationStep.Decoration.TOP_LAYER_MODIFICATION,
				ResourceKey.create(Registries.PLACED_FEATURE, IoniteStarfall.id("meteor_crater")));

		PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
			if (level instanceof ServerLevel serverLevel && state.is(ModBlocks.METEOR_CORE)) {
				CraterSites.claim(serverLevel, pos);
				wakeGuardian(level, player, pos);
			}
		});
	}

	private static void wakeGuardian(Level level, Player player, BlockPos pos) {
		StarfallSentinel sentinel = SENTINEL.create(level, EntitySpawnReason.TRIGGERED);

		if (sentinel == null) {
			return;
		}

		sentinel.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
		sentinel.startRising();
		level.addFreshEntity(sentinel);
		level.playSound(null, pos, SoundEvents.WARDEN_EMERGE, SoundSource.HOSTILE, 1.0F, 1.0F);
		player.sendSystemMessage(Component.translatable("message.ionitestarfall.guardian_wakes"));
	}

	private Starfall() {
	}
}
