// 爆炸箭命中后以落点引爆，威力为 TNT 的一半；武器带火矢时爆炸留下火焰。

package com.practicalenchantments.content;

import com.practicalenchantments.support.EnchantmentLevels;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class ExplosiveArrowSupport {
	private static final float EXPLOSION_POWER = 2.0F;

	private ExplosiveArrowSupport() {
	}

	public static void onHit(ServerLevel level, AbstractArrow arrow, HitResult hitResult) {
		if (hitResult.getType() == HitResult.Type.MISS
				|| !arrow.getPickupItemStackOrigin().is(PeContent.item(PeContent.EXPLOSIVE_ARROW))) {
			return;
		}
		ItemStack weapon = arrow.getWeaponItem();
		boolean fire = EnchantmentLevels.ofFull(weapon, "minecraft:flame") > 0;
		Vec3 position = hitResult.getLocation();
		level.explode(arrow, position.x, position.y, position.z,
				EXPLOSION_POWER, fire, Level.ExplosionInteraction.MOB);
		arrow.discard();
	}
}
