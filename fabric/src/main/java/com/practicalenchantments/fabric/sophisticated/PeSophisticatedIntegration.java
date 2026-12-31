// 精妙核心/背包联动的入口：注册制箭台升级物品、数据组件与升级容器。

package com.practicalenchantments.fabric.sophisticated;

import com.practicalenchantments.PracticalEnchantments;
import com.practicalenchantments.content.PeContent;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerRegistry;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerType;
import net.p3pp3rf1y.sophisticatedcore.platform.DeferredHolder;
import net.p3pp3rf1y.sophisticatedcore.platform.DeferredRegister;
import net.p3pp3rf1y.sophisticatedcore.upgrades.IUpgradeCountLimitConfig;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeGroup;
import org.jspecify.annotations.Nullable;

public final class PeSophisticatedIntegration {
	private static final DeferredRegister<Item> ITEMS =
			DeferredRegister.create(BuiltInRegistries.ITEM, PracticalEnchantments.MOD_ID);
	private static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS =
			DeferredRegister.create(BuiltInRegistries.DATA_COMPONENT_TYPE, PracticalEnchantments.MOD_ID);

	private static final IUpgradeCountLimitConfig NO_LIMIT = new IUpgradeCountLimitConfig() {
		@Override
		public int getMaxUpgradesPerStorage(String storageType, @Nullable Identifier upgradeRegistryName) {
			return Integer.MAX_VALUE;
		}

		@Override
		public int getMaxUpgradesInGroupPerStorage(String storageType, UpgradeGroup upgradeGroup) {
			return Integer.MAX_VALUE;
		}
	};

	public static final DeferredHolder<DataComponentType<?>, DataComponentType<ItemContainerContents>> FLETCHING_INPUTS =
			DATA_COMPONENTS.register("fletching_inputs", () -> DataComponentType.<ItemContainerContents>builder()
					.persistent(ItemContainerContents.CODEC)
					.networkSynchronized(ItemContainerContents.STREAM_CODEC)
					.build());

	public static final DeferredHolder<Item, FletchingUpgradeItem> FLETCHING_UPGRADE =
			ITEMS.register("fletching_upgrade", () -> new FletchingUpgradeItem(NO_LIMIT));

	public static final UpgradeContainerType<FletchingUpgradeWrapper, FletchingUpgradeContainer> FLETCHING_TYPE =
			new UpgradeContainerType<>(FletchingUpgradeContainer::new);

	private PeSophisticatedIntegration() {
	}

	public static void init() {
		ITEMS.register();
		DATA_COMPONENTS.register();
		UpgradeContainerRegistry.register(FLETCHING_UPGRADE.getId(), FLETCHING_TYPE);
		PeContent.addTabEntry(() -> new ItemStack(FLETCHING_UPGRADE.get()));
	}
}
