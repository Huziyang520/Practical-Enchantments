// JEI 展示用的制箭台配方视图，由制箭台配方或其同步显示转换而来。

package com.practicalenchantments.compat.jei;

import com.practicalenchantments.content.FletchingPotionArrowRecipe;
import com.practicalenchantments.content.FletchingRecipe;
import com.practicalenchantments.content.FletchingShapelessRecipe;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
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

	public static List<FletchingJeiRecipe> expand(FletchingRecipe recipe) {
		if (recipe instanceof FletchingPotionArrowRecipe) {
			return potionArrows();
		}
		return List.of(from(recipe));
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

	private static List<FletchingJeiRecipe> potionArrows() {
		List<FletchingJeiRecipe> recipes = new ArrayList<>();
		ItemStack arrow = new ItemStack(Items.ARROW, 16);
		List<Component> notes = List.of(Component.translatable("practical_enchantments.jei.fletching.potion_arrow"));
		for (Holder<Potion> holder : BuiltInRegistries.POTION.listElements().toList()) {
			ItemStack lingering = new ItemStack(Items.LINGERING_POTION);
			lingering.set(DataComponents.POTION_CONTENTS, new PotionContents(holder));
			if (!lingering.get(DataComponents.POTION_CONTENTS).hasEffects()) {
				continue;
			}
			ItemStack tipped = new ItemStack(Items.TIPPED_ARROW, 16);
			tipped.set(DataComponents.POTION_CONTENTS, new PotionContents(holder));
			recipes.add(new FletchingJeiRecipe(List.of(List.of(arrow), List.of(lingering)), tipped, notes));
		}
		return recipes;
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
				List.of(Ingredient.of(Items.GUNPOWDER), Ingredient.of(Items.ARROW), Ingredient.of(Items.PAPER)),
				new ItemStackTemplate(com.practicalenchantments.content.PeContent.item(
						com.practicalenchantments.content.PeContent.EXPLOSIVE_ARROW), 1))));
		recipes.addAll(potionArrows());
		return recipes;
	}
}