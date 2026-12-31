// 制箭台升级的设置页签：复用精妙核心的 UpgradeSettingsTab。

package com.practicalenchantments.fabric.client.sophisticated;

import com.practicalenchantments.fabric.sophisticated.FletchingUpgradeContainer;
import net.minecraft.network.chat.Component;
import net.p3pp3rf1y.sophisticatedcore.client.gui.StorageScreenBase;
import net.p3pp3rf1y.sophisticatedcore.client.gui.UpgradeSettingsTab;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.Position;

public class FletchingUpgradeTab extends UpgradeSettingsTab<FletchingUpgradeContainer> {
	private final FletchingRecipeControl recipeControl;

	public FletchingUpgradeTab(FletchingUpgradeContainer upgradeContainer, Position position, StorageScreenBase<?> screen) {
		super(upgradeContainer, position, screen,
				Component.translatable("gui.practical_enchantments.upgrades.fletching_table"),
				Component.translatable("gui.practical_enchantments.upgrades.fletching_table.tooltip"));
		recipeControl = new FletchingRecipeControl(screen, upgradeContainer.getRecipeContainer(), new Position(x + 3, y + 24));
		addHideableChild(recipeControl);
	}

	@Override
	protected void moveSlotsToTab() {
		recipeControl.moveSlotsToView();
	}
}
