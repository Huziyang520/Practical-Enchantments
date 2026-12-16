// 被孤立附魔武器命中过的生物所带的标记。

package com.practicalenchantments.enchantment.weapon;

public interface IsolationMark {
	void pe$setIsolated(boolean isolated);

	boolean pe$isIsolated();
}
