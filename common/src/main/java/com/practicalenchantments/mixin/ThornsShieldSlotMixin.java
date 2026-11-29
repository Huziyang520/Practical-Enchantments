// 「刺棘可用于盾」开启时，盾上的刺棘不再走原版结算，改为由 ShieldThornsMixin 自己处理。

package com.practicalenchantments.mixin;

import com.huziyang520.merlinlib.api.MerlinApi;
import com.practicalenchantments.config.VanillaTweaks;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Enchantment.class)
public abstract class ThornsShieldSlotMixin {
	private static final String THORNS_KEY = "enchantment.minecraft.thorns";

	@Inject(method = "matchingSlot", at = @At("HEAD"), cancellable = true, require = 1)
	private void practicalenchantments$skipShieldThorns(EquipmentSlot slot, CallbackInfoReturnable<Boolean> cir) {
		// 刺棘只会出现在胸甲或盾上；手部槽位上的刺棘必然是盾，交给自己的结算。
		if (slot != EquipmentSlot.OFFHAND && slot != EquipmentSlot.MAINHAND) {
			return;
		}
		if (!VanillaTweaks.thornsShield()) {
			return;
		}
		if (THORNS_KEY.equals(MerlinApi.enchantmentText().key((Enchantment) (Object) this))) {
			cir.setReturnValue(false);
		}
	}
}
