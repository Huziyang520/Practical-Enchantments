// NeoForge 客户端装配：容器界面与方块实体渲染器。

package com.practicalenchantments.neoforge.client;

import com.practicalenchantments.PracticalEnchantments;
import com.practicalenchantments.client.BookBagScreen;
import com.practicalenchantments.content.BookBagMenu;
import com.practicalenchantments.client.EvolutionTableRenderer;
import com.practicalenchantments.client.EvolutionTableScreen;
import com.practicalenchantments.client.FletchingScreen;
import com.practicalenchantments.content.EvolutionTableMenu;
import com.practicalenchantments.content.FletchingMenu;
import com.practicalenchantments.client.PeClientBootstrap;
import com.practicalenchantments.client.SandevistanGlitchClient;
import com.practicalenchantments.content.EvolutionTableBlockEntity;
import com.practicalenchantments.content.PeMenus;
import com.practicalenchantments.network.BagSearchPayload;
import com.practicalenchantments.network.BagSearchSender;
import com.practicalenchantments.network.ChainJumpPayload;
import com.practicalenchantments.network.ChainJumpSender;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(value = PracticalEnchantments.MOD_ID, dist = Dist.CLIENT)
public final class PracticalEnchantmentsNeoForgeClient {
	public PracticalEnchantmentsNeoForgeClient(IEventBus modEventBus, ModContainer container) {
		BagSearchSender.install(text ->
				net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(new BagSearchPayload(text)));
		ChainJumpSender.install(sound ->
				net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(
						new ChainJumpPayload(sound)));
		NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> PeClientBootstrap.tick());
		modEventBus.addListener(RegisterHudLayersEvent.class, PracticalEnchantmentsNeoForgeClient::onRegisterHudLayers);
		modEventBus.addListener(RegisterEvent.class, PracticalEnchantmentsNeoForgeClient::registerClientRegistries);
	}

	private static void onRegisterHudLayers(RegisterHudLayersEvent event) {
		event.registerAboveAll(Identifier.fromNamespaceAndPath(PracticalEnchantments.MOD_ID, "sandevistan_glitch"),
				SandevistanGlitchClient::render);
	}

	private static void registerClientRegistries(RegisterEvent event) {
		if (event.getRegistryKey().equals(ClientRegistries.MENU_SCREEN)) {
			if (PeMenus.evolutionTable() != null) {
				Identifier id = BuiltInRegistries.MENU.getKey(PeMenus.evolutionTable());
				MenuScreens.ScreenConstructor<EvolutionTableMenu, EvolutionTableScreen> constructor =
						EvolutionTableScreen::new;
				event.register(ClientRegistries.MENU_SCREEN, id, () -> constructor);
			}
			if (PeMenus.bookBag() != null) {
				Identifier id = BuiltInRegistries.MENU.getKey(PeMenus.bookBag());
				MenuScreens.ScreenConstructor<BookBagMenu, BookBagScreen> constructor = BookBagScreen::new;
				event.register(ClientRegistries.MENU_SCREEN, id, () -> constructor);
			}
			if (PeMenus.fletching() != null) {
				Identifier id = BuiltInRegistries.MENU.getKey(PeMenus.fletching());
				MenuScreens.ScreenConstructor<FletchingMenu, FletchingScreen> constructor = FletchingScreen::new;
				event.register(ClientRegistries.MENU_SCREEN, id, () -> constructor);
			}
		} else if (event.getRegistryKey().equals(ClientRegistries.BLOCK_ENTITY_RENDERER)) {
			if (EvolutionTableBlockEntity.TYPE != null) {
				Identifier id = BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(EvolutionTableBlockEntity.TYPE);
				BlockEntityRendererProvider<EvolutionTableBlockEntity, EvolutionTableRenderer.State> provider =
						EvolutionTableRenderer::new;
				event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, id, () -> provider);
			}
		}
	}
}
