// 狂暴附魔 - 剑/斧/矛 Ⅱ 级（宝藏，大师级图书管理员）。

package com.practicalenchantments.enchantment.weapon;

import com.practicalenchantments.config.Tunables;
import com.huziyang520.merlinlib.event.BuiltInEvents;
import com.huziyang520.merlinlib.event.EnchantmentContext;
import com.huziyang520.merlinlib.event.EnchantmentEventRegistrar;
import com.practicalenchantments.PracticalEnchantments;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public final class FrenzyEnchantment {
	public static final String ID = PracticalEnchantments.MOD_ID + ":frenzy";

	private FrenzyEnchantment() {
	}

	public static void registerCallbacks(EnchantmentEventRegistrar registrar) {
		registrar.register(PracticalEnchantments.resolveEnchantment(ID),
			BuiltInEvents.POST_KILL, FrenzyEnchantment::onKill);
	}

	private static void onKill(BuiltInEvents.PostKillEvent event, EnchantmentContext ctx) {
		if (!(event.killer() instanceof ServerPlayer player)) {
			return;
		}

		int baseSeconds = ctx.level() == 1 ? Tunables.frenzySecondsL1() : Tunables.frenzySecondsL2plus();
		boolean axe = player.getMainHandItem().is(ItemTags.AXES);
		int duration = baseSeconds * (axe ? Tunables.frenzyAxeMultiplier() : 1) * 20;
		int amplifier = ctx.level() * Tunables.frenzySpeedAmplifierPerLevel();
		player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, duration, amplifier, true, true));
	}
}
