// NeoForge 平台入口：注册内容、菜单类型、网络包，并把事件总线上的玩法钩子接起来。

package com.practicalenchantments.neoforge;

import com.huziyang520.merlinlib.platform.Services;
import com.practicalenchantments.PracticalEnchantments;
import com.practicalenchantments.VillagerTradeRegistration;
import com.practicalenchantments.content.BookBagMenu;
import com.practicalenchantments.content.EvolutionTableMenu;
import com.practicalenchantments.content.PeContent;
import com.practicalenchantments.content.PeMenus;
import com.practicalenchantments.content.WrathBrewing;
import com.practicalenchantments.enchantment.weapon.HeavyBlowEnchantment;
import com.practicalenchantments.enchantment.weapon.LifeStealEnchantment;
import com.practicalenchantments.neoforge.config.NeoConfig;
import com.practicalenchantments.network.BagSearchPayload;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@Mod(PracticalEnchantments.MOD_ID)
public final class PracticalEnchantmentsNeoForge {
	public PracticalEnchantmentsNeoForge(IEventBus modEventBus, ModContainer container) {
		NeoConfig.preload();
		PracticalEnchantments.bootstrap();
		registerMenus();
		container.registerConfig(NeoConfig.type(), NeoConfig.SPEC);
		modEventBus.addListener(ModConfigEvent.Loading.class, event -> NeoConfig.apply());
		modEventBus.addListener(ModConfigEvent.Reloading.class, event -> NeoConfig.apply());
		NeoConfig.apply();

		modEventBus.addListener(this::onBuildCreativeTab);
		modEventBus.addListener(this::onRegisterPayloads);

		NeoForge.EVENT_BUS.addListener(LivingDamageEvent.Post.class, event ->
			LifeStealEnchantment.onAfterDamage(
				event.getEntity(), event.getSource(), event.getOriginalDamage(),
				event.getBlockedDamage(), event.getBlockedDamage() > 0));

		// 1.21.1 没有 common 侧的 HeavyBlowCritMixin，用 NeoForge 暴击事件实现“永远暴击”。
		NeoForge.EVENT_BUS.addListener(CriticalHitEvent.class, event -> {
			if (event.getEntity() instanceof Player player && HeavyBlowEnchantment.has(player)) {
				event.setCriticalHit(true);
				event.setDamageMultiplier(1.5F);
			}
		});

		// 1.21.1 没有 brewing 配方类型注册表，药水配方在代码里登记。
		NeoForge.EVENT_BUS.addListener(RegisterBrewingRecipesEvent.class, event ->
			WrathBrewing.register(event.getBuilder(), event.getRegistryAccess()));

		// 1.21.1 没有 villager_trade 注册表，交易在代码里登记。
		NeoForge.EVENT_BUS.addListener(VillagerTradesEvent.class, VillagerTradeRegistration::onVillagerTrades);
	}

	private static void registerMenus() {
		MenuType<EvolutionTableMenu> evolutionTable = IMenuTypeExtension.create(
				(windowId, inventory, data) -> new EvolutionTableMenu(windowId, inventory));
		Services.REGISTRATIONS.register(BuiltInRegistries.MENU, PeContent.EVOLUTION_TABLE, () -> evolutionTable);
		PeMenus.setEvolutionTable(evolutionTable);
		MenuType<BookBagMenu> bookBag = IMenuTypeExtension.create(
				(windowId, inventory, data) -> new BookBagMenu(windowId, inventory));
		Services.REGISTRATIONS.register(BuiltInRegistries.MENU, PeContent.BOOK_BAG_LEATHER, () -> bookBag);
		PeMenus.setBookBag(bookBag);
	}

	private void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
		event.registrar("1").playToServer(BagSearchPayload.TYPE, BagSearchPayload.STREAM_CODEC,
				(payload, context) -> {
					if (context.player().containerMenu instanceof BookBagMenu menu) {
						menu.setQuery(payload.query());
					}
				});
	}

	private void onBuildCreativeTab(BuildCreativeModeTabContentsEvent event) {
		if (!PeContent.tabKey().equals(event.getTabKey())) {
			return;
		}
		for (ItemStack stack : PeContent.tabEntries()) {
			if (event.getParentEntries().contains(stack) || event.getSearchEntries().contains(stack)) {
				continue;
			}
			event.accept(stack, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
		}
	}
}
