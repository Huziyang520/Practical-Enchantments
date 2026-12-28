// 坚固铁砧没有损坏形态：铁砧的损坏判定对它原样返回当前状态。

package com.practicalenchantments.mixin;

import com.practicalenchantments.content.PeContent;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AnvilBlock.class)
public class SturdyAnvilDamageMixin {
	@Inject(method = "damage", at = @At("HEAD"), cancellable = true)
	private static void pe$sturdyAnvil(BlockState state, CallbackInfoReturnable<BlockState> cir) {
		if (state.getBlock() == PeContent.block(PeContent.STURDY_ANVIL)) {
			cir.setReturnValue(state);
		}
	}
}
