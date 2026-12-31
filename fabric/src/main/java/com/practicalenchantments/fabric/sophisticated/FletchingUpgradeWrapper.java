// 制箭台升级包装器：三格原料存进升级物品的数据组件，随背包一起保存。

package com.practicalenchantments.fabric.sophisticated;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import net.p3pp3rf1y.sophisticatedcore.platform.ItemStackHandler;
import net.p3pp3rf1y.sophisticatedcore.platform.SlottedStackStorage;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeWrapperBase;

public class FletchingUpgradeWrapper extends UpgradeWrapperBase<FletchingUpgradeWrapper, FletchingUpgradeItem> {
	public static final int INPUT_SLOTS = 3;
	private final SlottedStackStorage inputInventory;
	private boolean loading;

	protected FletchingUpgradeWrapper(IStorageWrapper storageWrapper, ItemStack upgrade, Consumer<ItemStack> upgradeSaveHandler) {
		super(storageWrapper, upgrade, upgradeSaveHandler);
		inputInventory = new ItemStackHandler(INPUT_SLOTS) {
			@Override
			protected void onContentsChanged(int slot) {
				super.onContentsChanged(slot);
				if (!loading) {
					saveInputs();
				}
			}
		};
		loadInputs();
	}

	public SlottedStackStorage getInputInventory() {
		return inputInventory;
	}

	private void loadInputs() {
		ItemContainerContents contents = upgrade.get(PeSophisticatedIntegration.FLETCHING_INPUTS.get());
		if (contents == null) {
			return;
		}
		loading = true;
		try {
			NonNullList<ItemStack> stacks = NonNullList.withSize(INPUT_SLOTS, ItemStack.EMPTY);
			contents.copyInto(stacks);
			for (int slot = 0; slot < INPUT_SLOTS; slot++) {
				inputInventory.setStackInSlot(slot, stacks.get(slot));
			}
		} finally {
			loading = false;
		}
	}

	public void saveInputs() {
		List<ItemStack> stacks = new ArrayList<>(INPUT_SLOTS);
		for (int slot = 0; slot < INPUT_SLOTS; slot++) {
			stacks.add(inputInventory.getStackInSlot(slot));
		}
		upgrade.set(PeSophisticatedIntegration.FLETCHING_INPUTS.get(), ItemContainerContents.fromItems(stacks));
		save();
	}

	@Override
	public boolean canBeDisabled() {
		return false;
	}
}
