// 「刺棘可用于盾」开启时，原版不再结算手部刺棘，交给 ShieldThornsMixin 统一处理。

package com.practicalenchantments.mixin;

import com.practicalenchantments.config.VanillaTweaks;
import com.practicalenchantments.support.EnchantmentLevels;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(EnchantmentHelper.class)
public class ThornsShieldSlotMixin {
	@Redirect(method = "doPostHurtEffects(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/Entity;)V",
			at = @At(value = "INVOKE",
					target = "Lnet/minecraft/world/entity/LivingEntity;getAllSlots()Ljava/lang/Iterable;"),
			require = 1)
	private static Iterable<ItemStack> practicalenchantments$skipHandThorns(LivingEntity target) {
		// 双手也在这条结算里；手上带刺棘时只留护甲槽，手部改由自己的结算处理。
		boolean handThorns = EnchantmentLevels.ofFull(target.getMainHandItem(), "minecraft:thorns") > 0
				|| EnchantmentLevels.ofFull(target.getOffhandItem(), "minecraft:thorns") > 0;
		if (VanillaTweaks.thornsShield() && handThorns) {
			return target.getArmorSlots();
		}
		return target.getAllSlots();
	}
}