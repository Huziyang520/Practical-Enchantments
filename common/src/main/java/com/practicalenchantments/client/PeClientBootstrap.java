// 客户端每 tick 入口：由两个加载器的 ClientTickEvent 调用。

package com.practicalenchantments.client;

import com.practicalenchantments.content.PeContent;
import net.minecraft.client.Minecraft;

public final class PeClientBootstrap {
	private PeClientBootstrap() {
	}

	public static void tick() {
		EyeOfJudgmentClient.tick();
		SandevistanAfterimageClient.tick();
		ChainJumpClient.tick();
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.level != null && PeContent.evolutionBookIcon().isEmpty()) {
			PeContent.cacheEvolutionBookIcon(minecraft.level.registryAccess());
		}
		if (minecraft.player == null) {
			SandevistanGlitchState.setBonusPercent(0);
		}
	}
}
