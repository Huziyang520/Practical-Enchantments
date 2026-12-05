// 夺首附魔 - 剑/斧/矛 Ⅲ 级（不可附魔台，大师级图书管理员交易）。

package com.practicalenchantments.enchantment.weapon;

import com.huziyang520.merlinlib.event.BuiltInEvents;
import com.huziyang520.merlinlib.event.EnchantmentContext;
import com.huziyang520.merlinlib.event.EnchantmentEventRegistrar;
import com.practicalenchantments.PracticalEnchantments;
import com.practicalenchantments.config.Tunables;
import com.practicalenchantments.enchantment.support.HeadDrops;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.WitherSkeleton;
import net.minecraft.world.item.Item;
import com.practicalenchantments.enchantment.support.KillMarks;

public final class BeheadingEnchantment {
	public static final String ID = PracticalEnchantments.MOD_ID + ":beheading";

	private BeheadingEnchantment() {
	}

	public static void registerCallbacks(EnchantmentEventRegistrar registrar) {
		registrar.register(PracticalEnchantments.resolveEnchantment(ID),
			BuiltInEvents.POST_KILL, BeheadingEnchantment::onKill);
	}

	private static void onKill(BuiltInEvents.PostKillEvent event, EnchantmentContext ctx) {
		if (!(event.killer() instanceof ServerPlayer killer)) {
			return;
		}
		LivingEntity victim = event.victim();
		// 裁决已经标记或认领头颅时不再重复掉头。
		if (KillMarks.isVerdictClaimed(victim) || KillMarks.isVerdictPending(victim)) {
			return;
		}
		Item head = HeadDrops.headFor(victim);
		if (head == null) {
			return;
		}
		float base = victim instanceof WitherSkeleton ? (float) Tunables.beheadingWitherSkeletonBase() : 0.0F;
		float chance = base + (float) Tunables.beheadingChancePerLevel() * ctx.level();
		if (event.killer().getRandom().nextFloat() < chance) {
			HeadDrops.drop(event.level(), victim, killer);
		}
	}
}
