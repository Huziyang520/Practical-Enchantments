// 给箭矢渲染状态添加自定义贴图字段。

package com.practicalenchantments.mixin;

import com.practicalenchantments.client.PeArrowSkin;
import net.minecraft.client.renderer.entity.state.TippableArrowRenderState;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(TippableArrowRenderState.class)
public class TippableArrowRenderStateMixin implements PeArrowSkin {
	@Unique
	private Identifier pe$arrowSkin;

	@Override
	public void pe$setArrowSkin(Identifier skin) {
		this.pe$arrowSkin = skin;
	}

	@Override
	public Identifier pe$getArrowSkin() {
		return this.pe$arrowSkin;
	}
}