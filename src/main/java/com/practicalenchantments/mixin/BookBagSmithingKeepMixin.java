// 书袋用锻造台升级时保留原有内容（内容存在底材 NBT 的 Inventory 键下）。

package com.practicalenchantments.mixin;

import com.practicalenchantments.content.BookBagStorage;
import com.practicalenchantments.content.PeContent;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SmithingTransformRecipe.class)
public class BookBagSmithingKeepMixin {
	@Inject(method = "assemble(Lnet/minecraft/world/Container;Lnet/minecraft/core/RegistryAccess;)Lnet/minecraft/world/item/ItemStack;",
			at = @At("RETURN"), require = 1)
	private void pe$keepContents(Container input, RegistryAccess registries,
			CallbackInfoReturnable<ItemStack> callback) {
		ItemStack result = callback.getReturnValue();
		if (result == null || result.isEmpty() || !result.is(PeContent.item(PeContent.BOOK_BAG_NETHERITE))) {
			return;
		}
		// 锻造容器：0 = 模板，1 = 底材，2 = 附加物。
		ItemStack base = input.getItem(1);
		if (!BookBagStorage.isBag(base)) {
			return;
		}
		CompoundTag contents = base.getTagElement(BookBagStorage.TAG_ITEMS);
		if (contents != null) {
			result.getOrCreateTag().put(BookBagStorage.TAG_ITEMS, contents.copy());
		}
	}
}