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

public record FletchingJeiRecipe(List<List<ItemStack>> inputs, List<ItemStack> outputs, List<Component> notes) {
	public static FletchingJeiRecipe from(FletchingRecipe recipe) {
		if (recipe instanceof FletchingPotionArrowRecipe) {
			return potionArrow();
		}
		return new FletchingJeiRecipe(recipe.displayInputs(), List.of(recipe.displayResult()), List.of());
	}

	public static FletchingJeiRecipe from(ShapelessCraftingRecipeDisplay display, ContextMap context) {
		List<List<ItemStack>> inputs = display.ingredients().stream()
				.map(slot -> slot.resolveForStacks(context))
				.toList();
		List<ItemStack> outputs = display.result().resolveForStacks(context);
		boolean potionArrow = inputs.stream().flatMap(List::stream)
				.anyMatch(stack -> stack.is(Items.LINGERING_POTION));
		List<Component> notes = potionArrow
				? List.of(Component.translatable("practical_enchantments.jei.fletching.potion_arrow"))
				: List.of();
		return new FletchingJeiRecipe(inputs, outputs, notes);
	}

	// 药水箭：滞留药水与药水箭都以整组形式放进单个槽位，由 JEI 轮换展示。
	public static FletchingJeiRecipe potionArrow() {
		ItemStack arrow = new ItemStack(Items.ARROW, 16);
		List<ItemStack> lingering = new ArrayList<>();
		List<ItemStack> tipped = new ArrayList<>();
		for (Holder<Potion> holder : BuiltInRegistries.POTION.listElements().toList()) {
			ItemStack potion = new ItemStack(Items.LINGERING_POTION);
			potion.set(DataComponents.POTION_CONTENTS, new PotionContents(holder));
			if (!potion.get(DataComponents.POTION_CONTENTS).hasEffects()) {
				continue;
			}
			lingering.add(potion);
			ItemStack result = new ItemStack(Items.TIPPED_ARROW, 16);
			result.set(DataComponents.POTION_CONTENTS, new PotionContents(holder));
			tipped.add(result);
		}
		return new FletchingJeiRecipe(List.of(List.of(arrow), lingering), tipped,
				List.of(Component.translatable("practical_enchantments.jei.fletching.potion_arrow")));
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
		recipes.add(potionArrow());
		return recipes;
	}
}