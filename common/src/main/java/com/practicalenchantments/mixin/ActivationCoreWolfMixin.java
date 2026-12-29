// 拦截已驯服狼的交互，把活化核心喂给狼。

package com.practicalenchantments.mixin;

import com.practicalenchantments.content.ActivationCoreItem;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Wolf.class)
public class ActivationCoreWolfMixin {
	@Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true, require = 1)
	private void pe$feedActivationCore(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> callback) {
		Wolf wolf = (Wolf) (Object) this;
		ItemStack stack = player.getItemInHand(hand);
		if (stack.getItem() instanceof ActivationCoreItem core && wolf.isTame()) {
			callback.setReturnValue(core.feedWolf(stack, player, wolf, hand));
		}
	}
}