// 精妙核心缺失时不加载客户端页签相关类。

package com.practicalenchantments.fabric.client.sophisticated;

import net.fabricmc.loader.api.FabricLoader;

public final class PeSophisticatedClientCompat {
	private static final String SOPHISTICATED_BACKPACKS = "sophisticatedbackpacks";
	private static boolean initialized;

	private PeSophisticatedClientCompat() {
	}

	public static void init() {
		if (initialized || !FabricLoader.getInstance().isModLoaded(SOPHISTICATED_BACKPACKS)) {
			return;
		}
		initialized = true;
		PeSophisticatedClient.registerTab();
	}
}
