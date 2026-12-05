// 焚灭击杀的生物不掉物品：1.20.1 的战利品表、装备与生物特有掉落最终都走这里，经验球不走。

package com.practicalenchantments.mixin;

import com.practicalenchantments.enchantment.support.KillMarks;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class IncinerateDropMixin {
	@Inject(method = "spawnAtLocation(Lnet/minecraft/world/item/ItemStack;F)"
			+ "Lnet/minecraft/world/entity/item/ItemEntity;", at = @At("HEAD"),
			cancellable = true, require = 1)
	private void practicalenchantments$skipIncineratedDrops(ItemStack stack, float offset,
			CallbackInfoReturnable<ItemEntity> info) {
		if (((Entity) (Object) this) instanceof LivingEntity victim && KillMarks.isIncinerated(victim)) {
			info.setReturnValue(null);
		}
	}
}
