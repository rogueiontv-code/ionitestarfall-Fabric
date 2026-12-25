package com.rogueion.ionitestarfall.item;

import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.level.Level;

import com.rogueion.ionitestarfall.starfall.CraterSites;

/** Right-click to point the needle at the nearest crater that hasn't been claimed. */
public class CraterCompassItem extends Item {
	public CraterCompassItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
			ItemStack stack = player.getItemInHand(hand);

			if (serverLevel.dimension() != Level.OVERWORLD) {
				serverPlayer.sendSystemMessage(Component.translatable("message.ionitestarfall.no_signal"));
				return InteractionResult.SUCCESS;
			}

			BlockPos site = CraterSites.findNearest(serverLevel, player.blockPosition());

			if (site == null) {
				stack.remove(DataComponents.LODESTONE_TRACKER);
				serverPlayer.sendSystemMessage(Component.translatable("message.ionitestarfall.no_signal"));
			} else {
				stack.set(DataComponents.LODESTONE_TRACKER,
						new LodestoneTracker(Optional.of(GlobalPos.of(serverLevel.dimension(), site)), false));
				int distance = (int) CraterSites.horizontalDistance(player.blockPosition(), site);
				serverPlayer.sendSystemMessage(Component.translatable("message.ionitestarfall.signal", distance));
			}

			player.getCooldowns().addCooldown(stack, 40);
		}

		return InteractionResult.SUCCESS;
	}
}
