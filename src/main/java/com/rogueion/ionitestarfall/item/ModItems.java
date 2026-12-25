package com.rogueion.ionitestarfall.item;

import java.util.function.Function;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.item.equipment.ArmorType;

import com.rogueion.ionitestarfall.IoniteStarfall;

public final class ModItems {
	public static final Item RAW_IONITE = register("raw_ionite", Item::new,
			new Item.Properties());

	public static final Item IONITE_GEM = register("ionite_gem", Item::new,
			new Item.Properties());

	public static final Item IONITE_SWORD = register("ionite_sword", Item::new,
			new Item.Properties().sword(ModMaterials.TOOL, 3.0F, -2.4F));

	public static final Item IONITE_PICKAXE = register("ionite_pickaxe", Item::new,
			new Item.Properties().pickaxe(ModMaterials.TOOL, 1.0F, -2.8F));

	public static final Item IONITE_AXE = register("ionite_axe", Item::new,
			new Item.Properties().axe(ModMaterials.TOOL, 6.0F, -3.1F));

	public static final Item IONITE_SHOVEL = register("ionite_shovel", Item::new,
			new Item.Properties().shovel(ModMaterials.TOOL, 1.5F, -3.0F));

	public static final Item IONITE_HOE = register("ionite_hoe", Item::new,
			new Item.Properties().hoe(ModMaterials.TOOL, -4.0F, 0.0F));

	public static final Item IONITE_BOW = register("ionite_bow", BowItem::new,
			new Item.Properties().durability(768).enchantable(1));

	public static final Item IONITE_CROSSBOW = register("ionite_crossbow", CrossbowItem::new,
			// An empty charge is required for the crossbow to load.
			new Item.Properties().component(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY).stacksTo(1).durability(465).enchantable(1));

	public static final Item IONITE_HELMET = armor("ionite_helmet", ArmorType.HELMET);

	public static final Item IONITE_CHESTPLATE = armor("ionite_chestplate", ArmorType.CHESTPLATE);

	public static final Item IONITE_LEGGINGS = armor("ionite_leggings", ArmorType.LEGGINGS);

	public static final Item IONITE_BOOTS = armor("ionite_boots", ArmorType.BOOTS);

	public static final Item STAR_FRAGMENT = register("star_fragment", Item::new,
			new Item.Properties());

	public static final Item IONITE_MACE = register("ionite_mace", IoniteMaceItem::new,
			new Item.Properties()
					.rarity(Rarity.EPIC)
					.durability(2031)
					.enchantable(15)
					.repairable(IONITE_GEM)
					.attributes(MaceItem.createAttributes())
					.component(DataComponents.TOOL, MaceItem.createToolProperties())
					.component(DataComponents.WEAPON, new Weapon(1)));

	public static final Item CRATER_COMPASS = register("crater_compass", CraterCompassItem::new,
			new Item.Properties().stacksTo(1));

	private static Item armor(String name, ArmorType type) {
		return register(name, Item::new, new Item.Properties()
				.humanoidArmor(ModMaterials.ARMOR, type)
				.durability(type.getDurability(ModMaterials.ARMOR_DURABILITY)));
	}

	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, IoniteStarfall.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.fireResistant().setId(key)));
	}

	public static void initialize() {
		// Loading this class registers the items above.
	}

	private ModItems() {
	}
}
