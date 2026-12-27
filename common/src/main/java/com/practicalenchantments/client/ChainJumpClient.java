// 连跳客户端：空中再按一次跳跃键施加一次额外跳（与普通跳同高），只有额外跳才通知服务端播放粒子与音效。

package com.practicalenchantments.client;

import com.practicalenchantments.enchantment.armor.ChainJumpEnchantment;
import com.practicalenchantments.config.Tunables;
import com.practicalenchantments.network.ChainJumpSender;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

public final class ChainJumpClient {
	private static final int MIN_AIR_TICKS = 2;
	private static UUID trackedPlayer;
	private static boolean lastJumpPressed;
	private static int usedExtraJumps;
	private static int airTicks;

	private ChainJumpClient() {
	}

	public static void tick() {
		Minecraft minecraft = Minecraft.getInstance();
		LocalPlayer player = minecraft.player;
		if (player == null) {
			reset();
			return;
		}
		if (!player.getUUID().equals(trackedPlayer)) {
			reset();
			trackedPlayer = player.getUUID();
		}
		boolean pressed = player.input.keyPresses.jump();
		boolean rising = pressed && !lastJumpPressed;
		lastJumpPressed = pressed;
		if (player.onGround()) {
			airTicks = 0;
			usedExtraJumps = 0;
			return;
		}
		airTicks++;
		if (!rising || airTicks < MIN_AIR_TICKS) {
			return;
		}
		if (player.isInWater() || player.isInLava() || player.onClimbable() || player.isFallFlying()
				|| player.getAbilities().flying || player.isPassenger() || player.isSpectator()
				|| player.isDeadOrDying()) {
			return;
		}
		int level = ChainJumpEnchantment.level(player);
		if (level <= 0 || usedExtraJumps >= level) {
			return;
		}
		usedExtraJumps++;
		player.jumpFromGround();
		ChainJumpSender.send(Tunables.chainJumpSound());
	}

	private static void reset() {
		trackedPlayer = null;
		lastJumpPressed = false;
		usedExtraJumps = 0;
		airTicks = 0;
	}
}
