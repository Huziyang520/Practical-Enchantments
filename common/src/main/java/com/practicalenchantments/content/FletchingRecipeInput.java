// 制箭台三格原料视图，供数据包配方匹配与组装使用。

package com.practicalenchantments.content;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

public record FletchingRecipeInput(SimpleContainer container) implements RecipeInput {
	@Override
	public ItemStack getItem(int index) {
		return this.container.getItem(index);
	}

	@Override
	public int size() {
		return this.container.getContainerSize();
	}
}
