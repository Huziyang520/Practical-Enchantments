// 制箭台菜单：三格原料 + 一格产物，配方由 RecipeManager 按数据包动态查找。

package com.practicalenchantments.content;

import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.util.Prediction;
import org.jspecify.annotations.Nullable;

public class FletchingMenu extends AbstractContainerMenu {
	public static final int GRID_X = 25;
	public static final int GRID_Y = 34;
	public static final int RESULT_X = 124;
	public static final int RESULT_Y = 35;
	private final SimpleContainer input = new SimpleContainer(3) {
		@Override
		public void setChanged() {
			FletchingMenu.this.slotsChanged(this);
		}
	};
	private final ResultContainer result = new ResultContainer();
	private final ContainerLevelAccess access;
	private final Player player;
	@Nullable
	private RecipeHolder<FletchingRecipe> current;

	public FletchingMenu(int containerId, Inventory inventory) {
		this(containerId, inventory, ContainerLevelAccess.NULL);
	}

	public FletchingMenu(int containerId, Inventory inventory, ContainerLevelAccess access) {
		super(PeMenus.fletching(), containerId);
		this.access = access;
		this.player = inventory.player;
		for (int index = 0; index < this.input.getContainerSize(); index++) {
			this.addSlot(new Slot(this.input, index, GRID_X + index * 18, GRID_Y, Slot.Section.INPUT));
		}
		this.addSlot(new Slot(this.result, 0, RESULT_X, RESULT_Y, Slot.Section.RESULT) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return false;
			}

			@Override
			public void onTake(Player taker, ItemStack stack) {
				RecipeHolder<FletchingRecipe> used = FletchingMenu.this.current;
				if (used != null) {
					used.value().consume(new FletchingRecipeInput(FletchingMenu.this.input));
					FletchingMenu.this.result.awardUsedRecipes(taker,
							List.copyOf(FletchingMenu.this.input.getItems()));
					FletchingMenu.this.slotsChanged(FletchingMenu.this.input);
				}
			}
		});
		this.addStandardInventorySlots(inventory, 8, 84);
	}

	@Override
	public void slotsChanged(Container container) {
		if (container != this.input) {
			return;
		}
		if (!(this.player.level() instanceof ServerLevel level)) {
			return;
		}
		FletchingRecipeInput recipeInput = new FletchingRecipeInput(this.input);
		this.current = level.recipeAccess()
				.getRecipeFor(PeRecipes.fletchingType(), recipeInput, level)
				.orElse(null);
		this.result.setRecipeUsed(this.current);
		ItemStack output = this.current == null ? ItemStack.EMPTY : this.current.value().assemble(recipeInput);
		if (!output.isEmpty() && !output.isItemEnabled(level.enabledFeatures())) {
			output = ItemStack.EMPTY;
		}
		this.result.setItem(0, output);
		this.setRemoteSlot(3, output);
		if (this.player instanceof ServerPlayer serverPlayer) {
			serverPlayer.connection.send(new ClientboundContainerSetSlotPacket(
					this.containerId, this.incrementStateId(), 3, output));
		}
	}

	@Override
	public boolean stillValid(Player player) {
		return stillValid(this.access, player, net.minecraft.world.level.block.Blocks.FLETCHING_TABLE);
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		Slot slot = this.slots.get(index);
		if (!slot.hasItem()) {
			return ItemStack.EMPTY;
		}
		ItemStack stack = slot.getItem();
		if (index == 3) {
			ItemStack crafted = stack.copy();
			stack.getItem().onCraftedBy(stack, player);
			if (!this.moveItemStackTo(stack, 4, this.slots.size(), true)) {
				return ItemStack.EMPTY;
			}
			RecipeHolder<FletchingRecipe> used = this.current;
			if (used != null) {
				this.result.setItem(0, ItemStack.EMPTY);
				used.value().consume(new FletchingRecipeInput(this.input));
				this.result.awardUsedRecipes(player, List.copyOf(this.input.getItems()));
				this.slotsChanged(this.input);
			}
			return crafted;
		}
		if (index < 3) {
			if (!this.moveItemStackTo(stack, 4, this.slots.size(), false)) {
				return ItemStack.EMPTY;
			}
		} else if (!this.moveItemStackTo(stack, 0, 3, false)) {
			return ItemStack.EMPTY;
		}
		if (stack.isEmpty()) {
			slot.set(ItemStack.EMPTY);
		} else {
			slot.setChanged();
		}
		slot.onTake(player, stack);
		return ItemStack.EMPTY;
	}

	@Override
	public void removed(Player player) {
		super.removed(player);
		this.access.execute((level, pos) -> {
			for (int index = 0; index < this.input.getContainerSize(); index++) {
				ItemStack left = this.input.removeItemNoUpdate(index);
				if (!left.isEmpty()) {
					player.getInventory().placeItemBackInInventory(left, Prediction.PREDICTED);
				}
			}
		});
	}
}
