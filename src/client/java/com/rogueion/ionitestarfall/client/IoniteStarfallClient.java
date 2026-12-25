package com.rogueion.ionitestarfall.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRenderers;

import com.rogueion.ionitestarfall.starfall.Starfall;

public class IoniteStarfallClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ModelLayerRegistry.registerModelLayer(StarfallSentinelRenderer.LAYER, StarfallSentinelModel::createLayer);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, Starfall.SENTINEL,
				StarfallSentinelRenderer::new);
	}
}
