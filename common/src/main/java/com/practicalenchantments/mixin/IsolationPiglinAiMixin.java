// 孤立：被带孤立附魔的武器命中的猪灵与猪灵蛮兵不向同伴广播仇恨。

package com.practicalenchantments.mixin;

import com.practicalenchantments.enchantment.weapon.IsolationEnchantment;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PiglinAi.class)
public abstract class IsolationPiglinAiMixin {
	@Inject(method = "broadcastAngerTarget", at = @At("HEAD"), cancellable = true, require = 1)
	private static void practicalenchantments$stopAnger(ServerLevel level, AbstractPiglin body, LivingEntity target,
			CallbackInfo info) {
		if (IsolationEnchantment.isMarked(body) && target == body.getLastHurtByMob()) {
			info.cancel();
		}
	}

	@Inject(method = "broadcastUniversalAnger", at = @At("HEAD"), cancellable = true, require = 1)
	private static void practicalenchantments$stopUniversalAnger(ServerLevel level, AbstractPiglin body,
			CallbackInfo info) {
		if (IsolationEnchantment.isMarked(body)) {
			info.cancel();
		}
	}
}
