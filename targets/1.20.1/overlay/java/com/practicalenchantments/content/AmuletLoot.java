// 护身符进入战利品箱：档次越高越稀有，下界合金只在最深的三张表里出现。

package com.practicalenchantments.content;

import com.huziyang520.merlinlib.api.LootInjectionBuilder;
import com.huziyang520.merlinlib.api.MerlinApi;
import com.huziyang520.merlinlib.api.LootTables;
import java.util.List;
import net.minecraft.resources.ResourceLocation;

public final class AmuletLoot {
	private static final List<String> COMMON_TABLES = List.of(
			LootTables.SIMPLE_DUNGEON,
			LootTables.ABANDONED_MINESHAFT,
			LootTables.VILLAGE_WEAPONSMITH,
			LootTables.SHIPWRECK_TREASURE);
	private static final List<String> RARE_TABLES = List.of(
			LootTables.WOODLAND_MANSION,
			LootTables.BASTION_TREASURE,
			LootTables.END_CITY_TREASURE,
			LootTables.ANCIENT_CITY);
	private static final List<String> DEEP_TABLES = List.of(
			LootTables.BASTION_TREASURE,
			LootTables.END_CITY_TREASURE,
			LootTables.ANCIENT_CITY);
	// 护身符挂在胸甲/头盔等护甲标签上，能承载的只有下列附魔；战利品里的护身符各带其中一个。
	private static final List<String> AMULET_ENCHANTMENTS = List.of(
			"practical_enchantments:aerial_haste",
			"practical_enchantments:bright",
			"practical_enchantments:cat_attraction",
			"practical_enchantments:cat_charm",
			"practical_enchantments:demonic_pact",
			"practical_enchantments:eye_of_judgment",
			"practical_enchantments:flight",
			"practical_enchantments:hide_skin",
			"practical_enchantments:intimidation",
			"practical_enchantments:mutual_destruction");
	private static boolean registered;

	private AmuletLoot() {
	}

	public static void register() {
		if (registered) {
			return;
		}
		registered = true;
		inject(PeContent.IRON_AMULET, COMMON_TABLES, 0.06F);
		inject(PeContent.GOLDEN_AMULET, COMMON_TABLES, 0.04F);
		inject(PeContent.DIAMOND_AMULET, RARE_TABLES, 0.025F);
		inject(PeContent.NETHERITE_AMULET, DEEP_TABLES, 0.004F);
	}

	private static void inject(ResourceLocation amulet, List<String> tables, float chance) {
		MerlinApi.loot().register(LootInjectionBuilder.create()
				.toTables(tables.toArray(new String[0]))
				.asItem(PeContent.item(amulet))
				.withEnchantments(AMULET_ENCHANTMENTS.toArray(new String[0]))
				// 一条附魔一个条目，按条目数摊薄，护身符的整体出现率与不带附魔时持平。
				.chance(chance / AMULET_ENCHANTMENTS.size())
				.weight(1)
				.quality(1));
	}
}
