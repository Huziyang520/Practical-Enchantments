// 势如破竹：连续全额击杀满血高血量目标时回血并叠加独立乘区加伤。

package com.practicalenchantments.enchantment.weapon;

import com.huziyang520.merlinlib.api.MerlinApi;
import com.huziyang520.merlinlib.event.BuiltInEvents;
import com.huziyang520.merlinlib.event.EnchantmentContext;
import com.huziyang520.merlinlib.event.EnchantmentEventRegistrar;
import com.practicalenchantments.PracticalEnchantments;
import com.practicalenchantments.config.Tunables;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.Enchantment;

public final class MomentumEnchantment {
	public static final String ID = PracticalEnchantments.MOD_ID + ":momentum";
	private static final Map<UUID, Long> CHAIN_EXPIRY = new ConcurrentHashMap<>();
	private static final Map<UUID, List<Long>> BONUS_EXPIRIES = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> LAST_QUALIFYING_KILL = new ConcurrentHashMap<>();
	private static final Map<UUID, Long> LAST_ATTACK_PACKET = new ConcurrentHashMap<>();
	private static final Map<UUID, PreHit> PRE_HIT = new ConcurrentHashMap<>();

	private MomentumEnchantment() {
	}

	private record PreHit(UUID attacker, float preHealth, float maxHealth) {
	}

	public static void registerCallbacks(EnchantmentEventRegistrar registrar, HolderLookup.Provider registries) {
		Holder<Enchantment> holder = PracticalEnchantments.resolveEnchantment(registries, ID);
		registrar.register(holder, BuiltInEvents.MODIFY_DAMAGE, MomentumEnchantment::onModifyDamage);
		registrar.register(holder, BuiltInEvents.POST_KILL, MomentumEnchantment::onPostKill);
	}

	private static void onModifyDamage(BuiltInEvents.ModifyDamageEvent event, EnchantmentContext context) {
		LivingEntity attacker = event.attacker();
		LivingEntity target = event.target();
		if (context.slot() != EquipmentSlot.MAINHAND || target == null || target instanceof Player
				|| event.source().getDirectEntity() != attacker) {
			return;
		}
		if (attacker instanceof Player player) {
			PRE_HIT.put(target.getUUID(), new PreHit(player.getUUID(), target.getHealth(), target.getMaxHealth()));
			int stacks = activeBonusStacks(player.getUUID(), event.level().getGameTime());
			if (stacks > 0) {
				double perStack = 1.0D + Tunables.momentumDamageBonusPercent() / 100.0D;
				if (perStack > 1.0D) {
					event.damage().setValue((float) (event.damage().floatValue() * Math.pow(perStack, stacks)));
				}
			}
		}
	}

	private static void onPostKill(BuiltInEvents.PostKillEvent event, EnchantmentContext context) {
		if (context.slot() != EquipmentSlot.MAINHAND || !(event.killer() instanceof ServerPlayer player)) {
			return;
		}
		LivingEntity victim = event.victim();
		if (victim == null) {
			return;
		}
		PreHit preHit = PRE_HIT.remove(victim.getUUID());
		if (preHit == null || !preHit.attacker().equals(player.getUUID())) {
			return;
		}
		if (preHit.maxHealth() < Tunables.momentumHealthThreshold()
				|| preHit.preHealth() < preHit.maxHealth() - 0.01F) {
			return;
		}
		long now = event.level().getGameTime();
		long windowTicks = secondsToTicks(Tunables.momentumWindowSeconds());
		UUID id = player.getUUID();
		boolean chained = isChainActive(id, now);
		if (chained) {
			var snapshot = MerlinApi.combat().lastDamage(victim);
			float dealt = snapshot == null ? 0.0F : Math.max(0.0F, snapshot.amount());
			float heal = (float) (dealt * Tunables.momentumHealRatio());
			if (heal > 0.0F) {
				player.heal(heal);
			}
			addBonus(id, now + windowTicks);
		}
		CHAIN_EXPIRY.put(id, now + windowTicks);
		LAST_QUALIFYING_KILL.put(id, now);
	}

	public static void onAttackPacket(ServerPlayer player) {
		if (player != null) {
			LAST_ATTACK_PACKET.put(player.getUUID(), gameTime(player));
		}
	}

	public static void onAttackFinished(ServerPlayer player) {
		if (player == null) {
			return;
		}
		UUID id = player.getUUID();
		long now = gameTime(player);
		Long qualifying = LAST_QUALIFYING_KILL.get(id);
		if (qualifying == null || qualifying != now) {
			CHAIN_EXPIRY.remove(id);
		}
	}

	public static void onMissedSwing(ServerPlayer player) {
		if (player == null) {
			return;
		}
		UUID id = player.getUUID();
		long now = gameTime(player);
		Long packet = LAST_ATTACK_PACKET.remove(id);
		if (packet != null && now - packet >= 0L && now - packet <= 20L) {
			return;
		}
		if (isChainActive(id, now)) {
			CHAIN_EXPIRY.remove(id);
		}
	}

	private static boolean isChainActive(UUID id, long now) {
		Long expiry = CHAIN_EXPIRY.get(id);
		if (expiry == null) {
			return false;
		}
		if (expiry <= now) {
			CHAIN_EXPIRY.remove(id);
			return false;
		}
		return true;
	}

	private static int activeBonusStacks(UUID id, long now) {
		List<Long> expiries = BONUS_EXPIRIES.get(id);
		if (expiries == null) {
			return 0;
		}
		List<Long> live = new ArrayList<>();
		for (Long expiry : expiries) {
			if (expiry != null && expiry > now) {
				live.add(expiry);
			}
		}
		if (live.isEmpty()) {
			BONUS_EXPIRIES.remove(id);
			return 0;
		}
		BONUS_EXPIRIES.put(id, live);
		return live.size();
	}

	private static void addBonus(UUID id, long expiry) {
		List<Long> expiries = BONUS_EXPIRIES.computeIfAbsent(id, key -> new ArrayList<>());
		synchronized (expiries) {
			expiries.add(expiry);
		}
	}

	private static long secondsToTicks(int seconds) {
		return Math.max(1L, seconds * 20L);
	}

	private static long gameTime(ServerPlayer player) {
		ServerLevel level = (ServerLevel) player.level();
		return level.getGameTime();
	}
}
