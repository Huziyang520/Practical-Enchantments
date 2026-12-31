// 推进：鹦鹉螺铠专属附魔。让鹦鹉螺铠可附魔，并提供游泳与冲刺速度加成。

package com.practicalenchantments.enchantment.armor;

import com.practicalenchantments.PracticalEnchantments;
import com.practicalenchantments.config.Tunables;
import com.practicalenchantments.support.EnchantmentLevels;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantable;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public final class PropulsionEnchantment {
	public static final String ID = PracticalEnchantments.MOD_ID + ":propulsion";
	private static final int NAUTILUS_ARMOR_ENCHANTMENT_VALUE = 15;
	private static final List<String> NAUTILUS_ARMOR_ITEMS = List.of(
			"copper_nautilus_armor", "golden_nautilus_armor", "iron_nautilus_armor",
			"diamond_nautilus_armor", "netherite_nautilus_armor");

	private PropulsionEnchantment() {
	}

	// 原版鹦鹉螺铠没有 ENCHANTABLE / ENCHANTMENTS 组件，借组件初始化器补上，铁砧与附魔台才能生效。
	public static void registerEnchantability() {
		for (String path : NAUTILUS_ARMOR_ITEMS) {
			ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.withDefaultNamespace(path));
			BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.add(key, (builder, registries, itemKey) -> {
				builder.set(DataComponents.ENCHANTABLE, new Enchantable(NAUTILUS_ARMOR_ENCHANTMENT_VALUE));
				builder.set(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
			});
		}
	}

	public static boolean hasPropulsion(LivingEntity entity) {
		ItemStack armor = entity.getItemBySlot(EquipmentSlot.BODY);
		return !armor.isEmpty() && EnchantmentLevels.ofFull(armor, ID) > 0;
	}

	public static float swimSpeedFactor(LivingEntity entity) {
		return hasPropulsion(entity) ? 1.0F + Tunables.propulsionSwimSpeedPercent() / 100.0F : 1.0F;
	}

	public static float dashSpeedFactor(LivingEntity entity) {
		return hasPropulsion(entity) ? 1.0F + Tunables.propulsionDashSpeedPercent() / 100.0F : 1.0F;
	}
}
