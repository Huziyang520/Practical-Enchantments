// 三种药水的酿造混合：1.21.1 用代码注册，没有数据包配方。

package com.practicalenchantments.content;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.Potions;

public final class WrathBrewing {
	private WrathBrewing() {
	}

	public static void register(PotionBrewing.Builder builder, HolderLookup.Provider registries) {
		// 与 26.3 的 recipe/brewing 一一对应：菌/岩浆块 → 普通药水，红石 → 延时药水；
		// 喷溅、滞留、药箭由原版容器配方按容器转换，不必逐条登记。
		mix(builder, registries, Potions.AWKWARD, Items.WARPED_FUNGUS, PeEffects.DIZZINESS_POTION);
		mix(builder, registries, Potions.AWKWARD, Items.CRIMSON_FUNGUS, PeEffects.PANIC_POTION);
		mix(builder, registries, Potions.AWKWARD, Items.MAGMA_BLOCK, WrathContent.POTION_ID);
		mix(builder, registries, PeEffects.DIZZINESS_POTION, Items.REDSTONE, PeEffects.LONG_DIZZINESS_POTION);
		mix(builder, registries, PeEffects.PANIC_POTION, Items.REDSTONE, PeEffects.LONG_PANIC_POTION);
		mix(builder, registries, WrathContent.POTION_ID, Items.REDSTONE, WrathContent.LONG_POTION_ID);
		builder.addContainerRecipe(Items.POTION, Items.GUNPOWDER, Items.SPLASH_POTION);
		builder.addContainerRecipe(Items.SPLASH_POTION, Items.DRAGON_BREATH, Items.LINGERING_POTION);
	}

	private static void mix(PotionBrewing.Builder builder, HolderLookup.Provider registries, Holder<Potion> from,
			Item reagent, ResourceLocation to) {
		Holder<Potion> output = potion(registries, to);
		if (from != null && output != null) {
			builder.addMix(from, reagent, output);
		}
	}

	private static void mix(PotionBrewing.Builder builder, HolderLookup.Provider registries, ResourceLocation from,
			Item reagent, ResourceLocation to) {
		mix(builder, registries, potion(registries, from), reagent, to);
	}

	private static Holder<Potion> potion(HolderLookup.Provider registries, ResourceLocation id) {
		var lookup = registries.lookup(Registries.POTION);
		if (lookup.isEmpty()) {
			return null;
		}
		return lookup.get().get(ResourceKey.create(Registries.POTION, id)).orElse(null);
	}
}
