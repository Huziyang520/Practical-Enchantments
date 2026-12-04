// 互斥标签组，以代码形式提供。

package com.practicalenchantments.enchantment;

import com.google.gson.JsonArray;

public final class ExclusiveSets {
	public static final JsonArray ARROW_AREA = array(
		"practical_enchantments:arrowfall",
		"minecraft:multishot",
		"practical_enchantments:repeating_crossbow");

	public static final JsonArray BLADE_EFFECT = array(
		"practical_enchantments:venom",
		"practical_enchantments:wither_aspect",
		"minecraft:fire_aspect");

	public static final JsonArray COMBAT_STYLE = array(
		"practical_enchantments:benevolent_strike",
		"practical_enchantments:righteous_cleave");

	public static final JsonArray CROSSBOW = array(
		"practical_enchantments:powerful",
		"practical_enchantments:repeating_crossbow",
		"minecraft:multishot",
		"minecraft:infinity");

	public static final JsonArray DEATH_SAVE = array(
		"practical_enchantments:demonic_pact",
		"practical_enchantments:mutual_destruction",
		// 可选外部附魔：未安装时这个 id 不存在，互斥集里留着也不影响
		"co_create_enchantments:undying_drop");

	public static final JsonArray LOOTING = array(
		"practical_enchantments:incinerate",
		"minecraft:looting");

	public static final JsonArray PRECISION = array(
		"practical_enchantments:point_blank",
		"practical_enchantments:sniper",
		"practical_enchantments:powerful");

	public static final JsonArray TRIDENT_RIPTIDE = array(
		"practical_enchantments:penetration",
		"minecraft:riptide");

	public static final JsonArray MINING = array(
		"minecraft:fortune",
		"minecraft:silk_touch");

	public static final JsonArray HEAVY_BLOW = array(
		"minecraft:sweeping_edge");

	public static final JsonArray ZEUS_POSEIDON = array(
			"minecraft:channeling");

	public static final JsonArray BOOTS = array(
		"minecraft:depth_strider",
		"minecraft:frost_walker",
		"minecraft:soul_speed",
		"minecraft:swift_sneak",
		"practical_enchantments:wildfire");

	private ExclusiveSets() {
	}

	private static JsonArray array(String... values) {
		JsonArray array = new JsonArray();
		for (String value : values) {
			array.add(value);
		}
		return array;
	}
}
