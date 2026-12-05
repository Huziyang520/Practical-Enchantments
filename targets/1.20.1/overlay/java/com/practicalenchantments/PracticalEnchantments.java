// Practical Enchantments 模组入口（前置：MerlinLib）。

package com.practicalenchantments;

import com.huziyang520.merlinlib.api.LootInjectionBuilder;
import com.huziyang520.merlinlib.api.LootTables;
import com.huziyang520.merlinlib.api.MerlinApi;
import com.huziyang520.merlinlib.event.EnchantmentEventRegistrar;
import com.practicalenchantments.advancement.PeAdvancementTriggers;
import com.practicalenchantments.advancement.PeFlightWatcher;
import com.practicalenchantments.config.PracticalConfig;
import com.practicalenchantments.content.AmuletScanSource;
import com.practicalenchantments.content.PeEvolution;
import com.practicalenchantments.content.BleedContent;
import com.practicalenchantments.content.DizzinessContent;
import com.practicalenchantments.content.PanicContent;
import com.practicalenchantments.content.RotContent;
import com.practicalenchantments.content.PeContent;
import com.practicalenchantments.content.WrathContent;
import com.practicalenchantments.enchantment.*;
import com.practicalenchantments.enchantment.linked.LinkedEnchantments;
import com.practicalenchantments.migration.PeLegacyMigration;
import com.practicalenchantments.notice.MerlinLibNotice;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.Enchantment;
import com.practicalenchantments.enchantment.weapon.TraumaEnchantment;
import com.practicalenchantments.enchantment.weapon.PenetrationEnchantment;
import com.practicalenchantments.enchantment.weapon.VenomEnchantment;
import com.practicalenchantments.enchantment.weapon.FrenzyEnchantment;
import com.practicalenchantments.enchantment.weapon.BenevolentStrikeEnchantment;
import com.practicalenchantments.enchantment.weapon.BeheadingEnchantment;
import com.practicalenchantments.enchantment.weapon.ExecuteEnchantment;
import com.practicalenchantments.enchantment.armor.LightningRodEnchantment;
import com.practicalenchantments.enchantment.tool.DestructionEnchantment;
import com.practicalenchantments.enchantment.weapon.PowerfulEnchantment;
import com.practicalenchantments.enchantment.weapon.PointBlankEnchantment;
import com.practicalenchantments.enchantment.armor.BrightEnchantment;
import com.practicalenchantments.enchantment.armor.ObsidianWalkerLoot;
import com.practicalenchantments.enchantment.armor.WildfireEnchantment;
import com.practicalenchantments.enchantment.weapon.DisarmEnchantment;
import com.practicalenchantments.enchantment.armor.IntimidationEnchantment;
import com.practicalenchantments.enchantment.tool.LumberjackEnchantment;
import com.practicalenchantments.enchantment.armor.FlightEnchantment;
import com.practicalenchantments.enchantment.weapon.ScavengerEnchantment;
import com.practicalenchantments.enchantment.weapon.IncinerateEnchantment;
import com.practicalenchantments.enchantment.weapon.WitherAspectEnchantment;
import com.practicalenchantments.enchantment.weapon.RighteousCleaveEnchantment;
import com.practicalenchantments.enchantment.support.AiRules;
import com.practicalenchantments.enchantment.weapon.ZeusPoseidonEnchantment;
import com.practicalenchantments.enchantment.weapon.ArrowfallEnchantment;
import com.practicalenchantments.enchantment.weapon.SniperEnchantment;
import com.practicalenchantments.enchantment.armor.ObsidianWalkerEnchantment;
import com.practicalenchantments.enchantment.armor.AerialHasteEnchantment;
import com.practicalenchantments.enchantment.armor.MutualDestructionEnchantment;
import com.practicalenchantments.enchantment.weapon.VerdictEnchantment;
import com.practicalenchantments.enchantment.weapon.SoulSiphonEnchantment;

public final class PracticalEnchantments {
	public static final String MOD_ID = "practical_enchantments";
	private static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger(MOD_ID);
	private static final int QUALITY_COMMON = 0;
	private static final int QUALITY_RARE = 1;
	private static final int QUALITY_TREASURE = 2;
	private static boolean lootRegistered;
	private static boolean callbacksRegistered;
	private static boolean enchantmentsRegistered;

	private PracticalEnchantments() {
	}

	public static void info(String message, Object... arguments) {
		LOGGER.info(message, arguments);
	}

