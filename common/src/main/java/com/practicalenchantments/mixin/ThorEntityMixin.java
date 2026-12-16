// 索尔：手持时不被点燃、不受落雷伤害。

package com.practicalenchantments.mixin;

import com.practicalenchantments.enchantment.weapon.ThorEnchantment;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class ThorEntityMixin {
	@Inject(method = "thunderHit", at = @At("HEAD"), cancellable = true, require = 1)
	private void practicalenchantments$thorLightningImmunity(ServerLevel level, LightningBolt lightningBolt, CallbackInfo info) {
		if ((Object) this instanceof LivingEntity living && ThorEnchantment.held(living)) {
			info.cancel();
		}
	}

	@Inject(method = "setRemainingFireTicks", at = @At("HEAD"), cancellable = true, require = 1)
	private void practicalenchantments$thorNoIgnite(int ticks, CallbackInfo info) {
		if (ticks > 0 && (Object) this instanceof LivingEntity living && ThorEnchantment.held(living)) {
			info.cancel();
		}
	}

	@Inject(method = "baseTick", at = @At("HEAD"), require = 1)
	private void practicalenchantments$thorClearFire(CallbackInfo info) {
		if ((Object) this instanceof LivingEntity living
				&& living.getRemainingFireTicks() > 0 && ThorEnchantment.held(living)) {
			living.clearFire();
		}
	}
}
