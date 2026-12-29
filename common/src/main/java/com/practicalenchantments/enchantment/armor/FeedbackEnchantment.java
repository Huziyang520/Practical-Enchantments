// 反哺：狼铠附魔，狼回复生命时让主人回复一半血量（单次上限 10 点）。

package com.practicalenchantments.enchantment.armor;

import com.practicalenchantments.config.Tunables;
import com.practicalenchantments.support.EnchantIds;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.item.ItemStack;

public final class FeedbackEnchantment {
	public static final String ID = "practical_enchantments:feedback";

	private FeedbackEnchantment() {
	}

	public static void onWolfHealed(LivingEntity healed, float gained) {
		if (gained <= 0.0F || healed.level().isClientSide() || !(healed instanceof Wolf wolf) || !wolf.isTame()) {
			return;
		}
		ItemStack armor = wolf.getBodyArmorItem();
		if (EnchantIds.levelOf(armor, ID) <= 0) {
			return;
		}
		LivingEntity owner = wolf.getOwner();
		if (owner == null || owner == wolf || owner.isDeadOrDying()) {
			return;
		}
		float cap = (float) Tunables.feedbackMaxHeal();
		float amount = Math.min(gained * (float) Tunables.feedbackHealRatio(), cap);
		if (amount > 0.0F) {
			owner.heal(amount);
		}
	}
}