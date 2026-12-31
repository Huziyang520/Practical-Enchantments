// Fabric 平台入口：启动 common 侧的挂载，并读出原版附魔调整的配置。

package com.practicalenchantments.fabric;

import com.practicalenchantments.PracticalEnchantments;
import com.practicalenchantments.enchantment.weapon.LifeStealEnchantment;
import com.practicalenchantments.fabric.config.FabricVanillaTweaks;
import com.practicalenchantments.fabric.config.FcapConfig;
import fuzs.forgeconfigapiport.fabric.api.v6.ModConfigEvents;
import net.fabricmc.api.ModInitializer;
import com.practicalenchantments.content.PeContent;
import com.practicalenchantments.content.BookBagMenu;
import com.practicalenchantments.content.PeRecipes;
import com.practicalenchantments.fabric.sophisticated.PeSophisticatedCompat;
import com.practicalenchantments.enchantment.armor.ChainJumpEnchantment;
import com.practicalenchantments.network.BagSearchPayload;
import com.practicalenchantments.network.ChainJumpPayload;
import com.practicalenchantments.network.SandevistanSyncPayload;
import com.practicalenchantments.network.SandevistanSyncSender;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public final class PracticalEnchantmentsFabric implements ModInitializer {
	@Override
	public void onInitialize() {
		FabricVanillaTweaks.load();
		FcapConfig.install();
		ModConfigEvents.loading(PracticalEnchantments.MOD_ID).register(config -> FcapConfig.apply());
		ModConfigEvents.reloading(PracticalEnchantments.MOD_ID).register(config -> FcapConfig.apply());
		FcapConfig.apply();
		PeFabricMenus.install();
		PracticalEnchantments.bootstrap();
		PeSophisticatedCompat.init();
		RecipeSynchronization.synchronizeRecipeSerializer(PeRecipes.fletchingShapeless());
		RecipeSynchronization.synchronizeRecipeSerializer(PeRecipes.fletchingPotionArrow());

		CreativeModeTabEvents.modifyOutputEvent(PeContent.tabKey()).register(output -> {
			for (ItemStack stack : PeContent.tabEntries()) {
				output.accept(stack, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
			}
		});
		CreativeModeTabEvents.modifyOutputEvent(PeContent.booksTabKey()).register(output -> {
			for (ItemStack stack : PeContent.bookEntries(output.getContext().holders())) {
				output.accept(stack, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
			}
		});

		PayloadTypeRegistry.serverboundPlay().register(BagSearchPayload.TYPE, BagSearchPayload.STREAM_CODEC);
		ServerPlayNetworking.registerGlobalReceiver(BagSearchPayload.TYPE, (payload, context) -> {
			if (context.player().containerMenu instanceof BookBagMenu menu) {
				menu.setQuery(payload.query());
			}
		});

		PayloadTypeRegistry.serverboundPlay().register(ChainJumpPayload.TYPE, ChainJumpPayload.STREAM_CODEC);
		ServerPlayNetworking.registerGlobalReceiver(ChainJumpPayload.TYPE,
				(payload, context) -> ChainJumpEnchantment.onExtraJump(context.player(), payload.sound()));

		PayloadTypeRegistry.clientboundPlay().register(SandevistanSyncPayload.TYPE, SandevistanSyncPayload.STREAM_CODEC);
		SandevistanSyncSender.install((player, bonusPercent) ->
				ServerPlayNetworking.send(player, new SandevistanSyncPayload(bonusPercent)));

		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, amount, blockedDamage, blocked) ->
			LifeStealEnchantment.onAfterDamage(entity, source, amount, blockedDamage, blocked));
	}
}
