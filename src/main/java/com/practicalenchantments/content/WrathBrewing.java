// 药水的酿造：1.20.1 没有数据包酿造，走 Forge 的酿造注册表。

package com.practicalenchantments.content;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.registries.ForgeRegistries;

public final class WrathBrewing {
	private WrathBrewing() {
	}

	public static void register() {
		Potion wrath = potion(WrathContent.POTION_ID);
		Potion longWrath = potion(WrathContent.LONG_POTION_ID);
		if (wrath != null && longWrath != null) {
			BrewingRecipeRegistry.addRecipe(
					Ingredient.of(potion(Potions.AWKWARD)),
					Ingredient.of(Items.MAGMA_BLOCK),
					potion(wrath));
			BrewingRecipeRegistry.addRecipe(
					Ingredient.of(potion(wrath)),
					Ingredient.of(Items.REDSTONE),
					potion(longWrath));
		}

		Potion dizziness = potion(PeEffects.DIZZINESS_POTION);
		Potion longDizziness = potion(PeEffects.LONG_DIZZINESS_POTION);
		if (dizziness != null && longDizziness != null) {
			BrewingRecipeRegistry.addRecipe(
					Ingredient.of(potion(Potions.AWKWARD)),
					Ingredient.of(Items.WARPED_FUNGUS),
					potion(dizziness));
			BrewingRecipeRegistry.addRecipe(
					Ingredient.of(potion(dizziness)),
					Ingredient.of(Items.REDSTONE),
					potion(longDizziness));
		}

		Potion panic = potion(PeEffects.PANIC_POTION);
		Potion longPanic = potion(PeEffects.LONG_PANIC_POTION);
		if (panic != null && longPanic != null) {
			BrewingRecipeRegistry.addRecipe(
					Ingredient.of(potion(Potions.AWKWARD)),
					Ingredient.of(Items.CRIMSON_FUNGUS),
					potion(panic));
			BrewingRecipeRegistry.addRecipe(
					Ingredient.of(potion(panic)),
					Ingredient.of(Items.REDSTONE),
					potion(longPanic));
		}

		// 基准里「喷溅药水 + 红石 → 延时喷溅」是独立配方，原版容器转换只做 potion→splash→lingering，不覆盖这一条
		addSplashLong(dizziness, longDizziness);
		addSplashLong(panic, longPanic);
		addSplashLong(wrath, longWrath);
	}

	private static void addSplashLong(Potion from, Potion to) {
		if (from == null || to == null) {
			return;
		}
		BrewingRecipeRegistry.addRecipe(
				Ingredient.of(PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION), from)),
				Ingredient.of(Items.REDSTONE),
				PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION), to));
	}

	private static Potion potion(net.minecraft.resources.ResourceLocation id) {
		return ForgeRegistries.POTIONS.getValue(id);
	}

	private static ItemStack potion(Potion potion) {
		return PotionUtils.setPotion(new ItemStack(Items.POTION), potion);
	}
}