	public static void bootstrap() {
		registerEnchantments();
		PeContent.register();
		BleedContent.register();
		RotContent.register();
		PanicContent.register();
		DizzinessContent.register();
		AmuletScanSource.register();
		WrathContent.register();
		LinkedEnchantments.registerContent();
		PeEvolution.register();
		MerlinLibNotice.registerEarly();
		registerLootInjections();

		MerlinApi.lifecycle().onServerStarted(server -> {
			PracticalConfig.load();
			MerlinLibNotice.register();
			registerEventCallbacks();
			AiRules.register();
			PeServerRuntime.install();
			PeLegacyMigration.onServerStarted(server);
		});
		MerlinApi.lifecycle().onPlayerJoin(PeLegacyMigration::onPlayerJoin);
		MerlinApi.lifecycle().onPlayerJoin(PeAdvancementTriggers::onPlayerJoin);
	}

	private static void registerEnchantments() {
		if (enchantmentsRegistered) {
			return;
		}
		enchantmentsRegistered = true;
		EnchantmentDefinitions.registerAll();
	}

	public static void registerLootInjections() {
		if (lootRegistered) {
			return;
		}

		registerLoot(QUALITY_TREASURE, 0.12F, "minecraft:chests/woodland_mansion");
		registerLoot(QUALITY_TREASURE, 0.10F, "minecraft:chests/bastion_treasure");
		registerLoot(QUALITY_TREASURE, 0.10F, "minecraft:chests/stronghold_library");
		registerLoot(QUALITY_TREASURE, 0.08F, "minecraft:chests/end_city_treasure");
		registerLoot(QUALITY_TREASURE, 0.08F, "minecraft:chests/pillager_outpost");
		registerLoot(QUALITY_RARE, 0.10F, "minecraft:chests/jungle_temple");
		registerLoot(QUALITY_RARE, 0.10F, "minecraft:chests/shipwreck_treasure");
		registerLoot(QUALITY_RARE, 0.08F, "minecraft:chests/desert_pyramid");
		registerLoot(QUALITY_RARE, 0.06F, "minecraft:chests/simple_dungeon");
		registerLoot(QUALITY_COMMON, 0.10F, "minecraft:chests/igloo_chest");
		registerLoot(QUALITY_COMMON, 0.10F, "minecraft:chests/shipwreck_supply");
		registerLoot(QUALITY_COMMON, 0.06F, "minecraft:chests/simple_dungeon");
		registerLoot(QUALITY_COMMON, 0.06F, "minecraft:chests/abandoned_mineshaft");
		lootRegistered = true;
		registerLoot(QUALITY_TREASURE, 0.10F, LootTables.ANCIENT_CITY);
		registerLoot(QUALITY_RARE, 0.08F, LootTables.VILLAGE_TOOLSMITH);
		registerLoot(QUALITY_RARE, 0.06F, LootTables.ABANDONED_MINESHAFT);
		registerLoot(QUALITY_RARE, 0.05F, LootTables.PILLAGER_OUTPOST);
		registerLoot(QUALITY_RARE, 0.04F, LootTables.SIMPLE_DUNGEON);
		registerLoot(QUALITY_COMMON, 0.12F, LootTables.PILLAGER_OUTPOST);
		registerLoot(QUALITY_COMMON, 0.08F, LootTables.VILLAGE_FLETCHER);
		registerLoot(QUALITY_COMMON, 0.06F, LootTables.SIMPLE_DUNGEON);
		registerLoot(QUALITY_COMMON, 0.05F, LootTables.BASTION_TREASURE);
		registerLoot(QUALITY_COMMON, 0.10F, LootTables.ABANDONED_MINESHAFT);
		registerLoot(QUALITY_COMMON, 0.08F, LootTables.SIMPLE_DUNGEON);
		registerLoot(QUALITY_COMMON, 0.07F, LootTables.SHIPWRECK_TREASURE);
		registerLoot(QUALITY_COMMON, 0.06F, LootTables.IGLOO_CHEST);
		registerLoot(QUALITY_TREASURE, 0.20F, LootTables.NETHER_BRIDGE);
		registerLoot(QUALITY_TREASURE, 0.15F, LootTables.WOODLAND_MANSION);
		registerLoot(QUALITY_TREASURE, 0.10F, LootTables.BASTION_TREASURE);
		registerLoot(QUALITY_TREASURE, 0.10F, LootTables.PILLAGER_OUTPOST);
		registerLoot(QUALITY_TREASURE, 0.35F, LootTables.JUNGLE_TEMPLE);
		registerLoot(QUALITY_TREASURE, 0.20F, LootTables.DESERT_PYRAMID);
		registerLoot(QUALITY_TREASURE, 0.20F, LootTables.UNDERWATER_RUIN_BIG);
		registerLoot(QUALITY_TREASURE, 0.10F, LootTables.WOODLAND_MANSION);
		registerLoot(QUALITY_RARE, 0.30F, LootTables.RUINED_PORTAL);
		registerLoot(QUALITY_RARE, 0.20F, LootTables.SHIPWRECK_TREASURE);
		registerLoot(QUALITY_RARE, 0.10F, LootTables.END_CITY_TREASURE);
		registerLoot(QUALITY_RARE, 0.08F, LootTables.ANCIENT_CITY);
		registerLoot(QUALITY_TREASURE, 0.12F, 5, LootTables.WOODLAND_MANSION);
		registerLoot(QUALITY_TREASURE, 0.08F, 3, LootTables.PILLAGER_OUTPOST);
		registerLoot(QUALITY_TREASURE, 0.22F, 4, LootTables.NETHER_BRIDGE);
		registerLoot(QUALITY_TREASURE, 0.15F, 3, LootTables.BASTION_TREASURE);
		registerLoot(QUALITY_TREASURE, 0.12F, 2, LootTables.ANCIENT_CITY);
		registerLoot(QUALITY_TREASURE, 0.18F, 4, LootTables.WOODLAND_MANSION);
		registerLoot(QUALITY_TREASURE, 0.14F, 3, LootTables.PILLAGER_OUTPOST);
		registerLoot(QUALITY_TREASURE, 0.20F, 3, LootTables.ANCIENT_CITY);
		registerLoot(QUALITY_TREASURE, 0.15F, 2, LootTables.END_CITY_TREASURE);
		registerLoot(QUALITY_TREASURE, 0.10F, 2, LootTables.WOODLAND_MANSION);
		registerLoot(QUALITY_TREASURE, 0.14F, 2, LootTables.ANCIENT_CITY);
		registerLoot(QUALITY_TREASURE, 0.10F, 2, LootTables.BURIED_TREASURE);
		registerLoot(QUALITY_COMMON, 0.18F, 2, LootTables.STRONGHOLD_LIBRARY);
		registerLoot(QUALITY_COMMON, 0.24F, 3, LootTables.STRONGHOLD_LIBRARY);
		registerLoot(QUALITY_RARE, 0.28F, 5, LootTables.JUNGLE_TEMPLE);
		registerLoot(QUALITY_RARE, 0.16F, 3, LootTables.SHIPWRECK_TREASURE);
		registerLoot(QUALITY_RARE, 0.22F, 4, LootTables.SHIPWRECK_TREASURE);
		registerLoot(QUALITY_COMMON, 0.20F, 3, LootTables.UNDERWATER_RUIN_BIG);
		registerLoot(QUALITY_COMMON, 0.14F, 2, LootTables.SHIPWRECK_TREASURE);
		registerLoot(QUALITY_COMMON, 0.12F, 2, LootTables.ABANDONED_MINESHAFT);
		registerLoot(QUALITY_COMMON, 0.16F, LootTables.SIMPLE_DUNGEON);
		registerLoot(QUALITY_COMMON, 0.16F, LootTables.ABANDONED_MINESHAFT);
		registerLoot(QUALITY_COMMON, 0.14F, LootTables.VILLAGE_WEAPONSMITH);
		registerLoot(QUALITY_COMMON, 0.12F, LootTables.PILLAGER_OUTPOST);
		registerLoot(QUALITY_COMMON, 0.12F, LootTables.DESERT_PYRAMID);
		registerLoot(QUALITY_COMMON, 0.10F, LootTables.JUNGLE_TEMPLE);
		registerLoot(QUALITY_COMMON, 0.10F, LootTables.WOODLAND_MANSION);
		registerLoot(QUALITY_COMMON, 0.08F, LootTables.SHIPWRECK_TREASURE);
		registerLoot(QUALITY_COMMON, 0.10F, LootTables.STRONGHOLD_CORRIDOR);
		registerLoot(QUALITY_COMMON, 0.10F, LootTables.VILLAGE_ARMORER);
		registerLoot(QUALITY_COMMON, 0.10F, LootTables.RUINED_PORTAL);
		registerLoot(QUALITY_COMMON, 0.10F, LootTables.UNDERWATER_RUIN_BIG);
		registerLoot(QUALITY_COMMON, 0.08F, LootTables.NETHER_BRIDGE);
		registerLoot(QUALITY_COMMON, 0.06F, LootTables.BASTION_TREASURE);
		registerLoot(QUALITY_RARE, 0.10F, LootTables.VILLAGE_WEAPONSMITH);
		registerLoot(QUALITY_RARE, 0.08F, LootTables.PILLAGER_OUTPOST);
		registerLoot(QUALITY_RARE, 0.06F, LootTables.SIMPLE_DUNGEON);
		registerLoot(QUALITY_RARE, 0.05F, LootTables.BASTION_TREASURE);
		registerLoot(QUALITY_RARE, 0.12F, LootTables.WOODLAND_MANSION);
		registerLoot(QUALITY_RARE, 0.08F, LootTables.PILLAGER_OUTPOST);
		registerLoot(QUALITY_TREASURE, 0.18F, LootTables.WOODLAND_MANSION);
		registerLoot(QUALITY_TREASURE, 0.14F, LootTables.PILLAGER_OUTPOST);
		registerLoot(QUALITY_COMMON, 0.18F, LootTables.STRONGHOLD_LIBRARY);
		registerLoot(QUALITY_COMMON, 0.24F, LootTables.STRONGHOLD_LIBRARY);
		registerLoot(QUALITY_COMMON, 0.28F, LootTables.JUNGLE_TEMPLE);
		registerLoot(QUALITY_COMMON, 0.16F, LootTables.SHIPWRECK_TREASURE);
		registerLoot(QUALITY_COMMON, 0.22F, LootTables.SHIPWRECK_TREASURE);
		registerLoot(QUALITY_COMMON, 0.20F, LootTables.UNDERWATER_RUIN_BIG);
		registerLoot(QUALITY_COMMON, 0.14F, LootTables.SHIPWRECK_TREASURE);
		registerLoot(QUALITY_COMMON, 0.12F, LootTables.ABANDONED_MINESHAFT);
		registerLoot(QUALITY_TREASURE, 0.22F, LootTables.NETHER_BRIDGE);
		registerLoot(QUALITY_TREASURE, 0.15F, LootTables.BASTION_TREASURE);
		registerLoot(QUALITY_TREASURE, 0.12F, LootTables.ANCIENT_CITY);
		registerLoot(QUALITY_TREASURE, 0.14F, LootTables.ANCIENT_CITY);
		registerLoot(QUALITY_TREASURE, 0.10F, LootTables.BURIED_TREASURE);
		registerLoot(QUALITY_TREASURE, 0.20F, LootTables.ANCIENT_CITY);
		registerLoot(QUALITY_TREASURE, 0.15F, LootTables.END_CITY_TREASURE);
		registerLoot(QUALITY_TREASURE, 0.10F, LootTables.WOODLAND_MANSION);
		registerLoot(QUALITY_TREASURE, 0.10F, LootTables.END_CITY_TREASURE);
		registerLoot(QUALITY_TREASURE, 0.10F, LootTables.BASTION_TREASURE);
		registerLoot(QUALITY_COMMON, 0.16F, LootTables.SIMPLE_DUNGEON);
		registerLoot(QUALITY_COMMON, 0.14F, LootTables.VILLAGE_FLETCHER);
		registerLoot(QUALITY_COMMON, 0.12F, LootTables.SHIPWRECK_TREASURE);
		registerLoot(QUALITY_RARE, 0.08F, LootTables.WOODLAND_MANSION);
		registerLoot(QUALITY_RARE, 0.06F, LootTables.BASTION_TREASURE);
		registerLoot(QUALITY_RARE, 0.10F, LootTables.PILLAGER_OUTPOST);
		registerLoot(QUALITY_COMMON, 0.18F, LootTables.SIMPLE_DUNGEON);
		registerLoot(QUALITY_COMMON, 0.16F, LootTables.ABANDONED_MINESHAFT);
		registerLoot(QUALITY_COMMON, 0.16F, LootTables.VILLAGE_ARMORER);
		registerLoot(QUALITY_COMMON, 0.15F, LootTables.DESERT_PYRAMID);
		registerLoot(QUALITY_COMMON, 0.15F, LootTables.JUNGLE_TEMPLE);
		registerLoot(QUALITY_COMMON, 0.14F, LootTables.IGLOO_CHEST);
		registerLoot(QUALITY_COMMON, 0.14F, LootTables.SHIPWRECK_SUPPLY);
		registerLoot(QUALITY_COMMON, 0.12F, LootTables.PILLAGER_OUTPOST);
		registerLoot(QUALITY_COMMON, 0.12F, LootTables.STRONGHOLD_CORRIDOR);
		registerLoot(QUALITY_COMMON, 0.10F, LootTables.RUINED_PORTAL);
		registerLoot(QUALITY_TREASURE, 0.15F, LootTables.ANCIENT_CITY);
		registerLoot(QUALITY_TREASURE, 0.12F, LootTables.END_CITY_TREASURE);
		registerLoot(QUALITY_TREASURE, 0.12F, LootTables.NETHER_BRIDGE);
		registerLoot(QUALITY_TREASURE, 0.12F, LootTables.BASTION_TREASURE);
		registerLoot(QUALITY_TREASURE, 0.12F, LootTables.PILLAGER_OUTPOST);
		registerTwoPointZeroLoot();
		ObsidianWalkerLoot.register();
	}

