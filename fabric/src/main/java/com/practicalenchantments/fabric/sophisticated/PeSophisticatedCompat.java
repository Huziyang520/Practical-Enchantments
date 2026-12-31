// 精妙核心缺失时跳过整套联动，避免类加载失败。

package com.practicalenchantments.fabric.sophisticated;

import net.fabricmc.loader.api.FabricLoader;

public final class PeSophisticatedCompat {
	private static final String SOPHISTICATED_BACKPACKS = "sophisticatedbackpacks";
	private static boolean initialized;

	private PeSophisticatedCompat() {
	}

	public static void init() {
		if (initialized || !FabricLoader.getInstance().isModLoaded(SOPHISTICATED_BACKPACKS)) {
			return;
		}
		initialized = true;
		PeSophisticatedIntegration.init();
	}
}
