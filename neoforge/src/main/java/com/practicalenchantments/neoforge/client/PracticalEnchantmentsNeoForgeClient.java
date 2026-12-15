// NeoForge 客户端装配：容器界面与方块实体渲染器。

package com.practicalenchantments.neoforge.client;

import com.practicalenchantments.PracticalEnchantments;
import com.practicalenchantments.client.BookBagScreen;
import com.practicalenchantments.content.BookBagMenu;
import com.practicalenchantments.client.EvolutionTableRenderer;
import com.practicalenchantments.client.EvolutionTableScreen;
import com.practicalenchantments.content.EvolutionTableMenu;
import com.practicalenchantments.client.PeClientBootstrap;
import com.practicalenchantments.content.EvolutionTableBlockEntity;
import com.practicalenchantments.content.PeMenus;
import com.practicalenchantments.network.BagSearchPayload;
import com.practicalenchantments.network.BagSearchSender;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InitializeClientRegistriesEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = PracticalEnchantments.MOD_ID, dist = Dist.CLIENT)
public final class PracticalEnchantmentsNeoForgeClient {
	public PracticalEnchantmentsNeoForgeClient(IEventBus modEventBus, ModContainer container) {
		BagSearchSender.install(text ->
				net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(new BagSearchPayload(text)));
		NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> PeClientBootstrap.tick());
		modEventBus.addListener(InitializeClientRegistriesEvent.class, event -> registerClientRegistries());
	}

	private static void registerClientRegistries() {
		if (PeMenus.evolutionTable() != null) {
			ResourceKey<MenuScreens.ScreenConstructor<?, ?>> key = ResourceKey.create(
					ClientRegistries.MENU_SCREEN, BuiltInRegistries.MENU.getKey(PeMenus.evolutionTable()));
			MenuScreens.ScreenConstructor<EvolutionTableMenu, EvolutionTableScreen> constructor =
					EvolutionTableScreen::new;
			Registry.register(BuiltInClientRegistries.MENU_SCREEN, key, constructor);
		}
		if (PeMenus.bookBag() != null) {
			ResourceKey<MenuScreens.ScreenConstructor<?, ?>> key = ResourceKey.create(
					ClientRegistries.MENU_SCREEN, BuiltInRegistries.MENU.getKey(PeMenus.bookBag()));
			MenuScreens.ScreenConstructor<BookBagMenu, BookBagScreen> constructor = BookBagScreen::new;
			Registry.register(BuiltInClientRegistries.MENU_SCREEN, key, constructor);
		}
		if (EvolutionTableBlockEntity.TYPE != null) {
			ResourceKey<BlockEntityRendererProvider<?, ?>> key = ResourceKey.create(
					ClientRegistries.BLOCK_ENTITY_RENDERER,
					BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(EvolutionTableBlockEntity.TYPE));
			BlockEntityRendererProvider<EvolutionTableBlockEntity, EvolutionTableRenderer.State> provider =
					EvolutionTableRenderer::new;
			Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, key, provider);
		}
	}
}
