// Practical Enchantments 模组入口（前置：MerlinLib）。

package com.practicalenchantments;

import com.huziyang520.merlinlib.api.LootInjectionBuilder;
import com.huziyang520.merlinlib.api.LootTables;
import com.huziyang520.merlinlib.api.MerlinApi;
import com.huziyang520.merlinlib.event.EnchantmentEventRegistrar;
import com.practicalenchantments.advancement.PeAdvancementTriggers;
import com.practicalenchantments.advancement.PeFlightWatcher;
import com.practicalenchantments.config.PracticalConfig;
import com.practicalenchantments.PeServerRuntime;
import com.practicalenchantments.content.AmuletScanSource;
import com.practicalenchantments.content.AmuletLoot;
import com.practicalenchantments.content.BleedContent;
import com.practicalenchantments.content.BookBagLoot;
import com.practicalenchantments.content.IlluminationLight;
import com.practicalenchantments.content.DizzinessContent;
import com.practicalenchantments.content.SuperArmorContent;
import com.practicalenchantments.content.PanicContent;
import com.practicalenchantments.content.PeContent;
import com.practicalenchantments.content.PeEvolution;
import com.practicalenchantments.content.RotContent;
import com.practicalenchantments.content.SandevistanSound;
import com.practicalenchantments.content.TreasureEnchantLoot;
import com.practicalenchantments.content.WrathContent;
import com.practicalenchantments.enchantment.armor.AerialHasteEnchantment;
import com.practicalenchantments.enchantment.armor.AnimismEnchantment;
import com.practicalenchantments.enchantment.armor.BrightEnchantment;
import com.practicalenchantments.enchantment.armor.DemonicPactEnchantment;
import com.practicalenchantments.enchantment.armor.FlightEnchantment;
import com.practicalenchantments.enchantment.armor.IntimidationEnchantment;
import com.practicalenchantments.enchantment.armor.LightningRodEnchantment;
import com.practicalenchantments.enchantment.armor.MutualDestructionEnchantment;
import com.practicalenchantments.enchantment.armor.ObsidianWalkerEnchantment;
import com.practicalenchantments.enchantment.armor.PropulsionEnchantment;
import com.practicalenchantments.enchantment.armor.SandevistanEnchantment;
import com.practicalenchantments.enchantment.armor.WildfireEnchantment;
import com.practicalenchantments.enchantment.linked.LinkedEnchantments;
import com.practicalenchantments.enchantment.support.AiRules;
import com.practicalenchantments.enchantment.tool.DestructionEnchantment;
import com.practicalenchantments.enchantment.tool.LumberjackEnchantment;
import com.practicalenchantments.enchantment.weapon.ArrowfallEnchantment;
import com.practicalenchantments.enchantment.weapon.BeheadingEnchantment;
import com.practicalenchantments.enchantment.weapon.BenevolentStrikeEnchantment;
import com.practicalenchantments.enchantment.weapon.ButcherEnchantment;
import com.practicalenchantments.enchantment.weapon.DisarmEnchantment;
import com.practicalenchantments.enchantment.weapon.ExecuteEnchantment;
import com.practicalenchantments.enchantment.weapon.DimensionalExtractionEnchantment;
import com.practicalenchantments.enchantment.weapon.FrenzyEnchantment;
import com.practicalenchantments.enchantment.weapon.HeavyBlowEnchantment;
import com.practicalenchantments.enchantment.weapon.IncinerateEnchantment;
import com.practicalenchantments.enchantment.weapon.LifeStealEnchantment;
import com.practicalenchantments.enchantment.weapon.MomentumEnchantment;
import com.practicalenchantments.enchantment.weapon.PenetrationEnchantment;
import com.practicalenchantments.enchantment.weapon.PointBlankEnchantment;
import com.practicalenchantments.enchantment.weapon.PowerfulEnchantment;
import com.practicalenchantments.enchantment.weapon.ProvocationEnchantment;
import com.practicalenchantments.enchantment.weapon.RighteousCleaveEnchantment;
import com.practicalenchantments.enchantment.weapon.ScavengerEnchantment;
import com.practicalenchantments.enchantment.weapon.SmashingEnchantment;
import com.practicalenchantments.enchantment.weapon.SniperEnchantment;
import com.practicalenchantments.enchantment.weapon.SoulSiphonEnchantment;
import com.practicalenchantments.enchantment.weapon.ThorEnchantment;
import com.practicalenchantments.enchantment.weapon.TorchbearerEnchantment;
import com.practicalenchantments.enchantment.weapon.TraumaEnchantment;
import com.practicalenchantments.enchantment.weapon.VenomEnchantment;
import com.practicalenchantments.enchantment.weapon.VerdictEnchantment;
import com.practicalenchantments.enchantment.weapon.WitherAspectEnchantment;
import com.practicalenchantments.enchantment.weapon.ZeusPoseidonEnchantment;
import com.practicalenchantments.migration.PeLegacyMigration;
import com.practicalenchantments.notice.MerlinLibNotice;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class PracticalEnchantments {
	public static final String MOD_ID = "practical_enchantments";
	private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	private static final int QUALITY_COMMON = 0;
	private static final int QUALITY_RARE = 1;
	private static final int QUALITY_TREASURE = 2;
	private static boolean lootRegistered;
	private static boolean callbacksRegistered;

	private PracticalEnchantments() {
	}

	public static void info(String message, Object... arguments) {
		LOGGER.info(message, arguments);
	}

	public static void bootstrap() {
		MerlinLibNotice.registerEarly();
		PracticalConfig.load();
		PeContent.register();
		PropulsionEnchantment.registerEnchantability();
		BleedContent.register();
		RotContent.register();
		PanicContent.register();
		DizzinessContent.register();
		SuperArmorContent.register();
		SandevistanSound.register();
		AmuletScanSource.register();
		LinkedEnchantments.registerContent();
		WrathContent.register();
		PeEvolution.register();
		AmuletLoot.register();
		BookBagLoot.register();
		DimensionalExtractionEnchantment.registerData();
		registerLootInjections();

		MerlinApi.lifecycle().onServerStarted(server -> {
			MerlinLibNotice.register();
			PeContent.cacheEvolutionBookIcon(server.registryAccess());
			registerEventCallbacks(server.registryAccess());
			AiRules.register(server.registryAccess());
			PeServerRuntime.install();
			PeLegacyMigration.onServerStarted(server);
		});
		MerlinApi.lifecycle().onPlayerJoin(PeLegacyMigration::onPlayerJoin);
		MerlinApi.lifecycle().onPlayerJoin(PeAdvancementTriggers::onPlayerJoin);
		MerlinApi.lifecycle().onServerStopping(IlluminationLight::clearAll);
	}

	public static void registerLootInjections() {
		if (lootRegistered) {
			return;
		}
		try {
			registerAllLoot();
			lootRegistered = true;
		} catch (RuntimeException error) {
			LOGGER.error("[PracticalEnchantments] 战利品注入注册失败，下次开服会重试", error);
		}
	}

	private static void registerAllLoot() {
		registerLoot(QUALITY_TREASURE, 0.12F, "minecraft:chests/woodland_mansion");
		registerLoot(QUALITY_TREASURE, 0.10F, "minecraft:chests/bastion_treasure");
		registerLoot(QUALITY_TREASURE, 0.10F, "minecraft:chests/stronghold_library");
		registerLoot(QUALITY_TREASURE, 0.08F, "minecraft:chests/end_city_treasure");
		registerLoot(QUALITY_TREASURE, 0.08F, "minecraft:chests/pillager_outpost");
		registerLoot(QUALITY_COMMON, 0.16F, LootTables.SIMPLE_DUNGEON);
		registerLoot(QUALITY_COMMON, 0.16F, LootTables.ABANDONED_MINESHAFT);
		registerLoot(QUALITY_COMMON, 0.14F, LootTables.VILLAGE_WEAPONSMITH);
		registerLoot(QUALITY_COMMON, 0.12F, LootTables.PILLAGER_OUTPOST);
		registerLoot(QUALITY_COMMON, 0.12F, LootTables.DESERT_PYRAMID);
		registerLoot(QUALITY_COMMON, 0.10F, LootTables.JUNGLE_TEMPLE);
		registerLoot(QUALITY_COMMON, 0.10F, LootTables.WOODLAND_MANSION);
		registerLoot(QUALITY_COMMON, 0.08F, LootTables.SHIPWRECK_TREASURE);
		registerLoot(QUALITY_COMMON, 0.12F, LootTables.TRIAL_CHAMBERS_REWARD_COMMON);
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
		registerLoot(QUALITY_RARE, 0.10F, "minecraft:chests/jungle_temple");
		registerLoot(QUALITY_RARE, 0.10F, "minecraft:chests/shipwreck_treasure");
		registerLoot(QUALITY_RARE, 0.08F, "minecraft:chests/desert_pyramid");
		registerLoot(QUALITY_RARE, 0.06F, "minecraft:chests/simple_dungeon");
		registerLoot(QUALITY_COMMON, 0.10F, "minecraft:chests/igloo_chest");
		registerLoot(QUALITY_COMMON, 0.10F, "minecraft:chests/shipwreck_supply");
		registerLoot(QUALITY_COMMON, 0.06F, "minecraft:chests/simple_dungeon");
		registerLoot(QUALITY_COMMON, 0.06F, "minecraft:chests/abandoned_mineshaft");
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
		registerLoot(QUALITY_TREASURE, 0.15F, "minecraft:chests/abandoned_camp_common_chest");
		registerTwoPointZeroLoot();
		registerAnimismLoot();
		registerChainJumpLoot();
		registerTwoPointSixLoot();
		registerButcherLoot();
		registerToleranceMomentumLoot();
		TreasureEnchantLoot.register();
	}

	private static void registerButcherLoot() {
		registerTargeted("butcher", LootTables.SIMPLE_DUNGEON, 0.08F, 1, QUALITY_COMMON);
		registerTargeted("butcher", LootTables.ABANDONED_MINESHAFT, 0.08F, 1, QUALITY_COMMON);
		registerTargeted("butcher", LootTables.VILLAGE_BUTCHER, 0.12F, 1, QUALITY_COMMON);
		registerTargeted("butcher", LootTables.VILLAGE_TANNERY, 0.08F, 1, QUALITY_COMMON);
		registerTargeted("butcher", LootTables.SHIPWRECK_SUPPLY, 0.06F, 1, QUALITY_COMMON);
		registerTargeted("butcher", LootTables.PILLAGER_OUTPOST, 0.06F, 1, QUALITY_COMMON);
	}


	private static void registerToleranceMomentumLoot() {
		registerTargeted("tolerance", LootTables.SIMPLE_DUNGEON, 0.08F, 1, QUALITY_COMMON);
		registerTargeted("tolerance", LootTables.ABANDONED_MINESHAFT, 0.08F, 1, QUALITY_COMMON);
		registerTargeted("tolerance", LootTables.VILLAGE_WEAPONSMITH, 0.10F, 1, QUALITY_COMMON);
		registerTargeted("tolerance", LootTables.PILLAGER_OUTPOST, 0.06F, 1, QUALITY_COMMON);
		registerTargeted("tolerance", LootTables.SHIPWRECK_TREASURE, 0.05F, 1, QUALITY_COMMON);
		registerTargeted("momentum", LootTables.SIMPLE_DUNGEON, 0.06F, 1, QUALITY_COMMON);
		registerTargeted("momentum", LootTables.ABANDONED_MINESHAFT, 0.06F, 1, QUALITY_COMMON);
		registerTargeted("momentum", LootTables.STRONGHOLD_CORRIDOR, 0.05F, 1, QUALITY_COMMON);
		registerTargeted("momentum", LootTables.WOODLAND_MANSION, 0.05F, 1, QUALITY_COMMON);
		registerTargeted("momentum", LootTables.PILLAGER_OUTPOST, 0.05F, 1, QUALITY_COMMON);
		registerTargeted("momentum", LootTables.BASTION_TREASURE, 0.05F, 1, QUALITY_COMMON);
		registerFeedbackLoot();
	}

	private static void registerFeedbackLoot() {
		registerTargeted("feedback", LootTables.SIMPLE_DUNGEON, 0.06F, 1, QUALITY_COMMON);
		registerTargeted("feedback", LootTables.ABANDONED_MINESHAFT, 0.06F, 1, QUALITY_COMMON);
		registerTargeted("feedback", LootTables.WOODLAND_MANSION, 0.05F, 1, QUALITY_COMMON);
		registerTargeted("feedback", LootTables.PILLAGER_OUTPOST, 0.05F, 1, QUALITY_COMMON);
	}

	private static void registerTwoPointSixLoot() {
		registerTargeted("dimensional_extraction", LootTables.SIMPLE_DUNGEON, 0.08F, 1, QUALITY_COMMON);
		registerTargeted("dimensional_extraction", LootTables.ABANDONED_MINESHAFT, 0.07F, 1, QUALITY_COMMON);
		registerTargeted("dimensional_extraction", LootTables.STRONGHOLD_CORRIDOR, 0.06F, 1, QUALITY_COMMON);
		registerTargeted("dimensional_extraction", LootTables.DESERT_PYRAMID, 0.06F, 1, QUALITY_COMMON);
		registerTargeted("dimensional_extraction", LootTables.JUNGLE_TEMPLE, 0.06F, 1, QUALITY_COMMON);
		registerTargeted("dimensional_extraction", LootTables.WOODLAND_MANSION, 0.06F, 1, QUALITY_COMMON);
		registerTargeted("dimensional_extraction", LootTables.PILLAGER_OUTPOST, 0.05F, 1, QUALITY_COMMON);
		registerTargeted("dimensional_extraction", LootTables.BASTION_TREASURE, 0.05F, 1, QUALITY_COMMON);
		registerTargeted("illumination", LootTables.SIMPLE_DUNGEON, 0.07F, 1, QUALITY_COMMON);
		registerTargeted("illumination", LootTables.ABANDONED_MINESHAFT, 0.08F, 1, QUALITY_COMMON);
		registerTargeted("illumination", LootTables.VILLAGE_TEMPLE, 0.08F, 1, QUALITY_COMMON);
		registerTargeted("illumination", LootTables.IGLOO_CHEST, 0.06F, 1, QUALITY_COMMON);
		registerTargeted("illumination", LootTables.STRONGHOLD_CORRIDOR, 0.05F, 1, QUALITY_COMMON);
		registerTargeted("illumination", LootTables.UNDERWATER_RUIN_BIG, 0.06F, 1, QUALITY_COMMON);
		registerTargeted("illumination", LootTables.ANCIENT_CITY, 0.05F, 1, QUALITY_TREASURE);
		registerTargeted("torchbearer", LootTables.SIMPLE_DUNGEON, 0.08F, 1, QUALITY_COMMON);
		registerTargeted("torchbearer", LootTables.ABANDONED_MINESHAFT, 0.09F, 1, QUALITY_COMMON);
		registerTargeted("torchbearer", LootTables.PILLAGER_OUTPOST, 0.07F, 1, QUALITY_COMMON);
		registerTargeted("torchbearer", LootTables.WOODLAND_MANSION, 0.06F, 1, QUALITY_COMMON);
		registerTargeted("torchbearer", LootTables.VILLAGE_FLETCHER, 0.08F, 1, QUALITY_COMMON);
		registerTargeted("torchbearer", LootTables.SHIPWRECK_TREASURE, 0.06F, 1, QUALITY_COMMON);
		registerTargeted("torchbearer", LootTables.NETHER_BRIDGE, 0.06F, 1, QUALITY_COMMON);
	}

	private static void registerAnimismLoot() {
		registerTargeted("animism", LootTables.SIMPLE_DUNGEON, 0.08F, 1, QUALITY_COMMON);
		registerTargeted("animism", LootTables.ABANDONED_MINESHAFT, 0.08F, 1, QUALITY_COMMON);
		registerTargeted("animism", LootTables.STRONGHOLD_CORRIDOR, 0.06F, 1, QUALITY_COMMON);
		registerTargeted("animism", LootTables.STRONGHOLD_CROSSING, 0.06F, 1, QUALITY_COMMON);
		registerTargeted("animism", LootTables.DESERT_PYRAMID, 0.06F, 1, QUALITY_COMMON);
		registerTargeted("animism", LootTables.JUNGLE_TEMPLE, 0.06F, 1, QUALITY_COMMON);
		registerTargeted("animism", LootTables.WOODLAND_MANSION, 0.06F, 1, QUALITY_COMMON);
		registerTargeted("animism", LootTables.PILLAGER_OUTPOST, 0.06F, 1, QUALITY_COMMON);
		registerTargeted("animism", LootTables.SHIPWRECK_TREASURE, 0.05F, 1, QUALITY_COMMON);
		registerTargeted("animism", LootTables.UNDERWATER_RUIN_BIG, 0.06F, 1, QUALITY_COMMON);
		registerTargeted("animism", LootTables.RUINED_PORTAL, 0.05F, 1, QUALITY_COMMON);
		registerTargeted("animism", LootTables.IGLOO_CHEST, 0.05F, 1, QUALITY_COMMON);
		registerTargeted("animism", LootTables.VILLAGE_WEAPONSMITH, 0.05F, 1, QUALITY_COMMON);
		registerTargeted("animism", LootTables.VILLAGE_TOOLSMITH, 0.04F, 1, QUALITY_COMMON);
		registerTargeted("animism", LootTables.VILLAGE_ARMORER, 0.04F, 1, QUALITY_COMMON);
		registerTargeted("animism", LootTables.VILLAGE_TEMPLE, 0.04F, 1, QUALITY_COMMON);
	}

	private static void registerChainJumpLoot() {
		registerTargeted("chain_jump", LootTables.SIMPLE_DUNGEON, 0.08F, 1, QUALITY_COMMON);
		registerTargeted("chain_jump", LootTables.ABANDONED_MINESHAFT, 0.08F, 1, QUALITY_COMMON);
		registerTargeted("chain_jump", LootTables.STRONGHOLD_CORRIDOR, 0.06F, 1, QUALITY_COMMON);
		registerTargeted("chain_jump", LootTables.DESERT_PYRAMID, 0.06F, 1, QUALITY_COMMON);
		registerTargeted("chain_jump", LootTables.JUNGLE_TEMPLE, 0.06F, 1, QUALITY_COMMON);
		registerTargeted("chain_jump", LootTables.WOODLAND_MANSION, 0.06F, 1, QUALITY_COMMON);
		registerTargeted("chain_jump", LootTables.PILLAGER_OUTPOST, 0.06F, 1, QUALITY_COMMON);
		registerTargeted("chain_jump", LootTables.SHIPWRECK_TREASURE, 0.05F, 1, QUALITY_COMMON);
		registerTargeted("chain_jump", LootTables.VILLAGE_WEAPONSMITH, 0.05F, 1, QUALITY_COMMON);
		registerTargeted("chain_jump", LootTables.VILLAGE_ARMORER, 0.05F, 1, QUALITY_COMMON);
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

		registerTargeted("propulsion", LootTables.SHIPWRECK_TREASURE, 0.10F, 1, QUALITY_RARE);
		registerTargeted("propulsion", LootTables.BURIED_TREASURE, 0.08F, 1, QUALITY_RARE);
		registerTargeted("propulsion", LootTables.UNDERWATER_RUIN_BIG, 0.08F, 1, QUALITY_COMMON);

		registerTargeted("disarm", LootTables.ANCIENT_CITY, 0.06F, 1, QUALITY_TREASURE);
		registerTargeted("disarm", LootTables.END_CITY_TREASURE, 0.05F, 1, QUALITY_TREASURE);
		registerTargeted("disarm", LootTables.BASTION_TREASURE, 0.05F, 1, QUALITY_TREASURE);
	}

	private static void registerTargeted(String enchantment, String lootTable, float chance, int weight, int quality) {
		MerlinApi.loot().registerEnchantedBook(MOD_ID + ":" + enchantment, chance, weight, quality, lootTable);
	}

	public static void registerEventCallbacks(HolderLookup.Provider registries) {
		if (callbacksRegistered) {
			return;
		}
		callbacksRegistered = true;
		EnchantmentEventRegistrar registrar = EnchantmentEventRegistrar.INSTANCE;
		FlightEnchantment.registerCallbacks(registrar, registries);
		PeFlightWatcher.register();
		LumberjackEnchantment.registerCallbacks(registrar, registries);
		PowerfulEnchantment.registerCallbacks(registrar, registries);
		BrightEnchantment.registerCallbacks(registrar, registries);
		DestructionEnchantment.registerCallbacks(registrar, registries);
		IncinerateEnchantment.registerCallbacks(registrar, registries);
		AerialHasteEnchantment.registerCallbacks(registrar, registries);
		BeheadingEnchantment.registerCallbacks(registrar, registries);
		VenomEnchantment.registerCallbacks(registrar, registries);
		TraumaEnchantment.registerCallbacks(registrar, registries);
		WitherAspectEnchantment.registerCallbacks(registrar, registries);
		FrenzyEnchantment.registerCallbacks(registrar, registries);
		ExecuteEnchantment.registerCallbacks(registrar, registries);
		SoulSiphonEnchantment.registerCallbacks(registrar, registries);
		PenetrationEnchantment.registerCallbacks(registrar, registries);
		ObsidianWalkerEnchantment.registerCallbacks(registrar, registries);
		HeavyBlowEnchantment.registerCallbacks(registries);
		DemonicPactEnchantment.register(registries);
		LinkedEnchantments.registerCallbacks(registrar, registries);
		ZeusPoseidonEnchantment.registerCallbacks(registrar, registries);
		VerdictEnchantment.registerCallbacks(registrar, registries);
		PointBlankEnchantment.registerCallbacks(registrar, registries);
		SniperEnchantment.registerCallbacks(registrar, registries);
		ArrowfallEnchantment.registerCallbacks(registrar, registries);
		MutualDestructionEnchantment.registerCallbacks(registrar, registries);
		WildfireEnchantment.registerCallbacks(registrar, registries);
		BenevolentStrikeEnchantment.registerCallbacks(registrar, registries);
		RighteousCleaveEnchantment.registerCallbacks(registrar, registries);
		IntimidationEnchantment.registerCallbacks(registrar, registries);
		LightningRodEnchantment.registerCallbacks(registrar, registries);
		ScavengerEnchantment.registerCallbacks(registrar, registries);
		DisarmEnchantment.registerCallbacks(registrar, registries);
		ThorEnchantment.register(registries);
		SandevistanEnchantment.registerCallbacks(registrar, registries);
		AnimismEnchantment.registerCallbacks(registrar, registries);
		DimensionalExtractionEnchantment.registerCallbacks(registrar, registries);
		ButcherEnchantment.registerCallbacks(registrar, registries);
		TorchbearerEnchantment.registerCallbacks(registrar, registries);
		MomentumEnchantment.registerCallbacks(registrar, registries);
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

	public static Holder<Enchantment> resolveEnchantment(HolderLookup.Provider registries, String id) {
		Identifier enchantId = Identifier.parse(id);
		ResourceKey<Enchantment> resourceKey = ResourceKey.create(Registries.ENCHANTMENT, enchantId);
		return registries.lookupOrThrow(Registries.ENCHANTMENT)
			.get(resourceKey)
			.orElseThrow(() -> new IllegalStateException("Practical Enchantments: 附魔未注册: " + id));
	}
}
