// 进度与自定义条件 id 的唯一来源，JSON 里的字符串必须与这里逐字一致。

package com.practicalenchantments.advancement;

import com.practicalenchantments.PracticalEnchantments;
import net.minecraft.resources.ResourceLocation;

public final class PeAdvancementIds {
	public static final ResourceLocation ROOT = id("root");
	public static final ResourceLocation UTTER_DESTRUCTION = id("utter_destruction");
	public static final ResourceLocation CLEARED_FOR_TAKEOFF = id("cleared_for_takeoff");
	public static final ResourceLocation GET_OVER_HERE = id("get_over_here");
	public static final ResourceLocation ANTI_MATERIEL = id("anti_materiel");
	public static final ResourceLocation EXPELLIARMUS = id("expelliarmus");
	public static final ResourceLocation BUILT_DIFFERENT = id("built_different");
	public static final ResourceLocation BIOHAZARD = id("biohazard");
	public static final ResourceLocation ONE_SHOT_ONE_KILL = id("one_shot_one_kill");
	public static final ResourceLocation NOW_THATS_SMITE = id("now_thats_smite");
	public static final ResourceLocation WHOS_THE_BOSS_NOW = id("whos_the_boss_now");

	public static final ResourceLocation C_ENCHANTED_ITEM = id("enchanted_item_obtained");
	public static final ResourceLocation C_INCINERATE_KILL = id("incinerate_kill");
	public static final ResourceLocation C_SURVIVAL_FLIGHT = id("survival_flight");
	public static final ResourceLocation C_TRIDENT_PULL = id("trident_pull");
	public static final ResourceLocation C_POWERFUL_CROSSBOW_HIT = id("powerful_crossbow_hit");
	public static final ResourceLocation C_DISARM_DROP = id("disarm_drop");
	public static final ResourceLocation C_ROT_100 = id("rot_100");
	public static final ResourceLocation C_MUTUAL_DESTRUCTION_VILLAGER = id("mutual_destruction_villager");
	public static final ResourceLocation C_BIG_BOW_HIT = id("big_bow_hit");
	public static final ResourceLocation C_HEALING_ARROW_UNDEAD = id("healing_arrow_undead");
	public static final ResourceLocation C_INTIMIDATE_IRON_GOLEM = id("intimidate_iron_golem");

	private PeAdvancementIds() {
	}

	private static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(PracticalEnchantments.MOD_ID, path);
	}
}
