// 孤立：记录受击者最近一次是否被带孤立附魔的武器命中。

package com.practicalenchantments.mixin;

import com.practicalenchantments.enchantment.weapon.IsolationEnchantment;
import com.practicalenchantments.enchantment.weapon.IsolationMark;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class IsolationMarkMixin implements IsolationMark {
	@Unique
	private boolean practicalenchantments$isolated;

	@Override
	public void pe$setIsolated(boolean isolated) {
		this.practicalenchantments$isolated = isolated;
	}

	@Override
	public boolean pe$isIsolated() {
		return this.practicalenchantments$isolated;
	}

	@Inject(method = "actuallyHurt", at = @At("HEAD"), require = 1)
	private void practicalenchantments$markIsolated(ServerLevel level, DamageSource source, float amount,
			CallbackInfo info) {
		if (source.getEntity() instanceof LivingEntity) {
			((IsolationMark) (Object) this).pe$setIsolated(IsolationEnchantment.usedBy(source));
		}
	}
}
