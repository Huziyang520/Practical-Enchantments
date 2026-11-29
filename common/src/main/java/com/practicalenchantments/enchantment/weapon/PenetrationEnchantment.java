// 贯穿附魔 - 三叉戟 Ⅴ 级（附魔台可出，不可交易）；带忠诚时命中生物会被拉向持械者。

package com.practicalenchantments.enchantment.weapon;

import com.practicalenchantments.config.Tunables;
import com.huziyang520.merlinlib.api.MerlinApi;
import com.huziyang520.merlinlib.event.BuiltInEvents;
import com.huziyang520.merlinlib.event.EnchantmentContext;
import com.huziyang520.merlinlib.event.EnchantmentEventRegistrar;
import com.huziyang520.merlinlib.event.GlobalEvents;
import com.huziyang520.merlinlib.event.LivingEntityTickEvent;
import com.practicalenchantments.PracticalEnchantments;
import com.practicalenchantments.advancement.PeAdvancementTriggers;
import com.practicalenchantments.enchantment.support.TridentPullSupport;
import com.practicalenchantments.support.EnchantmentLevels;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;

public final class PenetrationEnchantment {
	public static final String ID = PracticalEnchantments.MOD_ID + ":penetration";

	private PenetrationEnchantment() {
	}

	public static void registerCallbacks(EnchantmentEventRegistrar registrar, HolderLookup.Provider registries) {
		Holder<Enchantment> holder = PracticalEnchantments.resolveEnchantment(registries, ID);
		registrar.register(holder, BuiltInEvents.PROJECTILE_HIT, PenetrationEnchantment::onProjectileHit);
		registrar.register(holder, BuiltInEvents.POST_ATTACK, PenetrationEnchantment::onMeleeHit);
		GlobalEvents.enableLivingEntityTick();
		GlobalEvents.LIVING_ENTITY_TICK.register(PenetrationEnchantment::onOwnerTick);
	}

	private static void onProjectileHit(BuiltInEvents.ProjectileHitEvent event, EnchantmentContext ctx) {
		if (!event.weapon().is(Items.TRIDENT)) {
			return;
		}
		float extra = (float) (Tunables.penetrationDamageBase() + Tunables.penetrationDamagePerLevel() * (ctx.level() - 1));
		MerlinApi.combat().clearInvulnerability(event.target());
		event.target().hurtServer(event.level(),
			event.attacker().damageSources().mobAttack(event.attacker()), extra);

		if (event.attacker() instanceof ServerPlayer player) {
			capture(player, event.target(), event.weapon());
		}
	}

	private static void onMeleeHit(BuiltInEvents.PostAttackEvent event, EnchantmentContext ctx) {
		if (event.attacker() instanceof ServerPlayer player) {
			capture(player, event.target(), player.getMainHandItem());
		}
	}

	private static void onOwnerTick(LivingEntityTickEvent event) {
		if (event.entity() instanceof ServerPlayer player) {
			TridentPullSupport.tickOwner(event.level(), player);
		}
	}

	private static void capture(ServerPlayer player, LivingEntity target, ItemStack weapon) {
		if (!weapon.is(Items.TRIDENT) || !Tunables.penetrationPullRequiresLoyalty()) {
			return;
		}
		if (EnchantmentLevels.ofFull(weapon, "minecraft:loyalty") <= 0) {
			return;
		}
		TridentPullSupport.captureMob(player.getUUID(), target);
		PeAdvancementTriggers.tridentPull(player);
	}
}
