// 盖亚：受到的伤害减少 20%，摔落伤害减少 95%。

package com.practicalenchantments.mixin;

import com.practicalenchantments.enchantment.armor.GaiaEnchantment;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LivingEntity.class)
public abstract class GaiaDamageMixin {
	@ModifyVariable(method = "hurtServer", at = @At("HEAD"), argsOnly = true, index = 3, require = 1)
	private float practicalenchantments$gaiaDamage(float amount, ServerLevel level, DamageSource source) {
		if ((Object) this instanceof ServerPlayer player
				&& GaiaEnchantment.equippedSlot(player) != null) {
			return amount * GaiaEnchantment.damageMultiplier(source);
		}
		return amount;
	}
}
