// 在途箭矢按发射它的自定义箭种切换实体贴图。

package com.practicalenchantments.mixin;

import com.practicalenchantments.client.PeArrowSkin;
import com.practicalenchantments.client.PeArrowSkins;
import net.minecraft.client.renderer.entity.TippableArrowRenderer;
import net.minecraft.client.renderer.entity.state.TippableArrowRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TippableArrowRenderer.class)
public abstract class TippableArrowRendererMixin {
	@Inject(method = "extractRenderState", at = @At("TAIL"), require = 1)
	private void pe$arrowSkin(Arrow entity, TippableArrowRenderState state, float partialTicks, CallbackInfo ci) {
		((PeArrowSkin) state).pe$setArrowSkin(PeArrowSkins.skinOf(entity));
	}

	@Inject(method = "getTextureLocation", at = @At("HEAD"), cancellable = true, require = 1)
	private void pe$arrowTexture(TippableArrowRenderState state, CallbackInfoReturnable<Identifier> cir) {
		Identifier skin = ((PeArrowSkin) state).pe$getArrowSkin();
		if (skin != null) {
			cir.setReturnValue(skin);
		}
	}
}