// x 箭 + 滞留药水 → x 对应药水箭；产物数量与药水内容由输入决定。

package com.practicalenchantments.content;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

public record FletchingPotionArrowRecipe(Ingredient arrow, Ingredient potion) implements FletchingRecipe {
	public static final MapCodec<FletchingPotionArrowRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(instance ->
			instance.group(
					Ingredient.CODEC.fieldOf("arrow").forGetter(FletchingPotionArrowRecipe::arrow),
					Ingredient.CODEC.fieldOf("potion").forGetter(FletchingPotionArrowRecipe::potion))
					.apply(instance, FletchingPotionArrowRecipe::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, FletchingPotionArrowRecipe> STREAM_CODEC =
			StreamCodec.composite(Ingredient.CONTENTS_STREAM_CODEC, FletchingPotionArrowRecipe::arrow,
					Ingredient.CONTENTS_STREAM_CODEC, FletchingPotionArrowRecipe::potion,
					FletchingPotionArrowRecipe::new);

	@Override
	public boolean matches(FletchingRecipeInput input, Level level) {
		return matchSlots(input) != null;
	}

	@Override
	public ItemStack assemble(FletchingRecipeInput input) {
		int[] slots = matchSlots(input);
		if (slots == null) {
			return ItemStack.EMPTY;
		}
		ItemStack arrows = input.getItem(slots[0]);
		PotionContents contents = input.getItem(slots[1]).get(DataComponents.POTION_CONTENTS);
		if (contents == null) {
			return ItemStack.EMPTY;
		}
		ItemStack result = new ItemStack(Items.TIPPED_ARROW, arrows.getCount());
		result.set(DataComponents.POTION_CONTENTS, contents);
		return result;
	}

	@Override
	public @Nullable int[] matchSlots(FletchingRecipeInput input) {
		int arrowSlot = -1;
		int potionSlot = -1;
		int filled = 0;
		for (int slot = 0; slot < input.size(); slot++) {
			ItemStack stack = input.getItem(slot);
			if (stack.isEmpty()) {
				continue;
			}
			filled++;
			if (this.arrow.test(stack) && arrowSlot < 0) {
				arrowSlot = slot;
			} else if (this.potion.test(stack) && potionSlot < 0
					&& stack.has(DataComponents.POTION_CONTENTS)) {
				potionSlot = slot;
			} else {
				return null;
			}
		}
		if (filled != 2 || arrowSlot < 0 || potionSlot < 0) {
			return null;
		}
		return new int[] {arrowSlot, potionSlot};
	}

	@Override
	public void consume(FletchingRecipeInput input) {
		int[] slots = matchSlots(input);
		if (slots == null) {
			return;
		}
		int arrowCount = input.getItem(slots[0]).getCount();
		input.getItem(slots[0]).shrink(arrowCount);
		input.getItem(slots[1]).shrink(1);
		input.container().setChanged();
	}

	@Override
	public RecipeSerializer<? extends FletchingRecipe> getSerializer() {
		return PeRecipes.fletchingPotionArrow();
	}

	@Override
	public PlacementInfo placementInfo() {
		return PlacementInfo.create(List.of(this.arrow, this.potion));
	}

	@Override
	public List<java.util.List<ItemStack>> displayInputs() {
		ItemStack arrow = new ItemStack(Items.ARROW, 16);
		List<ItemStack> potions = BuiltInRegistries.POTION.stream()
				.map(BuiltInRegistries.POTION::wrapAsHolder)
				.map(holder -> {
					ItemStack lingering = new ItemStack(Items.LINGERING_POTION);
					lingering.set(DataComponents.POTION_CONTENTS, new PotionContents(holder));
					return lingering;
				})
				.filter(stack -> stack.get(DataComponents.POTION_CONTENTS).hasEffects())
				.toList();
		return List.of(List.of(arrow), potions);
	}

	@Override
	public ItemStack displayResult() {
		ItemStack tipped = new ItemStack(Items.TIPPED_ARROW, 16);
		tipped.set(DataComponents.POTION_CONTENTS, PotionContents.EMPTY.withPotion(Potions.SWIFTNESS));
		return tipped;
	}

	@Override
	public List<RecipeDisplay> display() {
		SlotDisplay potion = new SlotDisplay.WithAnyPotion(new SlotDisplay.ItemStackSlotDisplay(
				ItemStackTemplate.fromStack(new ItemStack(Items.LINGERING_POTION))));
		SlotDisplay result = new SlotDisplay.WithAnyPotion(new SlotDisplay.ItemStackSlotDisplay(
				new ItemStackTemplate(Items.TIPPED_ARROW, 16)));
		return List.of(new ShapelessCraftingRecipeDisplay(
				List.of(new SlotDisplay.ItemSlotDisplay(Items.ARROW), potion), result,
				new SlotDisplay.ItemSlotDisplay(Items.FLETCHING_TABLE)));
	}
}
