// 孤立：被带孤立附魔的武器命中的生物不通过受击目标选择广播同伴仇恨。

package com.practicalenchantments.mixin;

import com.practicalenchantments.enchantment.weapon.IsolationEnchantment;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HurtByTargetGoal.class)
public abstract class IsolationHurtByTargetMixin {
	@Inject(method = "alertOthers", at = @At("HEAD"), cancellable = true, require = 1)
	private void practicalenchantments$stopAlert(CallbackInfo info) {
		if (IsolationEnchantment.isMarked(((TargetGoalAccessor) this).pe$getMob())) {
			info.cancel();
		}
	}
}
