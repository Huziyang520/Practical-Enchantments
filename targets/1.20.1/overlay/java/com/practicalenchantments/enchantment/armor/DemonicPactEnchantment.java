// 恶魔交易附魔 - 胸甲 Ⅲ 级（宝藏）。

package com.practicalenchantments.enchantment.armor;

import com.practicalenchantments.config.Tunables;
import com.practicalenchantments.PracticalEnchantments;
import com.practicalenchantments.content.AmuletSupport;
import com.huziyang520.merlinlib.api.MerlinApi;
import com.huziyang520.merlinlib.api.PlayerDeathApi;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;

public final class DemonicPactEnchantment {
	public static final String ID = PracticalEnchantments.MOD_ID + ":demonic_pact";
	private static final ConcurrentHashMap<UUID, Long> LAST_TRIGGER = new ConcurrentHashMap<>();
	private static Enchantment ENCHANTMENT;

	private DemonicPactEnchantment() {
	}

	public static boolean trySave(ServerPlayer player, DamageSource source) {
		Enchantment enchantment = enchantment();
		if (enchantment == null) {
			return false;
		}
		int level = AmuletSupport.wornLevel(player, enchantment);
		if (level <= 0) {
			return false;
		}

		if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			return false;
		}

		long now = player.level().getGameTime();
		Long last = LAST_TRIGGER.get(player.getUUID());
		if (last != null && now - last < Tunables.secondsToTicks(Tunables.demonicPactCooldownSeconds())) {
			return false;
		}

		int cost = Tunables.demonicPactCost(level);
		if (countEmeralds(player) < cost) {
			return false;
		}
		consumeEmeralds(player, cost);
		int darknessTicks = Tunables.demonicPactDarknessTicks(level);
		MerlinApi.playerDeath().resurrect(player, new PlayerDeathApi.ResurrectionOptions(
				darknessTicks,
				Tunables.secondsToTicks(Tunables.deathSaveRegenSeconds()),
				Tunables.deathSaveRegenAmplifier(),
				Tunables.secondsToTicks(Tunables.deathSaveAbsorptionSeconds()),
				Tunables.deathSaveAbsorptionAmplifier(),
				Tunables.secondsToTicks(Tunables.deathSaveFireResistanceSeconds())));
		LAST_TRIGGER.put(player.getUUID(), now);
		return true;
	}

	private static int countEmeralds(ServerPlayer player) {
		int count = 0;

		for (ItemStack stack : player.getInventory().items) {
			if (!stack.isEmpty() && stack.is(Items.EMERALD)) {
				count += stack.getCount();
			}
		}
		return count;
	}

	private static void consumeEmeralds(ServerPlayer player, int amount) {
		int remaining = amount;
		var items = player.getInventory().items;
		for (int i = 0; i < items.size() && remaining > 0; i++) {
			ItemStack stack = items.get(i);
			if (stack.isEmpty() || !stack.is(Items.EMERALD)) {
				continue;
			}
			int take = Math.min(remaining, stack.getCount());
			stack.shrink(take);
			remaining -= take;
		}
	}
	private static Enchantment enchantment() {
		Enchantment cached = ENCHANTMENT;
		if (cached == null) {
			cached = PracticalEnchantments.resolveEnchantment(ID);
			ENCHANTMENT = cached;
		}
		return cached;
	}
}
