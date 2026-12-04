// 威压：铁傀儡始终把威压穿戴者判为不可攻击目标，目标选择器因此不会锁定、也不会每 tick 写回。

package com.practicalenchantments.mixin;

import com.practicalenchantments.config.Tunables;
import com.practicalenchantments.enchantment.armor.IntimidationEnchantment;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.golem.IronGolem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class MixinIntimidationCanAttack {
	@Inject(method = "canAttack(Lnet/minecraft/world/entity/LivingEntity;)Z", at = @At("HEAD"), cancellable = true)
	private void pe$intimidationTargetImmunity(LivingEntity target, CallbackInfoReturnable<Boolean> info) {
		if (!Tunables.intimidationPreventGolemAnger()) {
			return;
		}
		if (!((Object) this instanceof IronGolem)) {
			return;
		}
		if (target instanceof ServerPlayer player && IntimidationEnchantment.protects(player)) {
			info.setReturnValue(false);
		}
	}
}