// 监听狼的回血，触发反哺让主人一同回血。

package com.practicalenchantments.mixin;

import com.practicalenchantments.enchantment.armor.FeedbackEnchantment;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public class MixinLivingEntityHeal {
	@Unique
	private static final ThreadLocal<Float> PE_HEALTH_BEFORE_HEAL = new ThreadLocal<>();

	@Inject(method = "heal", at = @At("HEAD"), require = 1)
	private void pe$beforeHeal(float amount, CallbackInfo info) {
		PE_HEALTH_BEFORE_HEAL.set(((LivingEntity) (Object) this).getHealth());
	}

	@Inject(method = "heal", at = @At("RETURN"), require = 1)
	private void pe$afterHeal(float amount, CallbackInfo info) {
		pe$reportHealGain();
	}

	@Inject(method = "healNaturally", at = @At("HEAD"), require = 1)
	private void pe$beforeHealNaturally(float amount, CallbackInfo info) {
		PE_HEALTH_BEFORE_HEAL.set(((LivingEntity) (Object) this).getHealth());
	}

	@Inject(method = "healNaturally", at = @At("RETURN"), require = 1)
	private void pe$afterHealNaturally(float amount, CallbackInfo info) {
		pe$reportHealGain();
	}

	@Unique
	private void pe$reportHealGain() {
		Float before = PE_HEALTH_BEFORE_HEAL.get();
		PE_HEALTH_BEFORE_HEAL.remove();
		if (before == null) {
			return;
		}
		LivingEntity self = (LivingEntity) (Object) this;
		FeedbackEnchantment.onWolfHealed(self, self.getHealth() - before);
	}
}