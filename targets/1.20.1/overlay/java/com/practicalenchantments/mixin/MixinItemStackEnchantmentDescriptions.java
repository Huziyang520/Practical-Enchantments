// 在原版附魔名后补一行模组说明；说明文本来自语言文件的 .desc 键。

package com.practicalenchantments.mixin;

import com.practicalenchantments.PracticalEnchantments;
import com.huziyang520.merlinlib.platform.Services;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public class MixinItemStackEnchantmentDescriptions {
	private static final Set<String> DESCRIBED = Set.of(
			"eye_of_judgment", "verdict", "point_blank", "sniper", "arrowfall", "mutual_destruction",
			"wildfire", "benevolent_strike", "righteous_cleave", "intimidation", "lightning_rod",
			"scavenger", "disarm");

	// EnchantmentDescriptions 自己也读同一批 .desc 键，装了它时此处不能再补，否则整行重复。
	// 判断必须懒执行：本 mixin 并入 ItemStack，其 <clinit> 在 Bootstrap 极早期运行，此时平台尚未就绪会 NPE。
	private static volatile Boolean externalDescriptions;

	private static boolean externalDescriptions() {
		Boolean cached = externalDescriptions;
		if (cached == null) {
			boolean loaded = false;
			try {
				loaded = Services.PLATFORM.isModLoaded("enchdesc");
			} catch (RuntimeException | LinkageError ignored) {
				// 平台未就绪时按未安装处理；真正调用 tooltip 时早已就绪。
			}
			cached = loaded;
			externalDescriptions = loaded;
		}
		return cached;
	}

	@Inject(method = "getTooltipLines", at = @At("RETURN"))
	private void pe$appendDescriptions(Player player, TooltipFlag flag,
									   CallbackInfoReturnable<List<Component>> cir) {
		if (externalDescriptions()) {
			return;
		}
		List<Component> lines = cir.getReturnValue();
		if (lines == null) {
			return;
		}
		ItemStack self = (ItemStack) (Object) this;
		if (self.isEmpty()) {
			return;
		}
		for (Map.Entry<Enchantment, Integer> entry : EnchantmentHelper.getEnchantments(self).entrySet()) {
			ResourceLocation id = BuiltInRegistries.ENCHANTMENT.getKey(entry.getKey());
			if (id == null || !PracticalEnchantments.MOD_ID.equals(id.getNamespace())) {
				continue;
			}
			if (!DESCRIBED.contains(id.getPath())) {
				continue;
			}
			lines.add(Component.translatable("enchantment." + PracticalEnchantments.MOD_ID + "."
					+ id.getPath() + ".desc").withStyle(ChatFormatting.DARK_GRAY));
		}
	}
}
