// 斯安威斯坦残影客户端：移动中定期把玩家的当前外观与姿态交给 MerlinLib，渲染成逐渐淡出的虚影。

package com.practicalenchantments.client;

import com.huziyang520.merlinlib.api.MerlinApi;
import com.practicalenchantments.config.Tunables;
import com.practicalenchantments.content.AmuletSupport;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

public final class SandevistanAfterimageClient {
	private static final String ID = "practical_enchantments:sandevistan";
	private static final int LIFETIME_TICKS = 14;
	private static int counter;
	private static float hue;

	private SandevistanAfterimageClient() {
	}

	public static void tick() {
		Minecraft minecraft = Minecraft.getInstance();
		ClientLevel level = minecraft.level;
		if (level == null || minecraft.player == null) {
			return;
		}
		counter++;
		if (counter % Tunables.sandevistanAfterimageIntervalTicks() != 0) {
			return;
		}
		float alpha = Tunables.sandevistanAfterimageAlphaPercent() / 100.0F;
		float saturation = Tunables.sandevistanAfterimageSaturationPercent() / 100.0F;
		for (AbstractClientPlayer player : level.players()) {
			if (wearing(player) && moving(player)) {
				hue = (hue + 0.6180339887F) % 1.0F;
				MerlinApi.afterimage().emit(player, LIFETIME_TICKS, alpha, Mth.hsvToRgb(hue, saturation, 1.0F));
			}
		}
	}

	private static boolean wearing(Player player) {
		return AmuletSupport.wornLevel(player, ID) > 0;
	}

	private static boolean moving(Player player) {
		return player.walkAnimation.isMoving()
				|| player.getDeltaMovement().horizontalDistanceSqr() > 1.0E-4D;
	}
}
