package com.rogueion.ionitestarfall.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class StarfallSentinelRenderState extends LivingEntityRenderState {
	// Runs from 0 to 1 over one swing, and stays at 0 when not attacking.
	public float attackProgress;
	public boolean armsRaised;
	public boolean armsSlammed;
	public boolean enraged;
	// 0 is buried and 1 is fully out of the ground.
	public float riseProgress = 1.0F;
	// Ticks since death, or 0 while alive.
	public float dyingTicks;
}
