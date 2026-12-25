package com.rogueion.ionitestarfall.item;

import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import com.rogueion.ionitestarfall.IoniteStarfall;
import com.rogueion.ionitestarfall.block.ModBlocks;

public final class ModCreativeTab {
	public static void initialize() {
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, IoniteStarfall.id("ionite_tab"),
				FabricCreativeModeTab.builder()
						.icon(() -> new ItemStack(ModItems.IONITE_GEM))
						.title(Component.translatable("itemGroup.ionitestarfall.ionite_tab"))
						.displayItems((params, output) -> {
						output.accept(ModBlocks.IONITE_ORE);
						output.accept(ModBlocks.DEEPSLATE_IONITE_ORE);
						output.accept(ModBlocks.RAW_IONITE_BLOCK);
						output.accept(ModBlocks.IONITE_BLOCK);
						output.accept(ModBlocks.METEOR_CORE);
						output.accept(ModItems.STAR_FRAGMENT);
						output.accept(ModItems.CRATER_COMPASS);
						output.accept(ModItems.RAW_IONITE);
						output.accept(ModItems.IONITE_GEM);
						output.accept(ModItems.IONITE_SWORD);
						output.accept(ModItems.IONITE_MACE);
						output.accept(ModItems.IONITE_PICKAXE);
						output.accept(ModItems.IONITE_AXE);
						output.accept(ModItems.IONITE_SHOVEL);
						output.accept(ModItems.IONITE_HOE);
						output.accept(ModItems.IONITE_BOW);
						output.accept(ModItems.IONITE_CROSSBOW);
						output.accept(ModItems.IONITE_HELMET);
						output.accept(ModItems.IONITE_CHESTPLATE);
						output.accept(ModItems.IONITE_LEGGINGS);
						output.accept(ModItems.IONITE_BOOTS);
						})
						.build());
	}

	private ModCreativeTab() {
	}
}
