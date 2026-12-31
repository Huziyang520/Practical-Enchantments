// 客户端注册制箭台升级的设置页签。

package com.practicalenchantments.fabric.client.sophisticated;

import com.practicalenchantments.fabric.sophisticated.FletchingUpgradeContainer;
import com.practicalenchantments.fabric.sophisticated.PeSophisticatedIntegration;
import net.p3pp3rf1y.sophisticatedcore.client.gui.UpgradeGuiManager;

public final class PeSophisticatedClient {
	private PeSophisticatedClient() {
	}

	public static void registerTab() {
		UpgradeGuiManager.IUpgradeSettingsFactory<FletchingUpgradeContainer, FletchingUpgradeTab> factory =
				(container, position, screen) -> new FletchingUpgradeTab(container, position, screen);
		UpgradeGuiManager.registerTab(PeSophisticatedIntegration.FLETCHING_TYPE, factory);
	}
}
