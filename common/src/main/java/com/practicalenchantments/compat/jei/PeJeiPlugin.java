// JEI 插件：进化附魔台掷骰与制箭台配方，含制箭台箭头点击区。

package com.practicalenchantments.compat.jei;

import com.huziyang520.merlinlib.api.MerlinApi;
import com.practicalenchantments.PracticalEnchantments;
import com.practicalenchantments.client.FletchingScreen;
import com.practicalenchantments.content.FletchingMenu;
import com.practicalenchantments.content.FletchingRecipe;
import com.practicalenchantments.content.PeContent;
import com.practicalenchantments.content.PeMenus;
import java.util.ArrayList;
import java.util.List;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Blocks;

@JeiPlugin
public final class PeJeiPlugin implements IModPlugin {
	// 与 KeenLib 铁砧砸落分类同 UID 同 recipeClass 才能对上号；未装 KeenLib 时没有该分类，这条催化剂不会被显示。
	@SuppressWarnings({"rawtypes", "unchecked"})
	private static final IRecipeType<RecipeHolder> KEENLIB_ANVIL_SMASHING = IRecipeType.create(
			Identifier.fromNamespaceAndPath("keenlib", "anvil_smashing"), RecipeHolder.class);

	@Override
	public Identifier getPluginUid() {
		return Identifier.fromNamespaceAndPath(PracticalEnchantments.MOD_ID, "jei");
	}

	@Override
	public void registerCategories(IRecipeCategoryRegistration registration) {
		registration.addRecipeCategories(new EvolutionCategory(registration.getJeiHelpers().getGuiHelper()));
		registration.addRecipeCategories(new FletchingCategory(registration.getJeiHelpers().getGuiHelper()));
	}

	@Override
	public void registerRecipes(IRecipeRegistration registration) {
		registration.addRecipes(EvolutionCategory.TYPE, MerlinApi.evolution().rules());
		List<FletchingJeiRecipe> fletching = new ArrayList<>();
		MinecraftServer server = Minecraft.getInstance().getSingleplayerServer();
		if (server != null) {
			for (RecipeHolder<?> holder : server.getRecipeManager().getRecipes()) {
				if (holder.value() instanceof FletchingRecipe recipe) {
					fletching.addAll(FletchingJeiRecipe.expand(recipe));
				}
			}
		}
		if (fletching.isEmpty()) {
			fletching.addAll(FletchingJeiRecipe.defaults());
		}
		registration.addRecipes(FletchingCategory.TYPE, fletching);
	}

	@Override
	public void registerGuiHandlers(IGuiHandlerRegistration registration) {
		registration.addRecipeClickArea(FletchingScreen.class, 86, 32, 24, 20, FletchingCategory.TYPE);
	}

	@Override
	public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
		registration.addCraftingStation(EvolutionCategory.TYPE, PeContent.item(PeContent.EVOLUTION_TABLE));
		registration.addCraftingStation(FletchingCategory.TYPE, Blocks.FLETCHING_TABLE);
		registration.addCraftingStation(KEENLIB_ANVIL_SMASHING, PeContent.block(PeContent.STURDY_ANVIL));
	}

	@Override
	public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
		if (PeMenus.fletching() != null) {
			registration.addRecipeTransferHandler(registration.getTransferHelper()
					.createBasicRecipeTransferInfo(FletchingMenu.class, PeMenus.fletching(),
							FletchingCategory.TYPE, 0, 3, 4, 36));
		}
	}
}
