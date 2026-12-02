// 26.1-26.2 没有数据包酿造配方，三种药水只能在这里用代码注册。

package com.practicalenchantments.content;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionBrewing;

public final class RangeWrathBrewing {
	private static final Identifier AWKWARD_ID = Identifier.withDefaultNamespace("awkward");

	private RangeWrathBrewing() {
	}

	public static void apply(PotionBrewing.Builder builder) {
		Holder<Potion> awkward = potion(AWKWARD_ID);
		if (awkward == null) {
			return;
		}
		// 与 26.3 的 data/practical_enchantments/recipe/brewing 一一对应：下界菌 → 普通，红石 → 延时
		mix(builder, awkward, Items.WARPED_FUNGUS, PeEffects.DIZZINESS_POTION);
		mix(builder, awkward, Items.CRIMSON_FUNGUS, PeEffects.PANIC_POTION);
		mix(builder, awkward, Items.MAGMA_BLOCK, WrathContent.POTION_ID);
		mix(builder, PeEffects.DIZZINESS_POTION, Items.REDSTONE, PeEffects.LONG_DIZZINESS_POTION);
		mix(builder, PeEffects.PANIC_POTION, Items.REDSTONE, PeEffects.LONG_PANIC_POTION);
		mix(builder, WrathContent.POTION_ID, Items.REDSTONE, WrathContent.LONG_POTION_ID);
		// 喷溅 / 滞留对所有药水通用，原版已注册；这里补上以防本版本的容器配方表被清空
		builder.addContainerRecipe(Items.POTION, Items.GUNPOWDER, Items.SPLASH_POTION);
		builder.addContainerRecipe(Items.SPLASH_POTION, Items.DRAGON_BREATH, Items.LINGERING_POTION);
	}

	private static void mix(PotionBrewing.Builder builder, Identifier from, net.minecraft.world.item.Item reagent,
			Identifier to) {
		mix(builder, potion(from), reagent, to);
	}

	private static void mix(PotionBrewing.Builder builder, Holder<Potion> from, net.minecraft.world.item.Item reagent,
			Identifier to) {
		Holder<Potion> output = potion(to);
		if (from != null && output != null) {
			builder.addMix(from, reagent, output);
		}
	}

	private static Holder<Potion> potion(Identifier id) {
		return BuiltInRegistries.POTION.get(id).orElse(null);
	}
}
