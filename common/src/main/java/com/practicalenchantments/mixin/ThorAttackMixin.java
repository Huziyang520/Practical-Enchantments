// 索尔：近战暴击命中后由主手武器触发召雷。

package com.practicalenchantments.mixin;

import com.practicalenchantments.enchantment.weapon.ThorEnchantment;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class ThorAttackMixin {
	@Inject(method = "attackVisualEffects", at = @At("HEAD"), require = 1)
	private void practicalenchantments$thorCritical(Entity target, boolean criticalAttack, boolean sweepAttack,
			boolean fullStrengthAttack, boolean stabAttack, float magicBoost, CallbackInfo info) {
		if (criticalAttack && target instanceof LivingEntity living && (Object) this instanceof ServerPlayer player) {
			ThorEnchantment.onCriticalHit(player, living);
		}
	}
}
