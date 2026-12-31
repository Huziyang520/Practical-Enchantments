// Fabric 客户端入口：装配容器界面与配置界面，专用服务器不加载本类。

package com.practicalenchantments.fabric.client;

import com.practicalenchantments.PracticalEnchantments;
import com.practicalenchantments.client.PeClientBootstrap;
import com.practicalenchantments.client.SandevistanGlitchClient;
import com.practicalenchantments.client.SandevistanGlitchState;
import com.practicalenchantments.fabric.client.sophisticated.PeSophisticatedClientCompat;
import com.practicalenchantments.network.BagSearchPayload;
import com.practicalenchantments.network.BagSearchSender;
import com.practicalenchantments.network.ChainJumpPayload;
import com.practicalenchantments.network.ChainJumpSender;
import com.practicalenchantments.network.SandevistanSyncPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.resources.Identifier;

public final class PracticalEnchantmentsFabricClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		BagSearchSender.install(text -> ClientPlayNetworking.send(new BagSearchPayload(text)));
		ChainJumpSender.install(sound -> ClientPlayNetworking.send(new ChainJumpPayload(sound)));
		PeFabricScreens.install();
		PeSophisticatedClientCompat.init();
		FcapConfigClient.install();
		ClientTickEvents.END_CLIENT_TICK.register(client -> PeClientBootstrap.tick());
		HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(PracticalEnchantments.MOD_ID, "sandevistan_glitch"),
				SandevistanGlitchClient::render);
		ClientPlayNetworking.registerGlobalReceiver(SandevistanSyncPayload.TYPE, (payload, context) ->
				context.client().execute(() -> SandevistanGlitchState.setBonusPercent(payload.bonusPercent())));
	}
}
