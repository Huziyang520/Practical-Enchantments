// 孤立：被带孤立附魔的武器命中的僵尸猪灵不向同类传播仇恨。

package com.practicalenchantments.mixin;

import com.practicalenchantments.enchantment.weapon.IsolationEnchantment;
import com.practicalenchantments.enchantment.weapon.IsolationMark;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ZombifiedPiglin.class)
public abstract class IsolationZombifiedPiglinMixin {
	@Inject(method = "alertOthers", at = @At("HEAD"), cancellable = true, require = 1)
	private void practicalenchantments$stopAlert(CallbackInfo info) {
		if (IsolationEnchantment.isMarked((ZombifiedPiglin) (Object) this)) {
			info.cancel();
		}
	}

	@Inject(method = "setTarget", at = @At("HEAD"), require = 1)
	private void practicalenchantments$clearMark(LivingEntity target, CallbackInfo info) {
		if (target == null) {
			((IsolationMark) (Object) this).pe$setIsolated(false);
		}
	}
}
