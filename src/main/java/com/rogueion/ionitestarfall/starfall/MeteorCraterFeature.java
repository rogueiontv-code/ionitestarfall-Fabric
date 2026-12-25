package com.rogueion.ionitestarfall.starfall;

import java.util.ArrayList;
import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;

import com.rogueion.ionitestarfall.block.ModBlocks;

public record MeteorCraterFeature(boolean natural) implements Feature {
	// "natural" craters only form at the seed's crater sites. Otherwise /place puts one anywhere.
	public static final MapCodec<MeteorCraterFeature> CODEC = Codec.BOOL.optionalFieldOf("natural", false)
			.xmap(MeteorCraterFeature::new, MeteorCraterFeature::natural);

	private static final int RADIUS = 6;
	private static final int DEPTH = 4;
	private static final int CLEARANCE = 8;

	@Override
	public MapCodec<MeteorCraterFeature> codec() {
		return CODEC;
	}

	@Override
	public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin) {
		if (natural) {
			BlockPos site = CraterSites.siteIn(level.getSeed(),
					CraterSites.regionOf(origin.getX()), CraterSites.regionOf(origin.getZ()));

			// Features run once per chunk; only the site's chunk gets a crater.
			if ((site.getX() >> 4) != (origin.getX() >> 4) || (site.getZ() >> 4) != (origin.getZ() >> 4)
					|| !CraterSites.isDryLand(level.getLevel(), site)) {
				return false;
			}

			origin = new BlockPos(site.getX(),
					level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, site.getX(), site.getZ()), site.getZ());
		}

		// The origin is the first air block above the ground. Don't land in water or lava.
		if (!level.getFluidState(origin.below()).isEmpty()) {
			return false;
		}

		// Lining blocks that show on the crater floor, where ore can go.
		List<BlockPos> floor = new ArrayList<>();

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

				if (dx != 0 || dz != 0) {
					floor.add(origin.offset(dx, -depth - 1, dz));
				}
			}
		}

		// 5 to 8 ore per crater, so 5 to 8 raw Ionite without Fortune.
		int ore = 5 + random.nextInt(4);

		for (int i = 0; i < ore; i++) {
			BlockPos pos = floor.remove(random.nextInt(floor.size()));
			level.setBlock(pos, ModBlocks.IONITE_ORE.defaultBlockState(), 2);
		}

		level.setBlock(origin.below(DEPTH), ModBlocks.METEOR_CORE.defaultBlockState(), 2);
		return true;
	}

	private static BlockState scorched(RandomSource random) {
		int roll = random.nextInt(100);

		if (roll < 10) {
			return Blocks.MAGMA_BLOCK.defaultBlockState();
		} else if (roll < 45) {
			return Blocks.SMOOTH_BASALT.defaultBlockState();
		}

		return Blocks.BLACKSTONE.defaultBlockState();
	}
}
