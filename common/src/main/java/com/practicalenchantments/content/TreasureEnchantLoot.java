// 宝藏专属附魔：只投放到末地城与堡垒遗迹的宝藏箱，掉出的书锁定该附魔，不进随机书池。

package com.practicalenchantments.content;

import com.huziyang520.merlinlib.api.LootTables;
import com.huziyang520.merlinlib.api.MerlinApi;

public final class TreasureEnchantLoot {
	private static final float CHANCE = 0.10F;
	private static final int WEIGHT = 1;
	private static final int QUALITY_TREASURE = 2;
	private static boolean registered;

	private TreasureEnchantLoot() {
	}

	public static void register() {
		if (registered) {
			return;
		}
		registered = true;
		inject("practical_enchantments:flight");
		inject("practical_enchantments:obsidian_walker");
	}

	private static void inject(String enchantment) {
		MerlinApi.loot().registerEnchantedBook(enchantment, CHANCE, WEIGHT, QUALITY_TREASURE,
				LootTables.END_CITY_TREASURE, LootTables.BASTION_TREASURE);
	}
}
