// 宙斯与波塞冬：投掷三叉戟命中生物后直接触发召雷。
// 注入点在 ThrownTrident#onHitEntity 的 TAIL，实体命中无论是否击杀都会走到。

package com.practicalenchantments.mixin;

import com.huziyang520.merlinlib.mixin.AbstractArrowAccessor;
import com.practicalenchantments.enchantment.weapon.ZeusPoseidonEnchantment;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ThrownTrident.class)
public abstract class ZeusTridentHitMixin {
	@Inject(method = "onHitEntity", at = @At("TAIL"), require = 1)
	private void practicalenchantments$zeusOnHit(EntityHitResult hitResult, CallbackInfo info) {
		ThrownTrident self = (ThrownTrident) (Object) this;
		if (!(self.level() instanceof ServerLevel level)) {
			return;
		}
		if (!(hitResult.getEntity() instanceof LivingEntity target)) {
			return;
		}
		if (!(self.getOwner() instanceof LivingEntity attacker)) {
			return;
		}
		ItemStack weapon = ((AbstractArrowAccessor) self).merlinlib$getPickupItem();
		ZeusPoseidonEnchantment.onTridentHit(level, attacker, target, weapon);
	}
}
