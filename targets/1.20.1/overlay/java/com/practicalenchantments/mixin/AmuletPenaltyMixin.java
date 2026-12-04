// 护身符铁砧费用：按材质系数折算总花费（铁 0.75 / 金 0.5 / 钻石 0.25 / 下界合金 0.05），并压到配置上限。
// 折算点选在原版把 cost 写入 DataSlot 的那次调用上，早于「过于昂贵」判定与 broadcastChanges，故扣费与界面都随之生效。

package com.practicalenchantments.mixin;

import com.practicalenchantments.config.Tunables;
import com.practicalenchantments.content.AmuletSupport;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(AnvilMenu.class)
public abstract class AmuletPenaltyMixin {
	// createResult 第 6 次（0 基序号 5）DataSlot.set 即 cost = baseRepairCost + 附魔花费，改其入参即可。
	@ModifyArg(method = "createResult", require = 1, index = 0,
			at = @At(value = "INVOKE",
					target = "Lnet/minecraft/world/inventory/DataSlot;set(I)V", ordinal = 5))
	private int practicalenchantments$scaleAmuletAnvilCost(int vanillaCost) {
		AnvilMenu self = (AnvilMenu) (Object) this;
		ItemStack input = self.getSlot(0).getItem();
		ItemStack addition = self.getSlot(1).getItem();
		ItemStack amulet = AmuletSupport.isAmulet(input) ? input
				: (AmuletSupport.isAmulet(addition) ? addition : ItemStack.EMPTY);
		if (amulet.isEmpty() || vanillaCost <= 0) {
			return vanillaCost;
		}
		return Math.min(Tunables.amuletAnvilCostCap(),
				Math.max(1, Math.round(vanillaCost * AmuletSupport.penaltyFactor(amulet))));
	}
}
