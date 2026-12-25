package com.rogueion.ionitestarfall.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class StarfallSentinelRenderState extends LivingEntityRenderState {
	// Runs from 0 to 1 over one swing, and stays at 0 when not attacking.
	public float attackProgress;
}
