// 26.1.2 没有数据包酿造配方，喷溅/滞留/药箭的时长缩放只能在这里补，取值与 26.3 的 recipe/brewing 逐条一致。

package com.practicalenchantments.mixin;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.PotionContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PotionBrewing.class)
public abstract class PotionDurationScaleMixin {
	@Inject(method = "mix", at = @At("RETURN"), cancellable = true, require = 1)
	private void practicalenchantments$applyDurationScale(ItemStack ingredient, ItemStack source,
			CallbackInfoReturnable<ItemStack> info) {
		ItemStack result = info.getReturnValue();
		Float scale = practicalenchantments$scaleFor(result);
		if (scale != null) {
			result.set(DataComponents.POTION_DURATION_SCALE, scale);
			info.setReturnValue(result);
		}
	}

	private static Float practicalenchantments$scaleFor(ItemStack stack) {
		if (stack == null || stack.isEmpty()) {
			return null;
		}
		PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
		if (contents == null || contents.potion().isEmpty()) {
			return null;
		}
		Identifier id = BuiltInRegistries.POTION.getKey(contents.potion().get().value());
		if (id == null || !"practical_enchantments".equals(id.getNamespace())) {
			return null;
		}
		boolean splash = stack.is(Items.SPLASH_POTION);
		boolean lingering = stack.is(Items.LINGERING_POTION);
		boolean tipped = stack.is(Items.TIPPED_ARROW);
		if (!splash && !lingering && !tipped) {
			return null;
		}
		float value = switch (id.getPath()) {
			case "dizziness" -> splash || lingering ? 0.2667F : 0.1333F;
			case "long_dizziness" -> splash || lingering ? 0.25F : 0.1333F;
			case "panic" -> splash ? 0.1778F : lingering ? 0.2222F : 0.1111F;
			case "long_panic" -> splash ? 0.2F : lingering ? 0.24F : 0.12F;
			default -> -1.0F;
		};
		return value < 0.0F ? null : value;
	}
}