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
import java.util.HashSet;
import java.util.List;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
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
		List<FletchingJeiRecipe> fletching = new ArrayList<>();
		MinecraftServer server = Minecraft.getInstance().getSingleplayerServer();
		if (server != null) {
			for (RecipeHolder<?> holder : server.getRecipeManager().getRecipes()) {
				if (holder.value() instanceof FletchingRecipe recipe) {
					fletching.add(FletchingJeiRecipe.from(recipe));
				}
			}
		}
		if (fletching.isEmpty()) {
			fletching.addAll(FletchingJeiRecipe.defaults());
		}
		LocalPlayer player = Minecraft.getInstance().player;
		if (player != null) {
			var seen = new HashSet<RecipeDisplayEntry>();
			for (RecipeCollection collection : player.getRecipeBook().getCollections()) {
				for (RecipeDisplayEntry entry : collection.getRecipes()) {
					if (!seen.add(entry)) {
						continue;
					}
					if (entry.display() instanceof ShapelessCraftingRecipeDisplay display
							&& display.craftingStation() instanceof SlotDisplay.ItemSlotDisplay station
							&& station.item().value() == Items.FLETCHING_TABLE) {
						FletchingJeiRecipe view = FletchingJeiRecipe.from(display, registration.getContextMap());
						if (!fletching.contains(view)) {
							fletching.add(view);
						}
					}
				}
			}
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
