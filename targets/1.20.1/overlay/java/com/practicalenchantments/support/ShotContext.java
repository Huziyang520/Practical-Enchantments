// 1.20.1 的箭不记武器，射出期间用这里暂存当前武器。

package com.practicalenchantments.support;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;

public final class ShotContext {
	private static final Map<AbstractArrow, ItemStack> WEAPONS =
			Collections.synchronizedMap(new WeakHashMap<>());
	private static ItemStack weapon = ItemStack.EMPTY;

	private ShotContext() {
	}

	public static void begin(ItemStack stack) {
		weapon = stack == null ? ItemStack.EMPTY : stack;
	}

	public static ItemStack weapon() {
		return weapon;
	}

	public static void end() {
		weapon = ItemStack.EMPTY;
	}

	/** 射出瞬间把武器记在这支箭上：命中时已经离开射击上下文，不能再读静态字段。 */
	public static void bind(AbstractArrow arrow, ItemStack stack) {
		if (arrow == null || stack == null || stack.isEmpty()) {
			return;
		}
		WEAPONS.put(arrow, stack.copy());
	}

	public static ItemStack weaponOf(AbstractArrow arrow) {
		ItemStack stack = arrow == null ? null : WEAPONS.get(arrow);
		return stack == null ? ItemStack.EMPTY : stack;
	}
}
