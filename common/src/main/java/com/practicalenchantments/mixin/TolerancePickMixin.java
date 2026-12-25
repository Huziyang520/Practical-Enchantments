// 容错的客户端补选：射线没选中实体时，在容错角度内选中偏离最小的合法目标。

package com.practicalenchantments.mixin;

import com.practicalenchantments.enchantment.weapon.ToleranceEnchantment;
import com.practicalenchantments.support.EnchantmentLevels;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LocalPlayer.class)
public abstract class TolerancePickMixin {
	@Inject(method = "raycastHitResult", at = @At("RETURN"), cancellable = true, require = 1)
	private void pe$tolerancePick(float partialTick, Entity cameraEntity, CallbackInfoReturnable<HitResult> cir) {
		LocalPlayer self = (LocalPlayer) (Object) this;
		if (cir.getReturnValue() instanceof EntityHitResult || self.isSpectator()) {
			return;
		}
		double maxAngle = ToleranceEnchantment.maxAngleDegrees(
				EnchantmentLevels.of(self.getMainHandItem(), "tolerance"));
		if (maxAngle <= 0.0D) {
			return;
		}
		Entity view = cameraEntity == null ? self : cameraEntity;
		Vec3 eye = view.getEyePosition(partialTick);
		Vec3 look = view.getViewVector(partialTick);
		if (look.lengthSqr() < 1.0E-7D) {
			return;
		}
		look = look.normalize();
		double reach = self.entityInteractionRange() + 0.5D;
		Entity best = null;
		double bestAngle = maxAngle;
		double bestDistance = Double.MAX_VALUE;
		Vec3 bestPoint = null;
		for (Entity candidate : self.level().getEntities(self, self.getBoundingBox().inflate(reach + 1.0D),
				e -> isCandidate(self, view, e))) {
			AABB box = candidate.getBoundingBox();
			if (box.distanceToSqr(eye) > reach * reach) {
				continue;
			}
			Vec3 point = closestPoint(box, eye, look, reach);
			Vec3 offset = point.subtract(eye);
			double distance = offset.length();
			if (distance < 1.0E-4D) {
				continue;
			}
			double angle = Math.toDegrees(Math.acos(Math.max(-1.0D, Math.min(1.0D,
					offset.scale(1.0D / distance).dot(look)))));
			if (angle > maxAngle + 1.0E-6D) {
				continue;
			}
			if (angle < bestAngle - 1.0E-6D || (Math.abs(angle - bestAngle) <= 1.0E-6D && distance < bestDistance)) {
				if (isVisible(self, eye, point)) {
					best = candidate;
					bestAngle = angle;
					bestDistance = distance;
					bestPoint = point;
				}
			}
		}
		if (best == null) {
			return;
		}
		Vec3 end = eye.add(look.scale(reach + 1.0D));
		Entity picked = best;
		AABB pickedBox = picked.getBoundingBox();
		Vec3 hitLocation = pickedBox.inflate(0.15D).clip(eye, end)
				.orElse(bestPoint != null ? bestPoint : pickedBox.getCenter());
		cir.setReturnValue(new EntityHitResult(picked, hitLocation));
	}

	private static Vec3 closestPoint(AABB box, Vec3 eye, Vec3 look, double reach) {
		double t = box.getCenter().subtract(eye).dot(look);
		t = Math.max(0.0D, Math.min(reach + 1.0D, t));
		Vec3 point = eye.add(look.scale(t));
		return new Vec3(
				Math.max(box.minX, Math.min(box.maxX, point.x)),
				Math.max(box.minY, Math.min(box.maxY, point.y)),
				Math.max(box.minZ, Math.min(box.maxZ, point.z)));
	}

	private static boolean isCandidate(LocalPlayer self, Entity view, Entity entity) {
		return entity != self && entity != view && !(entity instanceof Player) && !entity.isSpectator()
				&& entity.isAlive() && entity.isPickable() && entity.isAttackable();
	}

	private static boolean isVisible(LocalPlayer self, Vec3 eye, Vec3 target) {
		Vec3 end = eye.add(target.subtract(eye).scale(0.98D));
		BlockHitResult blockHit = self.level().clip(new ClipContext(eye, end,
				ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, self));
		return blockHit.getType() == HitResult.Type.MISS
				|| eye.distanceTo(blockHit.getLocation()) >= eye.distanceTo(target) - 0.1D;
	}
}
