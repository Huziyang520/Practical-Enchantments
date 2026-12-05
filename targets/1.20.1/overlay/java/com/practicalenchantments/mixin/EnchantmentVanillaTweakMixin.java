// 原版附魔的适用范围：力量可上弩、刺棘可上盾、覆皮排除皮革装备与护身符。
// 盾上的刺棘只在举盾受击时结算，由 ShieldThornsMixin 负责，这里只放开能否附上。

package com.practicalenchantments.mixin;

import com.practicalenchantments.config.VanillaTweaks;
import com.practicalenchantments.enchantment.armor.HideSkinEnchantment;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Enchantment.class)
public abstract class EnchantmentVanillaTweakMixin {
	private static final String POWER_KEY = "enchantment.minecraft.power";
	private static final String THORNS_KEY = "enchantment.minecraft.thorns";
	private static final String SWIFT_ARROW_KEY = "enchantment.practical_enchantments.swift_arrow";
	private static final String HIDE_SKIN_KEY = "enchantment.practical_enchantments.hide_skin";

	@Inject(method = "canEnchant", at = @At("HEAD"), cancellable = true, require = 1)
	private void practicalenchantments$canEnchant(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
		String key = ((Enchantment) (Object) this).getDescriptionId();
		if (HIDE_SKIN_KEY.equals(key)) {
			if (HideSkinEnchantment.excluded(stack)) {
				cir.setReturnValue(false);
			}
			return;
		}
		if (POWER_KEY.equals(key) && VanillaTweaks.powerCrossbow() && stack.getItem() instanceof CrossbowItem) {
			cir.setReturnValue(true);
			return;
		}
		if (SWIFT_ARROW_KEY.equals(key) && stack.getItem() instanceof CrossbowItem) {
			cir.setReturnValue(true);
			return;
		}
		if (THORNS_KEY.equals(key) && VanillaTweaks.thornsShield() && stack.getItem() instanceof ShieldItem) {
			cir.setReturnValue(true);
		}
	}
}
