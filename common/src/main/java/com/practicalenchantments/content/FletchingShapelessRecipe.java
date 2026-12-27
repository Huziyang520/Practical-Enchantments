// 无序三格制箭台配方，固定产物，可由数据包自由新增。

package com.practicalenchantments.content;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.Level;

public record FletchingShapelessRecipe(List<Ingredient> ingredients, ItemStackTemplate result)
		implements FletchingRecipe {
	public static final MapCodec<FletchingShapelessRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(instance ->
			instance.group(
					Codec.list(Ingredient.CODEC).fieldOf("ingredients").forGetter(FletchingShapelessRecipe::ingredients),
					ItemStackTemplate.CODEC.fieldOf("result").forGetter(FletchingShapelessRecipe::result))
					.apply(instance, FletchingShapelessRecipe::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, FletchingShapelessRecipe> STREAM_CODEC =
			new StreamCodec<>() {
				@Override
				public void encode(RegistryFriendlyByteBuf buffer, FletchingShapelessRecipe recipe) {
					buffer.writeVarInt(recipe.ingredients.size());
					for (Ingredient ingredient : recipe.ingredients) {
						Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, ingredient);
					}
					ItemStackTemplate.STREAM_CODEC.encode(buffer, recipe.result);
				}

				@Override
				public FletchingShapelessRecipe decode(RegistryFriendlyByteBuf buffer) {
					int count = Math.min(buffer.readVarInt(), 3);
					List<Ingredient> ingredients = new java.util.ArrayList<>(count);
					for (int i = 0; i < count; i++) {
						ingredients.add(Ingredient.CONTENTS_STREAM_CODEC.decode(buffer));
					}
					return new FletchingShapelessRecipe(List.copyOf(ingredients),
							ItemStackTemplate.STREAM_CODEC.decode(buffer));
				}
			};

	@Override
	public boolean matches(FletchingRecipeInput input, Level level) {
		return matchSlots(input) != null;
	}

	@Override
	public ItemStack assemble(FletchingRecipeInput input) {
		return this.result.create();
	}

	@Override
	public PlacementInfo placementInfo() {
		return PlacementInfo.create(this.ingredients);
	}

	@Override
	public List<List<ItemStack>> displayInputs() {
		return this.ingredients.stream()
				.map(ingredient -> ingredient.items()
						.map(holder -> new ItemStack(holder.value()))
						.toList())
				.toList();
	}

	@Override
	public ItemStack displayResult() {
		return this.result.create();
	}

	@Override
	public List<RecipeDisplay> display() {
		return List.of(new ShapelessCraftingRecipeDisplay(
				this.ingredients.stream().map(Ingredient::display).toList(),
				new SlotDisplay.ItemStackSlotDisplay(this.result),
				new SlotDisplay.ItemSlotDisplay(Items.FLETCHING_TABLE)));
	}

	@Override
	public int[] matchSlots(FletchingRecipeInput input) {
		if (this.ingredients.isEmpty() || this.ingredients.size() > input.size()) {
			return null;
		}
		int[] assignment = new int[this.ingredients.size()];
		java.util.Arrays.fill(assignment, -1);
		boolean[] used = new boolean[input.size()];
		for (int index = 0; index < this.ingredients.size(); index++) {
			Ingredient ingredient = this.ingredients.get(index);
			boolean found = false;
			for (int slot = 0; slot < input.size(); slot++) {
				if (!used[slot] && !input.getItem(slot).isEmpty() && ingredient.test(input.getItem(slot))) {
					used[slot] = true;
					assignment[index] = slot;
					found = true;
					break;
				}
			}
			if (!found) {
				return null;
			}
		}
		for (int slot = 0; slot < input.size(); slot++) {
			if (!used[slot] && !input.getItem(slot).isEmpty()) {
				return null;
			}
		}
		return assignment;
	}

	@Override
	public void consume(FletchingRecipeInput input) {
		int[] assignment = matchSlots(input);
		if (assignment == null) {
			return;
		}
		for (int slot : assignment) {
			input.container().getItem(slot).shrink(1);
		}
		input.container().setChanged();
	}

	@Override
	public RecipeSerializer<? extends FletchingRecipe> getSerializer() {
		return PeRecipes.fletchingShapeless();
	}
}
