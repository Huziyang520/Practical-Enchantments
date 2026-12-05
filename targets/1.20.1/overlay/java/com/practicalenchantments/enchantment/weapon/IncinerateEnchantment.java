// 焚灭附魔 - 剑、斧、矛 I 级

package com.practicalenchantments.enchantment.weapon;

import com.practicalenchantments.config.Tunables;
import com.huziyang520.merlinlib.event.BuiltInEvents;
import com.huziyang520.merlinlib.event.EnchantmentContext;
import com.huziyang520.merlinlib.event.EnchantmentEventRegistrar;
import com.practicalenchantments.PracticalEnchantments;
import com.practicalenchantments.advancement.PeAdvancementTriggers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import com.practicalenchantments.enchantment.support.KillMarks;

public final class IncinerateEnchantment {
	public static final String ID = PracticalEnchantments.MOD_ID + ":incinerate";
	public static final String GROUP_NAME = "looting";

	public static void registerCallbacks(EnchantmentEventRegistrar registrar) {
		registrar.register(PracticalEnchantments.resolveEnchantment(ID),
			BuiltInEvents.POST_KILL, IncinerateEnchantment::onPostKill);
	}

	private static void onPostKill(BuiltInEvents.PostKillEvent event, EnchantmentContext ctx) {
		if (!(event.killer() instanceof ServerPlayer player)) return;
		LivingEntity victim = event.victim();
		if (victim instanceof ServerPlayer) return;
		if (victim instanceof net.minecraft.world.entity.monster.Slime
				|| victim instanceof net.minecraft.world.entity.monster.MagmaCube) {
			PeAdvancementTriggers.incinerateKill(player);
		}
		KillMarks.markIncinerated(victim);
		int baseXp = victim.getExperienceReward();
		int extraXp = baseXp * (Tunables.incinerateXpMultiplier() - 1);
		if (extraXp > 0) {
			player.giveExperiencePoints(extraXp);
		}
	}
}
