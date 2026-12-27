// 本模组的配方序列化器。书袋升级是代码配方，没有 json 文件。

package com.practicalenchantments.content;

import com.huziyang520.merlinlib.platform.Services;
import com.mojang.serialization.MapCodec;
import com.practicalenchantments.PracticalEnchantments;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import org.jspecify.annotations.Nullable;

public final class PeRecipes {
	private static final Identifier BOOK_BAG_UPGRADE =
			Identifier.fromNamespaceAndPath(PracticalEnchantments.MOD_ID, "book_bag_upgrade");
	private static final Identifier FLETCHING =
			Identifier.fromNamespaceAndPath(PracticalEnchantments.MOD_ID, "fletching");
	private static final Identifier FLETCHING_POTION_ARROW =
			Identifier.fromNamespaceAndPath(PracticalEnchantments.MOD_ID, "fletching_potion_arrow");
	@Nullable
	private static RecipeSerializer<BookBagUpgradeRecipe> bookBagUpgrade;
	@Nullable
	private static RecipeType<FletchingRecipe> fletchingType;
	@Nullable
	private static RecipeSerializer<FletchingShapelessRecipe> fletchingShapeless;
	@Nullable
	private static RecipeSerializer<FletchingPotionArrowRecipe> fletchingPotionArrow;

	private PeRecipes() {
	}

	public static void register() {
		if (bookBagUpgrade != null) {
			return;
		}
		bookBagUpgrade = new RecipeSerializer<>(MapCodec.unit(BookBagUpgradeRecipe.INSTANCE),
				StreamCodec.unit(BookBagUpgradeRecipe.INSTANCE));
		RecipeSerializer<BookBagUpgradeRecipe> serializer = bookBagUpgrade;
		Services.REGISTRATIONS.register(BuiltInRegistries.RECIPE_SERIALIZER, BOOK_BAG_UPGRADE, () -> serializer);
		fletchingType = new RecipeType<>() {
		};
		RecipeType<FletchingRecipe> type = fletchingType;
		Services.REGISTRATIONS.register(BuiltInRegistries.RECIPE_TYPE, FLETCHING, () -> type);
		fletchingShapeless = new RecipeSerializer<>(FletchingShapelessRecipe.MAP_CODEC,
				FletchingShapelessRecipe.STREAM_CODEC);
		RecipeSerializer<FletchingShapelessRecipe> shapeless = fletchingShapeless;
		Services.REGISTRATIONS.register(BuiltInRegistries.RECIPE_SERIALIZER, FLETCHING, () -> shapeless);
		fletchingPotionArrow = new RecipeSerializer<>(FletchingPotionArrowRecipe.MAP_CODEC,
				FletchingPotionArrowRecipe.STREAM_CODEC);
		RecipeSerializer<FletchingPotionArrowRecipe> potionArrow = fletchingPotionArrow;
		Services.REGISTRATIONS.register(BuiltInRegistries.RECIPE_SERIALIZER, FLETCHING_POTION_ARROW,
				() -> potionArrow);
	}

	public static RecipeType<FletchingRecipe> fletchingType() {
		if (fletchingType == null) {
			throw new IllegalStateException("[PracticalEnchantments] the fletching recipe type is not registered");
		}
		return fletchingType;
	}

	public static RecipeSerializer<FletchingShapelessRecipe> fletchingShapeless() {
		if (fletchingShapeless == null) {
			throw new IllegalStateException("[PracticalEnchantments] the fletching serializer is not registered");
		}
		return fletchingShapeless;
	}

	public static RecipeSerializer<FletchingPotionArrowRecipe> fletchingPotionArrow() {
		if (fletchingPotionArrow == null) {
			throw new IllegalStateException("[PracticalEnchantments] the potion arrow serializer is not registered");
		}
		return fletchingPotionArrow;
	}

	public static RecipeSerializer<BookBagUpgradeRecipe> bookBagUpgrade() {
		if (bookBagUpgrade == null) {
			throw new IllegalStateException("[PracticalEnchantments] the book bag recipe serializer is not registered");
		}
		return bookBagUpgrade;
	}
}
