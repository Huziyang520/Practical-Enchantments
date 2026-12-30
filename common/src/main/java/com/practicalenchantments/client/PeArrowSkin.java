// 箭矢渲染状态上的自定义贴图挂载点，供渲染器按箭种取图。

package com.practicalenchantments.client;

import net.minecraft.resources.Identifier;

public interface PeArrowSkin {
	void pe$setArrowSkin(Identifier skin);

	Identifier pe$getArrowSkin();
}