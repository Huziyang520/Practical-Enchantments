// Mod Menu 集成：给本模组在模组列表上加一个配置按钮，走 Forge Config API Port 的界面。

package com.practicalenchantments.fabric.client;

import com.practicalenchantments.PracticalEnchantments;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;
import fuzs.forgeconfigapiport.fabric.neoforge.client.gui.ConfigurationScreen;

@Environment(EnvType.CLIENT)
public final class ModMenuIntegration implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return parent -> FabricLoader.getInstance().getModContainer(PracticalEnchantments.MOD_ID)
				.map(container -> new ConfigurationScreen(container, parent)).orElse(null);
	}
}
