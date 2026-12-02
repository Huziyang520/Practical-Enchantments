// 眩惑移动输入取反（客户端）。

package com.practicalenchantments.client.mixin;

import com.practicalenchantments.client.DizzinessClient;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.KeyboardInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// 1.21.1 的移动输入是 Input.leftImpulse/forwardImpulse，没有 26.x 的 ClientInput#getMoveVector。
@Mixin(KeyboardInput.class)
public class DizzinessInputMixin {
	@Inject(method = "tick", at = @At("RETURN"))
	private void pe$dizzy(boolean isMoving, float partialTick, CallbackInfo ci) {
		if (!DizzinessClient.active()) {
			return;
		}
		Input self = (Input) (Object) this;
		self.leftImpulse = -self.leftImpulse;
		self.forwardImpulse = -self.forwardImpulse;
	}
}
