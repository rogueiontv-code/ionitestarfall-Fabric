package com.rogueion.ionitestarfall.block;

import java.util.function.Function;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

import com.rogueion.ionitestarfall.IoniteStarfall;

public final class ModBlocks {
	public static final Block IONITE_ORE = register("ionite_ore",
			props -> new DropExperienceBlock(UniformInt.of(2, 5), props),
			BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_ORE));

	public static final Block DEEPSLATE_IONITE_ORE = register("deepslate_ionite_ore",
			props -> new DropExperienceBlock(UniformInt.of(2, 5), props),
			BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_IRON_ORE));

	public static final Block IONITE_BLOCK = register("ionite_block",
			Block::new, BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK));

	public static final Block RAW_IONITE_BLOCK = register("raw_ionite_block",
			Block::new, BlockBehaviour.Properties.ofFullCopy(Blocks.RAW_IRON_BLOCK));

	public static final Block METEOR_CORE = register("meteor_core",
			Block::new, BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).lightLevel(state -> 10));

	private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory,
			BlockBehaviour.Properties properties) {
		ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, IoniteStarfall.id(name));
		Block block = Registry.register(BuiltInRegistries.BLOCK, blockKey, factory.apply(properties.setId(blockKey)));

		ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, IoniteStarfall.id(name));
		Registry.register(BuiltInRegistries.ITEM, itemKey,
				new BlockItem(block, new Item.Properties().useBlockDescriptionPrefix().fireResistant().setId(itemKey)));
		return block;
	}

	public static void initialize() {
		// Loading this class registers the blocks above.
	}

	private ModBlocks() {
	}
}
