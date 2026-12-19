// 霸体：受击只掉血——不击退、不打断疾跑、不播受击音效与受击动画。

package com.practicalenchantments.mixin;

import com.practicalenchantments.content.SuperArmorContent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class SuperArmorMixin {
	@Unique
	private Vec3 pe$superArmorMotion;
	@Unique
	private boolean pe$superArmorSprinting;
	@Unique
	private int pe$superArmorHurtTime;
	@Unique
	private int pe$superArmorHurtDuration;
	@Unique
	private boolean pe$superArmorSaved;

	@Inject(method = "hurtServer", at = @At("HEAD"), require = 1)
	private void pe$superArmorSave(ServerLevel level, DamageSource source, float amount,
			CallbackInfoReturnable<Boolean> info) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (!SuperArmorContent.active(self)) {
			return;
		}
		this.pe$superArmorMotion = self.getDeltaMovement();
		this.pe$superArmorSprinting = self.isSprinting();
		this.pe$superArmorHurtTime = self.hurtTime;
		this.pe$superArmorHurtDuration = self.hurtDuration;
		this.pe$superArmorSaved = true;
	}

	@Inject(method = "hurtServer", at = @At("RETURN"), require = 1)
	private void pe$superArmorRestore(ServerLevel level, DamageSource source, float amount,
			CallbackInfoReturnable<Boolean> info) {
		if (!this.pe$superArmorSaved) {
			return;
		}
		this.pe$superArmorSaved = false;
		LivingEntity self = (LivingEntity) (Object) this;
		self.setDeltaMovement(this.pe$superArmorMotion);
		self.hurtTime = this.pe$superArmorHurtTime;
		self.hurtDuration = this.pe$superArmorHurtDuration;
		if (this.pe$superArmorSprinting && !self.isSprinting()) {
			self.setSprinting(true);
		}
	}

	@Inject(method = "dealDefaultKnockback", at = @At("HEAD"), cancellable = true, require = 1)
	private void pe$superArmorNoKnockback(DamageSource source, float amount, boolean hurtSound,
			CallbackInfo info) {
		if (SuperArmorContent.active((LivingEntity) (Object) this)) {
			info.cancel();
		}
	}

	@Inject(method = "playHurtSound", at = @At("HEAD"), cancellable = true, require = 1)
	private void pe$superArmorNoHurtSound(DamageSource source, CallbackInfo info) {
		if (SuperArmorContent.active((LivingEntity) (Object) this)) {
			info.cancel();
		}
	}

	@Inject(method = "playSecondaryHurtSound", at = @At("HEAD"), cancellable = true, require = 1)
	private void pe$superArmorNoSecondaryHurtSound(DamageSource source, CallbackInfo info) {
		if (SuperArmorContent.active((LivingEntity) (Object) this)) {
			info.cancel();
		}
	}
}
