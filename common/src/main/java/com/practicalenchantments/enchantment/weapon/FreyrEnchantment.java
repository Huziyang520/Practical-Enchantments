// 弗雷：主手持有时，攻击冷却结束就自动挥舞，准星对准可攻击目标时走正常玩家攻击流程。

package com.practicalenchantments.enchantment.weapon;

import com.practicalenchantments.support.EnchantmentLevels;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public final class FreyrEnchantment {
	public static final String ID = "practical_enchantments:freyr";

	private FreyrEnchantment() {
	}

	public static void tick(ServerPlayer player) {
		if (player.isSpectator() || player.isUsingItem()) {
			return;
		}
		ItemStack held = player.getMainHandItem();
		if (EnchantmentLevels.ofFull(held, ID) <= 0) {
			return;
		}
		if (player.getAttackStrengthScale(0.5F) < 0.99F) {
			return;
		}
		Entity target = findTarget(player, held);
		if (target != null) {
			player.attack(target);
		}
		player.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, true);
		player.resetAttackStrengthTicker();
	}

	private static Entity findTarget(ServerPlayer player, ItemStack weapon) {
		double reach = player.entityInteractionRange();
		Vec3 eye = player.getEyePosition();
		Vec3 look = player.getViewVector(1.0F);
		if (look.lengthSqr() < 1.0E-7D) {
			return null;
		}
		look = look.normalize();
		Vec3 end = eye.add(look.scale(reach));
		AABB search = player.getBoundingBox().expandTowards(look.scale(reach)).inflate(1.0D);
		EntityHitResult hit = ProjectileUtil.getEntityHitResult(player, eye, end, search,
				candidate -> candidate != player && !(candidate instanceof Player)
						&& candidate.isPickable() && candidate.isAlive() && candidate.isAttackable(),
				reach * reach);
		if (hit == null) {
			return null;
		}
		Entity target = hit.getEntity();
		return player.isWithinAttackRange(weapon, target.getBoundingBox(), 3.0D) ? target : null;
	}
}
