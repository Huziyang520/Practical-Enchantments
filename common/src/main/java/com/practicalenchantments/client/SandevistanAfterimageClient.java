// 斯安威斯坦残影客户端：疾跑移动中把玩家当前外观与姿态定格为不淡出的虚影；停跑时从旧到新快速消散。

package com.practicalenchantments.client;

import com.huziyang520.merlinlib.api.MerlinApi;
import com.practicalenchantments.config.Tunables;
import com.practicalenchantments.content.AmuletSupport;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

public final class SandevistanAfterimageClient {
	private static final String ID = "practical_enchantments:sandevistan";
	private static final float START_ALPHA = 0.8F;
	private static final double MOVING_THRESHOLD_SQR = 1.0E-4D;
	private static final Map<UUID, Track> TRACKS = new HashMap<>();
	private static int counter;
	private static float hue;

	private SandevistanAfterimageClient() {
	}

	public static void tick() {
		Minecraft minecraft = Minecraft.getInstance();
		ClientLevel level = minecraft.level;
		if (level == null || minecraft.player == null) {
			TRACKS.clear();
			return;
		}
		counter++;
		boolean shouldEmit = counter % Tunables.sandevistanAfterimageIntervalTicks() == 0;
		float saturation = Tunables.sandevistanAfterimageSaturationPercent() / 100.0F;
		Set<UUID> seen = new HashSet<>();
		for (AbstractClientPlayer player : level.players()) {
			UUID id = player.getUUID();
			seen.add(id);
			Track track = TRACKS.get(id);
			if (track == null) {
				TRACKS.put(id, new Track(player));
				continue;
			}
			double dx = player.getX() - track.x;
			double dz = player.getZ() - track.z;
			boolean moved = dx * dx + dz * dz > MOVING_THRESHOLD_SQR;
			track.x = player.getX();
			track.z = player.getZ();
			boolean active = wearing(player) && player.isSprinting() && moved;
			if (track.sprinting && !active) {
				MerlinApi.afterimage().dissolve(player, Tunables.sandevistanAfterimageDissolveDelayTicks(),
						Tunables.sandevistanAfterimageDissolveIntervalTicks());
			}
			if (active && shouldEmit) {
				hue = (hue + 0.6180339887F) % 1.0F;
				MerlinApi.afterimage().emitSteady(player, Tunables.sandevistanAfterimageLifetimeTicks(),
						START_ALPHA, Mth.hsvToRgb(hue, saturation, 1.0F));
			}
			track.sprinting = active;
		}
		TRACKS.keySet().removeIf(id -> !seen.contains(id));
	}

	private static boolean wearing(Player player) {
		return AmuletSupport.wornLevel(player, ID) > 0;
	}

	private static final class Track {
		private double x;
		private double z;
		private boolean sprinting;

		private Track(Player player) {
			this.x = player.getX();
			this.z = player.getZ();
		}
	}
}
