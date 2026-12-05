// 贯穿附魔 - 三叉戟 Ⅴ 级（附魔台可出，不可交易）。

package com.practicalenchantments.enchantment.weapon;

import com.huziyang520.merlinlib.api.MerlinApi;
import com.huziyang520.merlinlib.event.BuiltInEvents;
import com.huziyang520.merlinlib.event.EnchantmentContext;
import com.huziyang520.merlinlib.event.EnchantmentEventRegistrar;
import com.practicalenchantments.PracticalEnchantments;
import com.practicalenchantments.advancement.PeAdvancementTriggers;
import com.practicalenchantments.config.Tunables;
import com.practicalenchantments.support.EnchantmentLevels;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;
import com.practicalenchantments.enchantment.support.TridentPullSupport;

public final class PenetrationEnchantment {
	public static final String ID = PracticalEnchantments.MOD_ID + ":penetration";

	private PenetrationEnchantment() {
	}

	public static void registerCallbacks(EnchantmentEventRegistrar registrar) {
		registrar.register(PracticalEnchantments.resolveEnchantment(ID),
			BuiltInEvents.PROJECTILE_HIT, PenetrationEnchantment::onProjectileHit);
	}

	private static void onProjectileHit(BuiltInEvents.ProjectileHitEvent event, EnchantmentContext ctx) {
		if (!event.weapon().is(Items.TRIDENT)) {
			return;
		}
		float extra = (float) (Tunables.penetrationDamageBase() + Tunables.penetrationDamagePerLevel() * (ctx.level() - 1));
		MerlinApi.combat().clearInvulnerability(event.target());
		event.target().hurt(event.attacker().damageSources().mobAttack(event.attacker()), extra);

		if (Tunables.penetrationPullRequiresLoyalty()
				&& EnchantmentLevels.ofFull(event.weapon(), "minecraft:loyalty") > 0) {
			TridentPullSupport.captureMob(event.attacker().getUUID(), event.target());
			if (event.attacker() instanceof ServerPlayer player) {
				PeAdvancementTriggers.tridentPull(player);
			}
		}
	}
}
