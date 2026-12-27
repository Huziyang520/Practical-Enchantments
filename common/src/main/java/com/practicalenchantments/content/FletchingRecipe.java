// 制箭台配方公共契约：匹配、组装、以及取出产物时如何扣除原料。

package com.practicalenchantments.content;

import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.display.RecipeDisplay;

public interface FletchingRecipe extends Recipe<FletchingRecipeInput> {
	@Override
	default RecipeType<? extends FletchingRecipe> getType() {
		return PeRecipes.fletchingType();
	}

	@Override
	default boolean showNotification() {
		return true;
	}

	@Override
	default String group() {
		return "";
	}

	@Override
	default PlacementInfo placementInfo() {
		return PlacementInfo.create(displayInputs().stream()
				.map(stacks -> net.minecraft.world.item.crafting.Ingredient.of(
						stacks.stream().map(net.minecraft.world.item.ItemStack::getItem)))
				.toList());
	}

	@Override
	default RecipeBookCategory recipeBookCategory() {
		return RecipeBookCategories.CRAFTING_MISC;
	}

	@Override
	default List<RecipeDisplay> display() {
		return List.of();
	}

	default List<List<ItemStack>> displayInputs() {
		return List.of();
	}

	default ItemStack displayResult() {
		return ItemStack.EMPTY;
	}

	default void consume(FletchingRecipeInput input) {
		int[] slots = matchSlots(input);
		if (slots == null) {
			return;
		}
		for (int slot : slots) {
			if (slot >= 0) {
				input.container().getItem(slot).shrink(1);
			}
		}
		input.container().setChanged();
	}

	int[] matchSlots(FletchingRecipeInput input);
}
