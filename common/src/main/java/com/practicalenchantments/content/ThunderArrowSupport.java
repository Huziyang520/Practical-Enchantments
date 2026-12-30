// 雷鸣箭命中后在命中生物处或落点召唤一道闪电。

package com.practicalenchantments.content;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public final class ThunderArrowSupport {
	private ThunderArrowSupport() {
	}

	public static void onHit(ServerLevel level, AbstractArrow arrow, HitResult hitResult) {
		if (hitResult.getType() == HitResult.Type.MISS
				|| !arrow.getPickupItemStackOrigin().is(PeContent.item(PeContent.THUNDER_ARROW))) {
			return;
		}
		BlockPos pos = hitResult instanceof EntityHitResult entityHit
				? entityHit.getEntity().blockPosition()
				: BlockPos.containing(hitResult.getLocation());
		LightningBolt bolt = EntityTypes.LIGHTNING_BOLT.spawn(level, pos, EntitySpawnReason.TRIGGERED);
		if (bolt != null && arrow.getOwner() instanceof ServerPlayer player) {
			bolt.setCause(player);
		}
	}
}