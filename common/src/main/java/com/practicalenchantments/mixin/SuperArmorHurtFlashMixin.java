// 霸体：受击时不进入受击闪烁/镜头抖动状态（markHurt 声明在 Entity 上）。

package com.practicalenchantments.mixin;

import com.practicalenchantments.content.SuperArmorContent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class SuperArmorHurtFlashMixin {
	@Inject(method = "markHurt", at = @At("HEAD"), cancellable = true, require = 1)
	private void pe$superArmorNoHurtFlash(CallbackInfo info) {
		if ((Object) this instanceof LivingEntity living && SuperArmorContent.active(living)) {
			info.cancel();
		}
	}
}
