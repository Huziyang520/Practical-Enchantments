// JEI 展示用的制箭台配方视图，由原版同步的 RecipeDisplay 转换而来。

package com.practicalenchantments.compat.jei;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;

public record FletchingJeiRecipe(List<List<ItemStack>> inputs, ItemStack output, List<Component> notes) {
	public static FletchingJeiRecipe from(ShapelessCraftingRecipeDisplay display, ContextMap context) {
		List<List<ItemStack>> inputs = display.ingredients().stream()
				.map(slot -> slot.resolveForStacks(context))
				.toList();
		ItemStack output = display.result().resolveForFirstStack(context);
		boolean potionArrow = inputs.stream().flatMap(List::stream)
				.anyMatch(stack -> stack.is(net.minecraft.world.item.Items.LINGERING_POTION));
		List<Component> notes = potionArrow
				? List.of(Component.translatable("practical_enchantments.jei.fletching.potion_arrow"))
				: List.of();
		return new FletchingJeiRecipe(inputs, output, notes);
	}
}