	private static void registerTwoPointZeroLoot() {
		registerTargeted("eye_of_judgment", LootTables.END_CITY_TREASURE, 0.04F, 1, QUALITY_TREASURE);
		registerTargeted("eye_of_judgment", LootTables.ANCIENT_CITY, 0.05F, 1, QUALITY_TREASURE);
		registerTargeted("eye_of_judgment", LootTables.BASTION_TREASURE, 0.04F, 1, QUALITY_TREASURE);
		registerTargeted("eye_of_judgment", LootTables.BURIED_TREASURE, 0.03F, 1, QUALITY_TREASURE);

		registerTargeted("verdict", LootTables.END_CITY_TREASURE, 0.05F, 1, QUALITY_TREASURE);
		registerTargeted("verdict", LootTables.ANCIENT_CITY, 0.06F, 1, QUALITY_TREASURE);
		registerTargeted("verdict", LootTables.WOODLAND_MANSION, 0.06F, 1, QUALITY_TREASURE);
		registerTargeted("verdict", LootTables.PILLAGER_OUTPOST, 0.05F, 1, QUALITY_TREASURE);
		registerTargeted("verdict", LootTables.BASTION_TREASURE, 0.05F, 1, QUALITY_TREASURE);
		registerTargeted("verdict", LootTables.BURIED_TREASURE, 0.04F, 1, QUALITY_TREASURE);

		registerTargeted("arrowfall", LootTables.END_CITY_TREASURE, 0.04F, 2, QUALITY_TREASURE);
		registerTargeted("arrowfall", LootTables.ANCIENT_CITY, 0.04F, 2, QUALITY_TREASURE);
		registerTargeted("arrowfall", LootTables.WOODLAND_MANSION, 0.03F, 2, QUALITY_TREASURE);

		registerTargeted("mutual_destruction", LootTables.SIMPLE_DUNGEON, 0.08F, 1, QUALITY_COMMON);
		registerTargeted("mutual_destruction", LootTables.ABANDONED_MINESHAFT, 0.06F, 1, QUALITY_COMMON);
		registerTargeted("mutual_destruction", LootTables.VILLAGE_WEAPONSMITH, 0.06F, 1, QUALITY_COMMON);

		registerTargeted("wildfire", LootTables.NETHER_BRIDGE, 0.05F, 1, QUALITY_COMMON);
		registerTargeted("wildfire", LootTables.BASTION_TREASURE, 0.04F, 1, QUALITY_COMMON);

		registerTargeted("benevolent_strike", LootTables.VILLAGE_WEAPONSMITH, 0.06F, 1, QUALITY_COMMON);
		registerTargeted("benevolent_strike", LootTables.PILLAGER_OUTPOST, 0.05F, 1, QUALITY_COMMON);
		registerTargeted("righteous_cleave", LootTables.VILLAGE_WEAPONSMITH, 0.06F, 1, QUALITY_COMMON);
		registerTargeted("righteous_cleave", LootTables.PILLAGER_OUTPOST, 0.05F, 1, QUALITY_COMMON);

		registerTargeted("intimidation", LootTables.WOODLAND_MANSION, 0.06F, 1, QUALITY_TREASURE);
		registerTargeted("intimidation", LootTables.PILLAGER_OUTPOST, 0.05F, 1, QUALITY_TREASURE);
		registerTargeted("intimidation", LootTables.ANCIENT_CITY, 0.05F, 1, QUALITY_TREASURE);
		registerTargeted("intimidation", LootTables.END_CITY_TREASURE, 0.05F, 1, QUALITY_TREASURE);

		registerTargeted("lightning_rod", LootTables.END_CITY_TREASURE, 0.05F, 1, QUALITY_TREASURE);

		registerTargeted("scavenger", LootTables.PILLAGER_OUTPOST, 0.04F, 4, QUALITY_COMMON);
		registerTargeted("scavenger", LootTables.VILLAGE_FLETCHER, 0.04F, 4, QUALITY_COMMON);

		registerTargeted("disarm", LootTables.ANCIENT_CITY, 0.06F, 1, QUALITY_TREASURE);
		registerTargeted("disarm", LootTables.END_CITY_TREASURE, 0.05F, 1, QUALITY_TREASURE);
		registerTargeted("disarm", LootTables.BASTION_TREASURE, 0.05F, 1, QUALITY_TREASURE);
	}

