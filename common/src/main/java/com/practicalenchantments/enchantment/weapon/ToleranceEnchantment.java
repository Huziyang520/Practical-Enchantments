// 容错：近战武器的容错角度，随等级提高。

package com.practicalenchantments.enchantment.weapon;

import com.practicalenchantments.PracticalEnchantments;
import com.practicalenchantments.config.Tunables;

public final class ToleranceEnchantment {
	public static final String ID = PracticalEnchantments.MOD_ID + ":tolerance";

	private ToleranceEnchantment() {
	}

	public static double maxAngleDegrees(int level) {
		if (level <= 0) {
			return 0.0D;
		}
		return Tunables.toleranceAngleBaseDegrees() + Tunables.toleranceAnglePerLevelDegrees() * (level - 1);
	}
}
