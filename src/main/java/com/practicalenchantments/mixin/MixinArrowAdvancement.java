// 弓箭进度：单次最终伤害达标，以及治疗箭命中亡灵。

package com.practicalenchantments.mixin;

import com.huziyang520.merlinlib.mixin.AbstractArrowAccessor;
import com.practicalenchantments.advancement.PeAdvancementTriggers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public class MixinArrowAdvancement {
	@Inject(method = "actuallyHurt", at = @At("RETURN"))
	private void pe$arrowProgress(DamageSource source, float amount, CallbackInfo info) {
		if (!(source.getDirectEntity() instanceof AbstractArrow arrow)
				|| !(source.getEntity() instanceof ServerPlayer player)) {
			return;
		}
		LivingEntity victim = (LivingEntity) (Object) this;
		if (amount >= PeAdvancementTriggers.BIG_BOW_DAMAGE) {
			PeAdvancementTriggers.bigBowHit(player, amount);
		}
		if (victim.isInvertedHealAndHarm() && isHealingArrow(arrow)) {
			PeAdvancementTriggers.healingArrowUndead(player);
		}
	}

	private static boolean isHealingArrow(AbstractArrow arrow) {
		// 1.20.1 的箭没有药水组件，读它携带的箭物品上的药水。
		ItemStack stack = ((AbstractArrowAccessor) arrow).merlinlib$getPickupItem();
		if (stack.isEmpty()) {
			return false;
		}
		var potion = PotionUtils.getPotion(stack);
		return potion == Potions.HEALING || potion == Potions.STRONG_HEALING;
	}
}
