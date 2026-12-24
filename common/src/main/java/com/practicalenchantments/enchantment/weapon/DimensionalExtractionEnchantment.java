// 异次元撷取：击杀生物时按数据包规则概率掉落额外物品。

package com.practicalenchantments.enchantment.weapon;

import com.huziyang520.merlinlib.api.MerlinApi;
import com.huziyang520.merlinlib.event.BuiltInEvents;
import com.huziyang520.merlinlib.event.EnchantmentContext;
import com.huziyang520.merlinlib.event.EnchantmentEventRegistrar;
import com.practicalenchantments.PracticalEnchantments;
import com.practicalenchantments.config.Tunables;
import com.practicalenchantments.support.EnchantmentLevels;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

public final class DimensionalExtractionEnchantment {
	public static final String ID = PracticalEnchantments.MOD_ID + ":dimensional_extraction";
	public static final String DIRECTORY = "dimensional_extraction";
	private static volatile List<ExtractionDrop> drops = List.of();

	private DimensionalExtractionEnchantment() {
	}

	public static void registerData() {
		MerlinApi.data().register(DIRECTORY, ExtractionDrop.CODEC,
				loaded -> drops = List.copyOf(loaded.values()));
	}

	public static void registerCallbacks(EnchantmentEventRegistrar registrar, HolderLookup.Provider registries) {
		registrar.register(PracticalEnchantments.resolveEnchantment(registries, ID),
				BuiltInEvents.POST_KILL, DimensionalExtractionEnchantment::onKill);
	}

	private static void onKill(BuiltInEvents.PostKillEvent event, EnchantmentContext context) {
		if (event.killer().isSpectator()) {
			return;
		}
		LivingEntity victim = event.victim();
		ExtractionDrop chosen = pick(victim);
		if (chosen == null) {
			return;
		}
		if (victim.getRandom().nextDouble() >= effectiveChance(event.killer(), victim, chosen)) {
			return;
		}
		ItemStack drop = chosen.createStack(victim, event.level().registryAccess());
		if (drop.isEmpty()) {
			return;
		}
		MerlinApi.drops().dropAtDeath(event.level(), victim.position(), drop, victim);
	}

	private static ExtractionDrop pick(LivingEntity victim) {
		List<ExtractionDrop> matched = new ArrayList<>();
		int total = 0;
		for (ExtractionDrop drop : drops) {
			if (drop.matches(victim)) {
				matched.add(drop);
				total += drop.effectiveWeight();
			}
		}
		if (matched.isEmpty()) {
			return null;
		}
		int roll = victim.getRandom().nextInt(total);
		for (ExtractionDrop drop : matched) {
			roll -= drop.effectiveWeight();
			if (roll < 0) {
				return drop;
			}
		}
		return matched.get(matched.size() - 1);
	}

	/** 旧逐生物概率配置优先生效；未配置的生物沿用数据包条目里的 chance。 */
	private static double effectiveChance(LivingEntity killer, LivingEntity victim, ExtractionDrop drop) {
		int percent = configuredChancePercent(victim);
		double base = percent < 0 ? drop.chance() : percent / 100.0D;
		return Math.min(1.0D, base * lootingBonus(killer));
	}

	private static double lootingBonus(LivingEntity killer) {
		if (!(killer instanceof Player player)) {
			return 1.0D;
		}
		int looting = EnchantmentLevels.ofFull(player.getMainHandItem(), "minecraft:looting");
		return looting <= 0 ? 1.0D : 1.0D + 0.2D * looting;
	}

	private static int configuredChancePercent(LivingEntity victim) {
		var key = victim.getType().builtInRegistryHolder().unwrapKey();
		String id = key.isPresent() ? key.get().identifier().toString() : "";
		return switch (id) {
			case "minecraft:villager" -> Tunables.dimensionalExtractionVillagerChancePercent();
			case "minecraft:pig" -> Tunables.dimensionalExtractionPigChancePercent();
			case "minecraft:chicken" -> Tunables.dimensionalExtractionChickenChancePercent();
			case "minecraft:sheep" -> Tunables.dimensionalExtractionSheepChancePercent();
			case "minecraft:wither" -> Tunables.dimensionalExtractionWitherChancePercent();
			case "minecraft:blaze" -> Tunables.dimensionalExtractionBlazeChancePercent();
			case "minecraft:zombie" -> Tunables.dimensionalExtractionZombieChancePercent();
			case "minecraft:piglin" -> Tunables.dimensionalExtractionPiglinChancePercent();
			case "minecraft:zombified_piglin" -> Tunables.dimensionalExtractionZombifiedPiglinChancePercent();
			case "minecraft:warden" -> Tunables.dimensionalExtractionWardenChancePercent();
			case "minecraft:drowned" -> Tunables.dimensionalExtractionDrownedChancePercent();
			case "minecraft:iron_golem" -> Tunables.dimensionalExtractionIronGolemChancePercent();
			case "minecraft:copper_golem" -> Tunables.dimensionalExtractionCopperGolemChancePercent();
			case "minecraft:snow_golem" -> Tunables.dimensionalExtractionSnowGolemChancePercent();
			default -> -1;
		};
	}
}
