// JEI 展示用的制箭台配方视图，由制箭台配方或其同步显示转换而来。

package com.practicalenchantments.compat.jei;

import com.practicalenchantments.content.FletchingPotionArrowRecipe;
import com.practicalenchantments.content.FletchingRecipe;
import com.practicalenchantments.content.FletchingShapelessRecipe;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;

public record FletchingJeiRecipe(List<List<ItemStack>> inputs, ItemStack output, List<Component> notes) {
	public static FletchingJeiRecipe from(FletchingRecipe recipe) {
		List<Component> notes = recipe instanceof FletchingPotionArrowRecipe
				? List.of(Component.translatable("practical_enchantments.jei.fletching.potion_arrow"))
				: List.of();
		return new FletchingJeiRecipe(recipe.displayInputs(), recipe.displayResult(), notes);
	}

	public static FletchingJeiRecipe from(ShapelessCraftingRecipeDisplay display, ContextMap context) {
		List<List<ItemStack>> inputs = display.ingredients().stream()
				.map(slot -> slot.resolveForStacks(context))
				.toList();
		ItemStack output = display.result().resolveForFirstStack(context);
		boolean potionArrow = inputs.stream().flatMap(List::stream)
				.anyMatch(stack -> stack.is(Items.LINGERING_POTION));
		List<Component> notes = potionArrow
				? List.of(Component.translatable("practical_enchantments.jei.fletching.potion_arrow"))
				: List.of();
		return new FletchingJeiRecipe(inputs, output, notes);
	}

	public static List<FletchingJeiRecipe> defaults() {
		List<FletchingJeiRecipe> recipes = new ArrayList<>();
		recipes.add(from(new FletchingShapelessRecipe(
				List.of(Ingredient.of(Items.FLINT), Ingredient.of(Items.STICK), Ingredient.of(Items.FEATHER)),
				new ItemStackTemplate(Items.ARROW, 8))));
		recipes.add(from(new FletchingShapelessRecipe(
				List.of(Ingredient.of(Items.GLOWSTONE_DUST), Ingredient.of(Items.ARROW),
						Ingredient.of(Items.ARROW)),
				new ItemStackTemplate(Items.SPECTRAL_ARROW, 4))));
		recipes.add(from(new FletchingShapelessRecipe(
				List.of(Ingredient.of(Items.ARROW), Ingredient.of(Items.GUNPOWDER), Ingredient.of(Items.PAPER)),
				new ItemStackTemplate(com.practicalenchantments.content.PeContent.item(
						com.practicalenchantments.content.PeContent.EXPLOSIVE_ARROW), 1))));
		recipes.add(from(new FletchingPotionArrowRecipe(
				Ingredient.of(Items.ARROW), Ingredient.of(Items.LINGERING_POTION))));
		return recipes;
	}
}
