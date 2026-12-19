// 斯安威斯坦残影客户端：移动中定期把玩家的当前外观与姿态交给 MerlinLib，渲染成逐渐淡出的虚影。

package com.practicalenchantments.client;

import com.huziyang520.merlinlib.api.MerlinApi;
import com.practicalenchantments.config.Tunables;
import com.practicalenchantments.content.AmuletSupport;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

public final class SandevistanAfterimageClient {
	private static final String ID = "practical_enchantments:sandevistan";
	private static final int LIFETIME_TICKS = 14;
	private static final float START_ALPHA = 0.8F;
	private static final double MOVING_THRESHOLD_SQR = 1.0E-4D;
	private static final Map<UUID, double[]> LAST_POSITION = new HashMap<>();
	private static int counter;
	private static float hue;

	private SandevistanAfterimageClient() {
	}

	public static void tick() {
		Minecraft minecraft = Minecraft.getInstance();
		ClientLevel level = minecraft.level;
		if (level == null || minecraft.player == null) {
			LAST_POSITION.clear();
			return;
		}
		counter++;
		boolean shouldEmit = counter % Tunables.sandevistanAfterimageIntervalTicks() == 0;
		float saturation = Tunables.sandevistanAfterimageSaturationPercent() / 100.0F;
		for (AbstractClientPlayer player : level.players()) {
			double[] last = LAST_POSITION.get(player.getUUID());
			boolean moved = false;
			if (last == null) {
				LAST_POSITION.put(player.getUUID(), new double[] {player.getX(), player.getZ()});
			} else {
				double dx = player.getX() - last[0];
				double dz = player.getZ() - last[1];
				moved = dx * dx + dz * dz > MOVING_THRESHOLD_SQR;
				last[0] = player.getX();
				last[1] = player.getZ();
			}
			if (shouldEmit && moved && wearing(player)) {
				hue = (hue + 0.6180339887F) % 1.0F;
				MerlinApi.afterimage().emit(player, LIFETIME_TICKS, START_ALPHA,
						Mth.hsvToRgb(hue, saturation, 1.0F));
			}
		}
	}

	private static boolean wearing(Player player) {
		return AmuletSupport.wornLevel(player, ID) > 0;
	}
}
