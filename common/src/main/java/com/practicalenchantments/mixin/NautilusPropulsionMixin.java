// 推进附魔对鹦鹉螺的游泳与冲刺速度加成。

package com.practicalenchantments.mixin;

import com.practicalenchantments.enchantment.armor.PropulsionEnchantment;
import net.minecraft.world.entity.animal.nautilus.AbstractNautilus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(AbstractNautilus.class)
public abstract class NautilusPropulsionMixin {
	@ModifyVariable(method = "executeRidersJump", at = @At("HEAD"), argsOnly = true, index = 1)
	private float pe$propulsionDash(float momentum) {
		return momentum * PropulsionEnchantment.dashSpeedFactor((AbstractNautilus) (Object) this);
	}

	@Redirect(method = "travelInWater", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/animal/nautilus/AbstractNautilus;getSpeed()F"))
	private float pe$propulsionSwimSpeed(AbstractNautilus nautilus) {
		return nautilus.getSpeed() * PropulsionEnchantment.swimSpeedFactor(nautilus);
	}
}
