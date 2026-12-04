// 护身符的历史铁砧惩罚：读取修复代价时按材质上限截断，避免反复修理让 RepairCost 指数膨胀。

package com.practicalenchantments.mixin;

import com.practicalenchantments.content.AmuletSupport;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class AmuletRepairCostMixin {
	@Inject(method = "getBaseRepairCost", at = @At("RETURN"), cancellable = true, require = 1)
	private void practicalenchantments$capAmuletRepairCost(CallbackInfoReturnable<Integer> info) {
		ItemStack self = (ItemStack) (Object) this;
		if (!AmuletSupport.isAmulet(self)) {
			return;
		}
		int cap = AmuletSupport.repairCostCap(self);
		if (info.getReturnValueI() > cap) {
			info.setReturnValue(cap);
		}
	}
}
