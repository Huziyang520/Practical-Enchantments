// 索尔：手持时免疫落雷伤害，火焰伤害按配置比例减免。

package com.practicalenchantments.mixin;

import com.practicalenchantments.enchantment.weapon.ThorEnchantment;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class ThorLivingMixin {
	@Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true, require = 1)
	private void practicalenchantments$thorLightningImmunity(ServerLevel level, DamageSource source, float amount,
			CallbackInfoReturnable<Boolean> info) {
		if (source.is(DamageTypeTags.IS_LIGHTNING) && ThorEnchantment.held((LivingEntity) (Object) this)) {
			info.setReturnValue(false);
		}
	}

	@ModifyVariable(method = "hurtServer", at = @At("HEAD"), argsOnly = true, index = 3, require = 1)
	private float practicalenchantments$thorFireReduction(float amount, ServerLevel level, DamageSource source) {
		if (source.is(DamageTypeTags.IS_FIRE) && ThorEnchantment.held((LivingEntity) (Object) this)) {
			return amount * ThorEnchantment.fireDamageFactor();
		}
		return amount;
	}
}
