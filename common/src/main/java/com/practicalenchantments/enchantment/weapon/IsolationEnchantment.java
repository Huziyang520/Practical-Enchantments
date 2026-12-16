// 孤立：命中首领僵尸不触发增援，命中僵尸猪灵或猪灵时不向同伴传播仇恨。

package com.practicalenchantments.enchantment.weapon;

import com.practicalenchantments.PracticalEnchantments;
import com.practicalenchantments.support.EnchantIds;
import net.minecraft.resources.Identifier;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.ItemStack;

public final class IsolationEnchantment {
	public static final String ID = PracticalEnchantments.MOD_ID + ":isolation";
	public static final Identifier LEADER_MODIFIER = Identifier.withDefaultNamespace("leader_zombie_bonus");

	private IsolationEnchantment() {
	}

	public static boolean usedBy(DamageSource source) {
		ItemStack weapon = source.getWeaponItem();
		return weapon != null && EnchantIds.levelOf(weapon, ID) > 0;
	}

	public static boolean isLeader(Zombie zombie) {
		AttributeInstance chance = zombie.getAttribute(Attributes.SPAWN_REINFORCEMENTS_CHANCE);
		return chance != null && chance.getModifier(LEADER_MODIFIER) != null;
	}

	public static boolean blocksReinforcement(Zombie zombie) {
		return isMarked(zombie) && isLeader(zombie);
	}

	public static boolean isMarked(LivingEntity entity) {
		return entity instanceof IsolationMark mark && mark.pe$isIsolated();
	}
}
