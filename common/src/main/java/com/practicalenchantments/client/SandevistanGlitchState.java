// 客户端保存的斯安威斯坦当前加速百分比（由服务端同步），故障线叠层只读它。

package com.practicalenchantments.client;

public final class SandevistanGlitchState {
	private static volatile int bonusPercent;

	private SandevistanGlitchState() {
	}

	public static int bonusPercent() {
		return bonusPercent;
	}

	public static void setBonusPercent(int value) {
		bonusPercent = value;
	}
}
