// 附魔物品的等级查询，供 PE 内部多个附魔共用。

package com.practicalenchantments.support;

import com.practicalenchantments.PracticalEnchantments;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

public final class EnchantmentLevels {
	private EnchantmentLevels() {
	}

	public static int of(ItemStack stack, String path) {
		return ofFull(stack, PracticalEnchantments.MOD_ID + ":" + path);
	}

	public static int ofFull(ItemStack stack, String fullId) {
		if (stack == null || stack.isEmpty()) {
			return 0;
		}
		for (Map.Entry<Enchantment, Integer> entry : EnchantmentHelper.getEnchantments(stack).entrySet()) {
			ResourceLocation id = BuiltInRegistries.ENCHANTMENT.getKey(entry.getKey());
			if (id != null && id.toString().equals(fullId)) {
				return entry.getValue();
			}
		}
		return 0;
	}
}
