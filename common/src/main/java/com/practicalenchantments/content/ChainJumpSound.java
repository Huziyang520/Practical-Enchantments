// 连跳额外跳的音效：一声低沉的空气下压。

package com.practicalenchantments.content;

import com.huziyang520.merlinlib.platform.Services;
import com.practicalenchantments.PracticalEnchantments;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public final class ChainJumpSound {
	public static final Identifier JUMP_ID =
			Identifier.fromNamespaceAndPath(PracticalEnchantments.MOD_ID, "chain_jump");
	private static SoundEvent jump;

	private ChainJumpSound() {
	}

	public static void register() {
		if (jump != null) {
			return;
		}
		jump = SoundEvent.createVariableRangeEvent(JUMP_ID);
		Services.REGISTRATIONS.register(BuiltInRegistries.SOUND_EVENT, JUMP_ID, () -> jump);
	}

	public static SoundEvent jump() {
		return jump;
	}
}
