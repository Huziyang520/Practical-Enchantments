// 制箭台升级的配方容器：三格原料 + 一格产物，配方沿用模组自己的制箭台配方类型。

package com.practicalenchantments.fabric.sophisticated;

import com.practicalenchantments.content.FletchingRecipe;
import com.practicalenchantments.content.FletchingRecipeInput;
import com.practicalenchantments.content.PeRecipes;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.p3pp3rf1y.sophisticatedcore.common.gui.SlotSuppliedHandler;
import net.p3pp3rf1y.sophisticatedcore.platform.SlottedStackStorage;

public class FletchingRecipeContainer {
	private final FletchingUpgradeWrapper wrapper;
	private final Level level;
	private final Slot[] inputSlots = new Slot[FletchingUpgradeWrapper.INPUT_SLOTS];
	private final Slot outputSlot;
	private final ResultContainer resultInventory = new ResultContainer();
	private final Container inputView = new InputView();
	private RecipeHolder<FletchingRecipe> current;

	public FletchingRecipeContainer(Player player, FletchingUpgradeWrapper wrapper, Consumer<Slot> addSlot,
			ContainerLevelAccess access, Level level) {
		this.wrapper = wrapper;
		this.level = level;
		for (int index = 0; index < inputSlots.length; index++) {
			int slotIndex = index;
			Slot slot = new SlotSuppliedHandler(wrapper::getInputInventory, slotIndex, -1, -1) {
				@Override
				public void setChanged() {
					super.setChanged();
					onCraftMatrixChanged();
				}

				@Override
				public ItemStack remove(int amount) {
					ItemStack removed = super.remove(amount);
					if (getItem().isEmpty()) {
						setChanged();
					}
					return removed;
				}
			};
			inputSlots[index] = slot;
			addSlot.accept(slot);
		}
		outputSlot = new ResultSlot(access);
		addSlot.accept(outputSlot);
		onCraftMatrixChanged();
	}

	public Slot getInputSlot(int index) {
		return inputSlots[index];
	}

	public Slot getOutputSlot() {
		return outputSlot;
	}

	public boolean isNotResultSlot(Slot slot) {
		return slot != outputSlot;
	}

	private void onCraftMatrixChanged() {
		if (!(level instanceof ServerLevel serverLevel)) {
			return;
		}
		FletchingRecipeInput input = new FletchingRecipeInput(inputView);
		current = serverLevel.recipeAccess().getRecipeFor(PeRecipes.fletchingType(), input, serverLevel).orElse(null);
		resultInventory.setRecipeUsed(current);
		ItemStack output = current == null ? ItemStack.EMPTY : current.value().assemble(input);
		if (!output.isEmpty() && !output.isItemEnabled(serverLevel.enabledFeatures())) {
			output = ItemStack.EMPTY;
		}
		outputSlot.set(output);
	}

	private List<ItemStack> inputStacks() {
		List<ItemStack> stacks = new ArrayList<>(inputSlots.length);
		for (int index = 0; index < inputSlots.length; index++) {
			stacks.add(wrapper.getInputInventory().getStackInSlot(index));
		}
		return stacks;
	}

	private final class InputView implements Container {
		@Override
		public int getContainerSize() {
			return FletchingUpgradeWrapper.INPUT_SLOTS;
		}

		@Override
		public boolean isEmpty() {
			SlottedStackStorage storage = wrapper.getInputInventory();
			for (int index = 0; index < FletchingUpgradeWrapper.INPUT_SLOTS; index++) {
				if (!storage.getStackInSlot(index).isEmpty()) {
					return false;
				}
			}
			return true;
		}

		@Override
		public ItemStack getItem(int index) {
			return wrapper.getInputInventory().getStackInSlot(index);
		}

		@Override
		public ItemStack removeItem(int index, int count) {
			ItemStack stack = getItem(index);
			ItemStack removed = stack.split(count);
			wrapper.getInputInventory().setStackInSlot(index, stack);
			setChanged();
			return removed;
		}

		@Override
		public ItemStack removeItemNoUpdate(int index) {
			ItemStack stack = getItem(index).copy();
			wrapper.getInputInventory().setStackInSlot(index, ItemStack.EMPTY);
			return stack;
		}

		@Override
		public void setItem(int index, ItemStack stack) {
			wrapper.getInputInventory().setStackInSlot(index, stack);
			setChanged();
		}

		@Override
		public void setChanged() {
			SlottedStackStorage storage = wrapper.getInputInventory();
			for (int index = 0; index < FletchingUpgradeWrapper.INPUT_SLOTS; index++) {
				storage.setStackInSlot(index, storage.getStackInSlot(index).copy());
			}
			wrapper.saveInputs();
			onCraftMatrixChanged();
		}

		@Override
		public boolean stillValid(Player player) {
			return true;
		}

		@Override
		public void clearContent() {
			SlottedStackStorage storage = wrapper.getInputInventory();
			for (int index = 0; index < FletchingUpgradeWrapper.INPUT_SLOTS; index++) {
				storage.setStackInSlot(index, ItemStack.EMPTY);
			}
			setChanged();
		}
	}

	private final class ResultSlot extends Slot {
		private ResultSlot(ContainerLevelAccess access) {
			super(resultInventory, 0, -1, -1, Slot.Section.RESULT);
		}

		@Override
		public boolean mayPlace(ItemStack stack) {
			return false;
		}

		@Override
		public void onTake(Player taker, ItemStack stack) {
			stack.onCraftedBy(taker, stack.getCount());
			resultInventory.awardUsedRecipes(taker, inputStacks());
			RecipeHolder<FletchingRecipe> used = current;
			if (used != null) {
				used.value().consume(new FletchingRecipeInput(inputView));
			}
			super.onTake(taker, stack);
		}
	}
}
