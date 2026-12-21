// 客户端发包的唯一出口：两端各自在客户端入口里装上实现。

package com.practicalenchantments.network;

public final class ChainJumpSender {
	private static Runnable sink;

	private ChainJumpSender() {
	}

	public static void install(Runnable sender) {
		sink = sender;
	}

	public static void send() {
		if (sink != null) {
			sink.run();
		}
	}
}
