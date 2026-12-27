// JEI 插件：把进化附魔台的掷骰（概率、消耗与产物）展示成一条配方。

package com.practicalenchantments.compat.jei;

import com.huziyang520.merlinlib.api.MerlinApi;
import com.practicalenchantments.PracticalEnchantments;
import com.practicalenchantments.content.PeContent;
import com.practicalenchantments.content.FletchingMenu;
import com.practicalenchantments.content.PeMenus;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;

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
		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null) {
			return;
		}
		List<FletchingJeiRecipe> fletching = new ArrayList<>();
		var seen = new HashSet<RecipeDisplayEntry>();
		for (RecipeCollection collection : player.getRecipeBook().getCollections()) {
			for (RecipeDisplayEntry entry : collection.getRecipes()) {
				if (!seen.add(entry)) {
					continue;
				}
				if (entry.display() instanceof ShapelessCraftingRecipeDisplay display
						&& display.craftingStation() instanceof SlotDisplay.ItemSlotDisplay station
						&& station.item().value() == Items.FLETCHING_TABLE) {
					fletching.add(FletchingJeiRecipe.from(display, registration.getContextMap()));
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
