package com.rogueion.ionitestarfall.starfall;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

import com.rogueion.ionitestarfall.block.ModBlocks;

public record MeteorCraterFeature() implements Feature {
	public static final MeteorCraterFeature INSTANCE = new MeteorCraterFeature();
	public static final MapCodec<MeteorCraterFeature> CODEC = MapCodec.unit(INSTANCE);

	private static final int RADIUS = 6;
	private static final int DEPTH = 4;
	private static final int CLEARANCE = 8;

	@Override
	public MapCodec<MeteorCraterFeature> codec() {
		return CODEC;
	}

	@Override
	public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin) {
		// The origin is the first air block above the ground. Don't land in water or lava.
		if (!level.getFluidState(origin.below()).isEmpty()) {
			return false;
		}

		for (int dx = -RADIUS; dx <= RADIUS; dx++) {
			for (int dz = -RADIUS; dz <= RADIUS; dz++) {
				double distance = Math.sqrt(dx * dx + dz * dz) / RADIUS;

				if (distance > 1.0) {
					continue;
				}

				int depth = (int) Math.round((1.0 - distance * distance) * DEPTH);

				// Hollow out the bowl, along with anything standing above it.
				for (int dy = -depth; dy <= CLEARANCE; dy++) {
					level.setBlock(origin.offset(dx, dy, dz), Blocks.AIR.defaultBlockState(), 2);
				}

				// Scorched lining, two blocks thick.
				level.setBlock(origin.offset(dx, -depth - 1, dz), scorched(random), 2);
				level.setBlock(origin.offset(dx, -depth - 2, dz), scorched(random), 2);
			}
		}

		level.setBlock(origin.below(DEPTH), ModBlocks.METEOR_CORE.defaultBlockState(), 2);
		return true;
	}

	private static BlockState scorched(RandomSource random) {
		int roll = random.nextInt(100);

		if (roll < 8) {
			return ModBlocks.IONITE_ORE.defaultBlockState();
		} else if (roll < 16) {
			return Blocks.MAGMA_BLOCK.defaultBlockState();
		} else if (roll < 45) {
			return Blocks.SMOOTH_BASALT.defaultBlockState();
		}

		return Blocks.BLACKSTONE.defaultBlockState();
	}
}
