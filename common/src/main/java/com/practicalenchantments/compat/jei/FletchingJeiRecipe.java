// JEI 展示用的制箭台配方视图，由数据包配方转换而来。

package com.practicalenchantments.compat.jei;

import com.practicalenchantments.content.FletchingPotionArrowRecipe;
import com.practicalenchantments.content.FletchingRecipe;
import com.practicalenchantments.content.FletchingShapelessRecipe;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;

public record FletchingJeiRecipe(List<List<ItemStack>> inputs, List<Ingredient> ingredients,
		ItemStack output, List<Component> notes) {
	public static FletchingJeiRecipe from(FletchingRecipe recipe) {
		if (recipe instanceof FletchingPotionArrowRecipe potionArrow) {
			return potionArrow(potionArrow);
		}
		if (recipe instanceof FletchingShapelessRecipe shapeless) {
			List<List<ItemStack>> inputs = new ArrayList<>();
			for (Ingredient ingredient : shapeless.ingredients()) {
				List<ItemStack> stacks = ingredient.items()
						.map(holder -> new ItemStack(holder.value()))
						.toList();
				inputs.add(stacks);
			}
			return new FletchingJeiRecipe(inputs, shapeless.ingredients(), shapeless.result().copy(), List.of());
		}
		return null;
	}

	private static FletchingJeiRecipe potionArrow(FletchingPotionArrowRecipe recipe) {
		ItemStack lingering = new ItemStack(Items.LINGERING_POTION);
		PotionContents contents = PotionContents.EMPTY.withPotion(Potions.SWIFTNESS);
		lingering.set(DataComponents.POTION_CONTENTS, contents);
		ItemStack tipped = new ItemStack(Items.TIPPED_ARROW, 16);
		tipped.set(DataComponents.POTION_CONTENTS, contents);
		List<ItemStack> arrows = recipe.arrow().items()
				.map(holder -> new ItemStack(holder.value(), 16))
				.toList();
		List<ItemStack> potions = recipe.potion().items()
				.map(holder -> new ItemStack(holder.value()))
				.toList();
		return new FletchingJeiRecipe(List.of(arrows, potions), List.of(), tipped,
				List.of(Component.translatable("practical_enchantments.jei.fletching.potion_arrow")));
	}
}
