// 制箭台升级物品：装在精妙背包里即可在背包内使用制箭台。

package com.practicalenchantments.fabric.sophisticated;

import java.util.List;
import net.p3pp3rf1y.sophisticatedcore.upgrades.IUpgradeCountLimitConfig;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeItemBase;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeType;

public class FletchingUpgradeItem extends UpgradeItemBase<FletchingUpgradeWrapper> {
	private static final UpgradeType<FletchingUpgradeWrapper> TYPE = new UpgradeType<>(FletchingUpgradeWrapper::new);

	public FletchingUpgradeItem(IUpgradeCountLimitConfig limitConfig) {
		super(limitConfig);
	}

	@Override
	public UpgradeType<FletchingUpgradeWrapper> getType() {
		return TYPE;
	}

	@Override
	public List<UpgradeConflictDefinition> getUpgradeConflicts() {
		return List.of();
	}
}