	private static void registerTargeted(String enchantment, String lootTable, float chance, int weight, int quality) {
		MerlinApi.loot().register(LootInjectionBuilder.create()
				.toTables(lootTable)
				.asBook()
				.withEnchantments(PracticalEnchantments.MOD_ID + ":" + enchantment)
				.chance(chance)
				.weight(weight)
				.quality(quality));
	}

	public static void registerEventCallbacks() {
		if (callbacksRegistered) {
			return;
		}
		callbacksRegistered = true;
		EnchantmentEventRegistrar registrar = EnchantmentEventRegistrar.INSTANCE;
		FlightEnchantment.registerCallbacks(registrar);
		PeFlightWatcher.register();
		LumberjackEnchantment.registerCallbacks(registrar);
		PowerfulEnchantment.registerCallbacks(registrar);
		BrightEnchantment.registerCallbacks(registrar);
		DestructionEnchantment.registerCallbacks(registrar);
		IncinerateEnchantment.registerCallbacks(registrar);
		AerialHasteEnchantment.registerCallbacks(registrar);
		BeheadingEnchantment.registerCallbacks(registrar);
		VenomEnchantment.registerCallbacks(registrar);
		TraumaEnchantment.registerCallbacks(registrar);
		WitherAspectEnchantment.registerCallbacks(registrar);
		FrenzyEnchantment.registerCallbacks(registrar);
		ExecuteEnchantment.registerCallbacks(registrar);
		SoulSiphonEnchantment.registerCallbacks(registrar);
		PenetrationEnchantment.registerCallbacks(registrar);
		ObsidianWalkerEnchantment.registerCallbacks(registrar);
		ZeusPoseidonEnchantment.registerCallbacks(registrar);
		VerdictEnchantment.registerCallbacks(registrar);
		PointBlankEnchantment.registerCallbacks(registrar);
		SniperEnchantment.registerCallbacks(registrar);
		ArrowfallEnchantment.registerCallbacks(registrar);
		MutualDestructionEnchantment.registerCallbacks(registrar);
		WildfireEnchantment.registerCallbacks(registrar);
		BenevolentStrikeEnchantment.registerCallbacks(registrar);
		RighteousCleaveEnchantment.registerCallbacks(registrar);
		IntimidationEnchantment.registerCallbacks(registrar);
		LightningRodEnchantment.registerCallbacks(registrar);
		ScavengerEnchantment.registerCallbacks(registrar);
		DisarmEnchantment.registerCallbacks(registrar);
		LinkedEnchantments.registerCallbacks(registrar);
	}

	private static void registerLoot(int quality, float chance, String lootTable) {
		registerLoot(quality, chance, 1, lootTable);
	}

	private static void registerLoot(int quality, float chance, int weight, String lootTable) {
		MerlinApi.loot().register(LootInjectionBuilder.create()
			.toTables(lootTable)
			.asRandomBook()
			.chance(chance)
			.weight(weight)
			.quality(quality));
	}

	public static Enchantment resolveEnchantment(String id) {
		ResourceLocation enchantId = new ResourceLocation(id);
		Enchantment enchantment = net.minecraft.core.registries.BuiltInRegistries.ENCHANTMENT.get(enchantId);
		if (enchantment == null) {
			throw new IllegalStateException("Practical Enchantments: 附魔未注册: " + id);
		}
		return enchantment;
	}
}
