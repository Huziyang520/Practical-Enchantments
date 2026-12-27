// JEI 分类：制箭台三格原料与一格产物，背景裁自原版风格制箭台贴图。

package com.practicalenchantments.compat.jei;

import com.practicalenchantments.PracticalEnchantments;
import com.practicalenchantments.content.FletchingMenu;
import java.util.List;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

public final class FletchingCategory extends AbstractRecipeCategory<FletchingJeiRecipe> {
	public static final IRecipeType<FletchingJeiRecipe> TYPE = IRecipeType.create(
			Identifier.fromNamespaceAndPath(PracticalEnchantments.MOD_ID, "fletching"), FletchingJeiRecipe.class);
	private static final Identifier BACKGROUND = Identifier.fromNamespaceAndPath(PracticalEnchantments.MOD_ID,
			"textures/gui/fletching_table.png");
	private static final int BG_X = 16;
	private static final int BG_Y = 22;
	private static final int INPUT_X = 25 - BG_X;
	private static final int INPUT_Y = 34 - BG_Y;
	private static final int OUTPUT_X = FletchingMenu.RESULT_X - BG_X;
	private static final int OUTPUT_Y = FletchingMenu.RESULT_Y - BG_Y;
	private static final int ARROW_X = 88 - BG_X;
	private static final int ARROW_Y = 35 - BG_Y;
	private final IGuiHelper guiHelper;
	private final IDrawable background;

	public FletchingCategory(IGuiHelper guiHelper) {
		super(TYPE, Component.translatable("practical_enchantments.jei.fletching"),
				guiHelper.createDrawableItemStack(new ItemStack(Blocks.FLETCHING_TABLE)),
				144, 38);
		this.guiHelper = guiHelper;
		this.background = guiHelper.createDrawable(BACKGROUND, BG_X, BG_Y, 144, 38);
	}

	@Override
	public void setRecipe(IRecipeLayoutBuilder builder, FletchingJeiRecipe recipe, IFocusGroup focuses) {
		builder.setShapeless();
		for (int index = 0; index < recipe.inputs().size() && index < 3; index++) {
			var slot = builder.addInputSlot(INPUT_X + index * 18, INPUT_Y)
					.addItemStacks(recipe.inputs().get(index));
			for (Component note : recipe.notes()) {
				slot.addRichTooltipCallback((view, tooltip) -> tooltip.add(note));
			}
		}
		builder.addOutputSlot(OUTPUT_X, OUTPUT_Y).addItemStack(recipe.output());
	}

	@Override
	public void createRecipeExtras(IRecipeExtrasBuilder builder, FletchingJeiRecipe recipe, IFocusGroup focuses) {
		builder.addDrawableWidget(this.guiHelper.createAnimatedRecipeArrow(20))
				.setPosition(ARROW_X, ARROW_Y);
	}

	@Override
	public void draw(FletchingJeiRecipe recipe, IRecipeSlotsView slotsView, GuiGraphicsExtractor graphics,
			double mouseX, double mouseY) {
		this.background.draw(graphics, 0, 0);
	}
}
