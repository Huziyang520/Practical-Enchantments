// 斯安威斯坦的音效：启动时一声时间凝滞般的低鸣。

package com.practicalenchantments.content;

import com.huziyang520.merlinlib.platform.Services;
import com.practicalenchantments.PracticalEnchantments;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public final class SandevistanSound {
	public static final Identifier START_ID =
			Identifier.fromNamespaceAndPath(PracticalEnchantments.MOD_ID, "sandevistan_start");
	private static SoundEvent start;

	private SandevistanSound() {
	}

	public static void register() {
		if (start != null) {
			return;
		}
		start = SoundEvent.createVariableRangeEvent(START_ID);
		Services.REGISTRATIONS.register(BuiltInRegistries.SOUND_EVENT, START_ID, () -> start);
	}

	public static SoundEvent start() {
		return start;
	}
}
