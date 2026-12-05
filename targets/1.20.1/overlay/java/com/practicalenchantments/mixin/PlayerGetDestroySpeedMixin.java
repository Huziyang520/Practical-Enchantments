// 浮空速掘：消除空中挖掘速度惩罚。

package com.practicalenchantments.mixin;

import com.practicalenchantments.config.Tunables;
import com.practicalenchantments.content.AmuletSupport;
import com.practicalenchantments.enchantment.armor.AerialHasteEnchantment;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerGetDestroySpeedMixin {
	private static Enchantment practical$aerialHaste;

	@Inject(method = "getDestroySpeed(Lnet/minecraft/world/level/block/state/BlockState;)F",
		at = @At("RETURN"), cancellable = true, require = 1)
	private void practicalenchantments$cancelAirbornePenalty(BlockState state, CallbackInfoReturnable<Float> cir) {
		@SuppressWarnings("DataFlowIssue")
		Player self = (Player) (Object) this;

		if (self.onGround()) {
			return;
		}

		if (hasAerialHaste(self)) {
			cir.setReturnValue(cir.getReturnValueF() * (float) Tunables.aerialHasteSpeedFactor());
		}
	}

	private static boolean hasAerialHaste(Player player) {
		Enchantment enchantment = practical$aerialHaste;
		if (enchantment == null) {
			enchantment = BuiltInRegistries.ENCHANTMENT.get(new ResourceLocation(AerialHasteEnchantment.ID));
			if (enchantment == null) {
				return false;
			}
			practical$aerialHaste = enchantment;
		}
		return AmuletSupport.wornLevel(player, enchantment) > 0;
	}
}
