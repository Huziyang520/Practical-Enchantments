// 服务端把斯安威斯坦当前加速百分比发给对应玩家的唯一出口：两端各自装上实现。

package com.practicalenchantments.network;

import java.util.function.BiConsumer;
import net.minecraft.server.level.ServerPlayer;

public final class SandevistanSyncSender {
	private static BiConsumer<ServerPlayer, Integer> sink;

	private SandevistanSyncSender() {
	}

	public static void install(BiConsumer<ServerPlayer, Integer> sender) {
		sink = sender;
	}

	public static void send(ServerPlayer player, int bonusPercent) {
		if (sink != null) {
			sink.accept(player, bonusPercent);
		}
	}
}
