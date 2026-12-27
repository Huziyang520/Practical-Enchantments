// 客户端发包的唯一出口：两端各自在客户端入口里装上实现。

package com.practicalenchantments.network;

public final class ChainJumpSender {
	private static java.util.function.Consumer<Boolean> sink;

	private ChainJumpSender() {
	}

	public static void install(java.util.function.Consumer<Boolean> sender) {
		sink = sender;
	}

	public static void send(boolean sound) {
		if (sink != null) {
			sink.accept(sound);
		}
	}
}
