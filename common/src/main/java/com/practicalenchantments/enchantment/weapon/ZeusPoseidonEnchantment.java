// 宙斯与波塞冬：三叉戟命中生物即召雷，不再要求雷雨；窗口内连续召雷可把天气变成雷暴。
// 只从进化附魔台获得，与引雷互斥。命中入口由投掷三叉戟的实体命中注入直接调用。

package com.practicalenchantments.enchantment.weapon;

import com.huziyang520.merlinlib.api.MerlinApi;
import com.huziyang520.merlinlib.event.EnchantmentEventRegistrar;
import com.practicalenchantments.PracticalEnchantments;
import com.practicalenchantments.config.Tunables;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

public final class ZeusPoseidonEnchantment {
	public static final String ID = PracticalEnchantments.MOD_ID + ":zeus_poseidon";
	private static final int TICKS_PER_SECOND = 20;
	private static final String STORM_COOLDOWN = "zeus_poseidon_storm";
	private static final Map<UUID, Deque<Long>> RECENT_STRIKES = new ConcurrentHashMap<>();
	private static Holder<Enchantment> holder;

	private ZeusPoseidonEnchantment() {
	}

	public static void registerCallbacks(EnchantmentEventRegistrar registrar, HolderLookup.Provider registries) {
		holder = PracticalEnchantments.resolveEnchantment(registries, ID);
	}

	/** Called from the thrown-trident entity-hit injection. */
	public static void onTridentHit(ServerLevel level, LivingEntity attacker, LivingEntity target, ItemStack weapon) {
		Holder<Enchantment> enchantment = holder;
		if (enchantment == null || target == null || weapon == null || weapon.isEmpty()
				|| weapon.getEnchantments().getLevel(enchantment) <= 0) {
			return;
		}
		if (Tunables.zeusRequireSky() && !level.canSeeSky(target.blockPosition())) {
			return;
		}
		LightningBolt bolt = EntityTypes.LIGHTNING_BOLT.spawn(level, target.blockPosition(), EntitySpawnReason.TRIGGERED);
		if (bolt != null && attacker instanceof ServerPlayer player) {
			bolt.setCause(player);
		}
		countStrike(level, attacker);
	}

	private static void countStrike(ServerLevel level, LivingEntity attacker) {
		if (attacker == null) {
			return;
		}
		long now = level.getGameTime();
		int windowTicks = Tunables.zeusStormWindowSeconds() * TICKS_PER_SECOND;
		int cooldownTicks = Tunables.zeusStormCooldownSeconds() * TICKS_PER_SECOND;
		Deque<Long> strikes = RECENT_STRIKES.computeIfAbsent(attacker.getUUID(), key -> new ArrayDeque<>());
		synchronized (strikes) {
			strikes.addLast(now);
			while (!strikes.isEmpty() && now - strikes.peekFirst() > windowTicks) {
				strikes.removeFirst();
			}
			if (strikes.size() < Tunables.zeusStormStrikes()) {
				return;
			}
			if (!MerlinApi.cooldowns().ready(attacker, STORM_COOLDOWN, cooldownTicks)) {
				return;
			}
			strikes.clear();
			MerlinApi.cooldowns().trigger(attacker, STORM_COOLDOWN, cooldownTicks);
			level.getServer().setWeatherParameters(0,
					Tunables.zeusStormDurationSeconds() * TICKS_PER_SECOND, true, true);
		}
	}
}
