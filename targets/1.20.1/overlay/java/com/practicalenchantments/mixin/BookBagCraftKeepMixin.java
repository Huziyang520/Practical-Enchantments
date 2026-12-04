// 书袋升级用合成台时保留原有内容（原版配方产物只复制模板，不带输入物品的 NBT）。

package com.practicalenchantments.mixin;

import com.practicalenchantments.content.BookBagItem;
import com.practicalenchantments.content.BookBagStorage;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.ShapedRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ShapedRecipe.class)
public class BookBagCraftKeepMixin {
	@Inject(method = "assemble(Lnet/minecraft/world/inventory/CraftingContainer;Lnet/minecraft/core/RegistryAccess;)Lnet/minecraft/world/item/ItemStack;",
			at = @At("RETURN"), require = 1)
	private void pe$keepContents(CraftingContainer input, RegistryAccess registries,
			CallbackInfoReturnable<ItemStack> callback) {
		ItemStack result = callback.getReturnValue();
		if (result == null || result.isEmpty() || !(result.getItem() instanceof BookBagItem)) {
			return;
		}
		// 遍历整个网格找书袋，不绑定配方图案里的固定槽位。
		for (int slot = 0; slot < input.getContainerSize(); slot++) {
			ItemStack ingredient = input.getItem(slot);
			if (!(ingredient.getItem() instanceof BookBagItem)) {
				continue;
			}
			CompoundTag contents = ingredient.getTagElement(BookBagStorage.TAG_ITEMS);
			if (contents != null) {
				result.getOrCreateTag().put(BookBagStorage.TAG_ITEMS, contents.copy());
			}
			return;
		}
	}
}