package com.rogueion.ionitestarfall.client;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

import com.rogueion.ionitestarfall.IoniteStarfall;
import com.rogueion.ionitestarfall.starfall.StarfallSentinel;

public class StarfallSentinelRenderer
		extends MobRenderer<StarfallSentinel, StarfallSentinelRenderState, StarfallSentinelModel> {
	public static final ModelLayerLocation LAYER =
			new ModelLayerLocation(IoniteStarfall.id("starfall_sentinel"), "main");
	private static final Identifier TEXTURE = IoniteStarfall.id("textures/entity/starfall_sentinel.png");

	private static final Identifier ENRAGED_TEXTURE =
			IoniteStarfall.id("textures/entity/starfall_sentinel_enraged.png");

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
		state.armsRaised = entity.armsRaised();
		state.armsSlammed = entity.armsSlammed();
		int ticks = entity.getAttackTicks();
		state.attackProgress = ticks > 0
				? (StarfallSentinel.ATTACK_TICKS - ticks + partialTick) / StarfallSentinel.ATTACK_TICKS
				: 0.0F;
		state.enraged = entity.isEnraged() && entity.isAlive();

		int rising = entity.getRiseTicks();
		state.riseProgress = rising > 0
				? Math.min(1.0F, (StarfallSentinel.RISE_TICKS - rising + partialTick) / StarfallSentinel.RISE_TICKS)
				: 1.0F;

		// The model plays its own death, so turn off the usual tip-over.
		state.dyingTicks = state.deathTime;
		state.deathTime = 0.0F;
		state.hasRedOverlay = entity.hurtTime > 0;
	}

	@Override
	public Identifier getTextureLocation(StarfallSentinelRenderState state) {
		return state.enraged ? ENRAGED_TEXTURE : TEXTURE;
	}

	@Override
	protected int getBlockLightLevel(StarfallSentinel entity, BlockPos pos) {
		// Fully lit below half health, so it shines in the dark.
		return entity.isEnraged() ? 15 : super.getBlockLightLevel(entity, pos);
	}
}
