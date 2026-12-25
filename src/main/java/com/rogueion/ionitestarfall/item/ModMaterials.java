package com.rogueion.ionitestarfall.item;

import java.util.Map;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

import com.rogueion.ionitestarfall.IoniteStarfall;

public final class ModMaterials {
	public static final int ARMOR_DURABILITY = 37;

	public static final ToolMaterial TOOL = new ToolMaterial(
			BlockTags.INCORRECT_FOR_NETHERITE_TOOL,
			2031, // durability
			9.0F, // mining speed
			4.0F, // attack damage bonus
			15,   // enchantability
			itemTag("ionite_tool_materials"));

	public static final ArmorMaterial ARMOR = new ArmorMaterial(
			ARMOR_DURABILITY,
			Map.of(
					ArmorType.HELMET, 3,
					ArmorType.CHESTPLATE, 8,
					ArmorType.LEGGINGS, 6,
					ArmorType.BOOTS, 3),
			15, // enchantability
			SoundEvents.ARMOR_EQUIP_DIAMOND,
			3.0F, // toughness
			0.1F, // knockback resistance
			itemTag("ionite_armor_materials"),
			ResourceKey.<EquipmentAsset>create(EquipmentAssets.ROOT_ID, IoniteStarfall.id("ionite")));

	private static TagKey<Item> itemTag(String name) {
		return TagKey.create(Registries.ITEM, IoniteStarfall.id(name));
	}

	private ModMaterials() {
	}
}
