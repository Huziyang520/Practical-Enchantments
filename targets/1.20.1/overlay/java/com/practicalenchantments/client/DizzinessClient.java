// 眩惑客户端：只反转本地移动输入，视角与服务端判定不受影响。

package com.practicalenchantments.client;

import com.practicalenchantments.content.PeEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;

public final class DizzinessClient {
	private DizzinessClient() {
	}

	/** 1.20.1 的输入在这一步已经算成两轴冲量，直接取反等效于对调前后左右。 */
	public static void flip(Input input) {
		if (input == null || !active()) {
			return;
		}
		input.leftImpulse = -input.leftImpulse;
		input.forwardImpulse = -input.forwardImpulse;
	}

	public static boolean active() {
		Minecraft minecraft = Minecraft.getInstance();
		return minecraft.player != null && PeEffects.hasDizziness(minecraft.player);
	}
}
