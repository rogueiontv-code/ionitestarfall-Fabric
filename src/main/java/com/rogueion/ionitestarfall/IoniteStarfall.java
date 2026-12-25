package com.rogueion.ionitestarfall;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import com.rogueion.ionitestarfall.block.ModBlocks;
import com.rogueion.ionitestarfall.item.ModCreativeTab;
import com.rogueion.ionitestarfall.item.ModItems;
import com.rogueion.ionitestarfall.starfall.Starfall;
import com.rogueion.ionitestarfall.starfall.StarlightMend;

public class IoniteStarfall implements ModInitializer {
	public static final String MOD_ID = "ionitestarfall";

	private static final ResourceKey<PlacedFeature> IONITE_ORE =
			ResourceKey.create(Registries.PLACED_FEATURE, id("ionite_ore"));

	@Override
	public void onInitialize() {
		ModBlocks.initialize();
		ModItems.initialize();
		ModCreativeTab.initialize();
		Starfall.initialize();
		StarlightMend.initialize();

		BiomeModifications.addFeature(
				BiomeSelectors.foundInOverworld(),
				GenerationStep.Decoration.UNDERGROUND_ORES,
				IONITE_ORE
		);
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
