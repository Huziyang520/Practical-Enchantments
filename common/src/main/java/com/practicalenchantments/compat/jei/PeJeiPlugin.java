// JEI 插件：把进化附魔台的掷骰（概率、消耗与产物）展示成一条配方。

package com.practicalenchantments.compat.jei;

import com.huziyang520.merlinlib.api.MerlinApi;
import com.practicalenchantments.PracticalEnchantments;
import com.practicalenchantments.content.PeContent;
import com.practicalenchantments.content.FletchingMenu;
import com.practicalenchantments.content.FletchingRecipe;
import com.practicalenchantments.content.PeMenus;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Blocks;

@JeiPlugin
public final class PeJeiPlugin implements IModPlugin {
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
		MinecraftServer server = Minecraft.getInstance().getSingleplayerServer();
		if (server == null) {
			return;
		}
		List<FletchingJeiRecipe> fletching = new ArrayList<>();
		for (RecipeHolder<?> holder : server.getRecipeManager().getRecipes()) {
			if (holder.value() instanceof FletchingRecipe recipe) {
				FletchingJeiRecipe view = FletchingJeiRecipe.from(recipe);
				if (view != null) {
					fletching.add(view);
				}
			}
		}
		registration.addRecipes(FletchingCategory.TYPE, fletching);
	}

	@Override
	public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
		registration.addCraftingStation(EvolutionCategory.TYPE, PeContent.item(PeContent.EVOLUTION_TABLE));
		registration.addCraftingStation(FletchingCategory.TYPE, Blocks.FLETCHING_TABLE);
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
