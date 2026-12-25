package com.rogueion.ionitestarfall.item;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** The vanilla mace's falling smash, plus a lightning strike on right-click. */
public class IoniteMaceItem extends MaceItem {
	private static final double RANGE = 48.0;
	private static final double SAFE_DISTANCE = 5.0;
	private static final int COOLDOWN_TICKS = 200;
	private static final int DURABILITY_COST = 5;

	public IoniteMaceItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		HitResult hit = ProjectileUtil.getHitResultOnViewVector(player, Entity::isPickable, RANGE);

		if (hit.getType() == HitResult.Type.MISS) {
			return InteractionResult.PASS;
		}

		Vec3 target = hit.getLocation();

		// Too close, and the bolt would hit the player as well.
		if (player.position().distanceTo(target) < SAFE_DISTANCE) {
			return InteractionResult.PASS;
		}

		if (level instanceof ServerLevel serverLevel) {
			LightningBolt bolt = EntityTypes.LIGHTNING_BOLT.create(serverLevel, EntitySpawnReason.TRIGGERED);

			if (bolt == null) {
				return InteractionResult.FAIL;
			}

			bolt.snapTo(target);

			if (player instanceof ServerPlayer serverPlayer) {
				bolt.setCause(serverPlayer);
			}

			serverLevel.addFreshEntity(bolt);

			ItemStack stack = player.getItemInHand(hand);
			player.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);
			stack.hurtAndBreak(DURABILITY_COST, player, hand.asEquipmentSlot());
		}

		return InteractionResult.SUCCESS;
	}
}
