// NeoForge 平台入口：启动 common 侧的挂载，并把服务端配置接到原生配置界面上。

package com.practicalenchantments.neoforge;

import com.practicalenchantments.PracticalEnchantments;
import com.huziyang520.merlinlib.platform.Services;
import com.practicalenchantments.content.BookBagMenu;
import com.practicalenchantments.content.EvolutionTableMenu;
import com.practicalenchantments.content.FletchingMenu;
import com.practicalenchantments.content.PeMenus;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import com.practicalenchantments.enchantment.weapon.LifeStealEnchantment;
import com.practicalenchantments.neoforge.config.NeoConfig;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.config.ModConfigEvent;
import com.practicalenchantments.content.PeContent;
import com.practicalenchantments.client.SandevistanGlitchState;
import com.practicalenchantments.network.BagSearchPayload;
import com.practicalenchantments.network.ChainJumpPayload;
import com.practicalenchantments.network.SandevistanSyncPayload;
import com.practicalenchantments.network.SandevistanSyncSender;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

@Mod(PracticalEnchantments.MOD_ID)
public final class PracticalEnchantmentsNeoForge {
	public PracticalEnchantmentsNeoForge(IEventBus modEventBus, ModContainer container) {
		NeoConfig.preload();
		PracticalEnchantments.bootstrap();
		registerMenus();
		SandevistanSyncSender.install((player, bonusPercent) ->
				PacketDistributor.sendToPlayer(player, new SandevistanSyncPayload(bonusPercent)));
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
		MenuType<FletchingMenu> fletching = IMenuTypeExtension.create(
				(windowId, inventory, data) -> new FletchingMenu(windowId, inventory));
		Services.REGISTRATIONS.register(BuiltInRegistries.MENU, PeContent.FLETCHING_TABLE, () -> fletching);
		PeMenus.setFletching(fletching);
	}

	private void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
		event.registrar("1").playToServer(BagSearchPayload.TYPE, BagSearchPayload.STREAM_CODEC,
				(payload, context) -> {
					if (context.player().containerMenu instanceof BookBagMenu menu) {
						menu.setQuery(payload.query());
					}
				});
		event.registrar("1").playToClient(SandevistanSyncPayload.TYPE, SandevistanSyncPayload.STREAM_CODEC,
				(payload, context) -> context.enqueueWork(() ->
						SandevistanGlitchState.setBonusPercent(payload.bonusPercent())));
		event.registrar("1").playToServer(ChainJumpPayload.TYPE, ChainJumpPayload.STREAM_CODEC,
				(payload, context) -> context.enqueueWork(() -> {
					if (context.player() instanceof net.minecraft.server.level.ServerPlayer player) {
						com.practicalenchantments.enchantment.armor.ChainJumpEnchantment.onExtraJump(
								player, payload.sound());
					}
				}));
	}

	private void onBuildCreativeTab(BuildCreativeModeTabContentsEvent event) {
		if (PeContent.booksTabKey().equals(event.getTabKey())) {
			for (ItemStack stack : PeContent.bookEntries(event.getParameters().holders())) {
				event.accept(stack, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
			}
			return;
		}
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
