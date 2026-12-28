// 传送箭命中后把箭主送到落点，命中生物则送到它的位置，并播末影珍珠的音效与粒子。

package com.practicalenchantments.content;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class TeleportArrowSupport {
	private TeleportArrowSupport() {
	}

	public static void onHit(ServerLevel level, AbstractArrow arrow, HitResult hitResult) {
		if (hitResult.getType() == HitResult.Type.MISS
				|| !arrow.getPickupItemStackOrigin().is(PeContent.item(PeContent.TELEPORT_ARROW))) {
			return;
		}
		Entity owner = arrow.getOwner();
		if (owner == null) {
			return;
		}
		Vec3 target = hitResult instanceof EntityHitResult entityHit
				? entityHit.getEntity().position()
				: hitResult.getLocation();
		if (owner instanceof ServerPlayer player) {
			player.teleport(new TeleportTransition(level, target, Vec3.ZERO, player.getYRot(), player.getXRot(),
					TeleportTransition.DO_NOTHING));
		} else {
			owner.teleport(new TeleportTransition(level, target, Vec3.ZERO, owner.getYRot(), owner.getXRot(),
					TeleportTransition.DO_NOTHING));
		}
		owner.resetFallDistance();
		for (int i = 0; i < 32; i++) {
			level.addParticle(ParticleTypes.PORTAL,
					target.x, target.y + level.getRandom().nextDouble() * 2.0, target.z,
					level.getRandom().nextGaussian(), 0.0, level.getRandom().nextGaussian());
		}
		level.playSound(null, target.x, target.y, target.z, SoundEvents.PLAYER_TELEPORT, SoundSource.PLAYERS);
		arrow.discard();
	}
}
