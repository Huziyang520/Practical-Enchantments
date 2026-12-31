// 制箭台升级页签里的三格原料 + 箭头 + 产物控件，绘制与定位都走精妙核心的工具类。

package com.practicalenchantments.fabric.client.sophisticated;

import com.practicalenchantments.PracticalEnchantments;
import com.practicalenchantments.fabric.sophisticated.FletchingRecipeContainer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.p3pp3rf1y.sophisticatedcore.client.gui.StorageScreenBase;
import net.p3pp3rf1y.sophisticatedcore.client.gui.controls.WidgetBase;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.Dimension;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.GuiHelper;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.Position;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.SlotPositions;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.TextureBlitData;
import net.p3pp3rf1y.sophisticatedcore.client.gui.utils.UV;

public class FletchingRecipeControl extends WidgetBase {
	private static final Identifier FLETCHING_GUI = Identifier.fromNamespaceAndPath(PracticalEnchantments.MOD_ID,
			"textures/gui/fletching_table.png");
	private static final TextureBlitData ARROW = new TextureBlitData(FLETCHING_GUI, Dimension.SQUARE_256,
			new UV(88, 35), new Dimension(22, 15));
	private static final int INPUT_X_OFFSET = 4;
	private static final int INPUT_Y_OFFSET = 4;
	private static final int SLOT_SPACING = 18;
	private static final int ARROW_X_OFFSET = 57;
	private static final int RESULT_X_OFFSET = 84;
	private final StorageScreenBase<?> screen;
	private final FletchingRecipeContainer container;

	public FletchingRecipeControl(StorageScreenBase<?> screen, FletchingRecipeContainer container, Position position) {
		super(position, new Dimension(106, 24));
		this.screen = screen;
		this.container = container;
	}

	public void moveSlotsToView() {
		int inputY = y + INPUT_Y_OFFSET - screen.getTopY();
		for (int index = 0; index < 3; index++) {
			SlotPositions.setX(container.getInputSlot(index),
					x + INPUT_X_OFFSET + index * SLOT_SPACING - screen.getLeftX());
			SlotPositions.setY(container.getInputSlot(index), inputY);
		}
		SlotPositions.setX(container.getOutputSlot(), x + RESULT_X_OFFSET - screen.getLeftX());
		SlotPositions.setY(container.getOutputSlot(), inputY);
	}

	@Override
	protected void renderBg(GuiGraphicsExtractor guiGraphics, Minecraft minecraft, int mouseX, int mouseY) {
		GuiHelper.renderSlotsBackground(guiGraphics, x + INPUT_X_OFFSET - 1, y + INPUT_Y_OFFSET - 1, 3, 1);
		GuiHelper.blit(guiGraphics, x + ARROW_X_OFFSET, y + INPUT_Y_OFFSET, ARROW);
		GuiHelper.blit(guiGraphics, x + RESULT_X_OFFSET - 5, y + INPUT_Y_OFFSET - 5, GuiHelper.CRAFTING_RESULT_SLOT);
	}

	@Override
	protected void extractWidgetRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
	}
}
