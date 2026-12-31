// 制箭台升级容器：把三格原料与一格产物接入精妙背包菜单。

package com.practicalenchantments.fabric.sophisticated;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerBase;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerType;

public class FletchingUpgradeContainer extends UpgradeContainerBase<FletchingUpgradeWrapper, FletchingUpgradeContainer> {
	private final FletchingRecipeContainer recipeContainer;

	public FletchingUpgradeContainer(Player player, int upgradeContainerId, FletchingUpgradeWrapper upgradeWrapper,
			UpgradeContainerType<FletchingUpgradeWrapper, FletchingUpgradeContainer> type) {
		super(player, upgradeContainerId, upgradeWrapper, type);
		ContainerLevelAccess access = player.level().isClientSide()
				? ContainerLevelAccess.NULL
				: ContainerLevelAccess.create(player.level(), player.blockPosition());
		recipeContainer = new FletchingRecipeContainer(player, upgradeWrapper, slots::add, access, player.level());
	}

	@Override
	public void handlePacket(CompoundTag data) {
	}

	public FletchingRecipeContainer getRecipeContainer() {
		return recipeContainer;
	}

	@Override
	public boolean mergeIntoStorageFirst(Slot slot) {
		return recipeContainer.isNotResultSlot(slot);
	}

	@Override
	public boolean allowsPickupAll(Slot slot) {
		return recipeContainer.isNotResultSlot(slot);
	}
}
