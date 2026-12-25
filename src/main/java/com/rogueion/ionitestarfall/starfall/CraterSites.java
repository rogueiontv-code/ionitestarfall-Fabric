package com.rogueion.ionitestarfall.starfall;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.mojang.serialization.Codec;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.Heightmap;

import com.rogueion.ionitestarfall.IoniteStarfall;

/**
 * Decides where craters are, from the world seed alone. World generation and the
 * Crater Compass both use this, so the compass can find craters that don't exist yet.
 */
public final class CraterSites {
	private static final int REGION_CHUNKS = 16; // one crater per 256 x 256 blocks
	private static final int MARGIN = 2;
	private static final int SEARCH_REGIONS = 6;

	// Craters whose core has been broken, so the compass can skip them.
	private static final AttachmentType<List<Long>> CLAIMED = AttachmentRegistry.createPersistent(
			IoniteStarfall.id("claimed_craters"), Codec.LONG.listOf());

	/** The center of the crater site in a region, at y = 0. */
	public static BlockPos siteIn(long seed, int regionX, int regionZ) {
		RandomSource random = RandomSource.create(
				seed + regionX * 341873128712L + regionZ * 132897987541L + 7_301_991L);
		int chunkX = regionX * REGION_CHUNKS + MARGIN + random.nextInt(REGION_CHUNKS - 2 * MARGIN);
		int chunkZ = regionZ * REGION_CHUNKS + MARGIN + random.nextInt(REGION_CHUNKS - 2 * MARGIN);
		return new BlockPos(chunkX * 16 + 8, 0, chunkZ * 16 + 8);
	}

	public static int regionOf(int blockCoordinate) {
		return Math.floorDiv(blockCoordinate >> 4, REGION_CHUNKS);
	}

	/** Craters don't form where the ground is under water. */
	public static boolean isDryLand(ServerLevel level, BlockPos site) {
		var generator = level.getChunkSource().getGenerator();
		var randomState = level.getChunkSource().randomState();
		int surface = generator.getFirstFreeHeight(site.getX(), site.getZ(),
				Heightmap.Types.WORLD_SURFACE_WG, level, randomState);
		int floor = generator.getFirstFreeHeight(site.getX(), site.getZ(),
				Heightmap.Types.OCEAN_FLOOR_WG, level, randomState);
		return surface == floor;
	}

	/** The nearest crater that hasn't been claimed, or null if none is close enough. */
	public static BlockPos findNearest(ServerLevel level, BlockPos from) {
		List<Long> claimed = level.getAttachedOrElse(CLAIMED, List.of());
		List<BlockPos> sites = new ArrayList<>();

		for (int dx = -SEARCH_REGIONS; dx <= SEARCH_REGIONS; dx++) {
			for (int dz = -SEARCH_REGIONS; dz <= SEARCH_REGIONS; dz++) {
				sites.add(siteIn(level.getSeed(), regionOf(from.getX()) + dx, regionOf(from.getZ()) + dz));
			}
		}

		sites.sort(Comparator.comparingDouble(site -> horizontalDistance(from, site)));

		// Checking the ground is the slow part, so stop at the first good site.
		for (BlockPos site : sites) {
			if (!claimed.contains(key(site)) && isDryLand(level, site)) {
				return site;
			}
		}

		return null;
	}

	public static void claim(ServerLevel level, BlockPos pos) {
		List<Long> claimed = new ArrayList<>(level.getAttachedOrElse(CLAIMED, List.of()));
		claimed.add(key(pos));
		level.setAttached(CLAIMED, claimed);
	}

	public static double horizontalDistance(BlockPos a, BlockPos b) {
		return Math.hypot(a.getX() - b.getX(), a.getZ() - b.getZ());
	}

	// One number per chunk.
	private static long key(BlockPos pos) {
		return ((long) (pos.getX() >> 4) << 32) | ((pos.getZ() >> 4) & 0xFFFFFFFFL);
	}

	private CraterSites() {
	}
}
