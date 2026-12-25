package com.rogueion.ionitestarfall.client;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

import com.rogueion.ionitestarfall.IoniteStarfall;
import com.rogueion.ionitestarfall.starfall.StarfallSentinel;

public class StarfallSentinelRenderer
		extends MobRenderer<StarfallSentinel, StarfallSentinelRenderState, StarfallSentinelModel> {
	public static final ModelLayerLocation LAYER =
			new ModelLayerLocation(IoniteStarfall.id("starfall_sentinel"), "main");
	private static final Identifier TEXTURE = IoniteStarfall.id("textures/entity/starfall_sentinel.png");

	public StarfallSentinelRenderer(EntityRendererProvider.Context context) {
		super(context, new StarfallSentinelModel(context.bakeLayer(LAYER)), 0.9F);
	}

	@Override
	public StarfallSentinelRenderState createRenderState() {
		return new StarfallSentinelRenderState();
	}

	@Override
	public void extractRenderState(StarfallSentinel entity, StarfallSentinelRenderState state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		int ticks = entity.getAttackTicks();
		state.attackProgress = ticks > 0
				? (StarfallSentinel.ATTACK_TICKS - ticks + partialTick) / StarfallSentinel.ATTACK_TICKS
				: 0.0F;
	}

	@Override
	public Identifier getTextureLocation(StarfallSentinelRenderState state) {
		return TEXTURE;
	}
}
