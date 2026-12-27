// 菜单类型的持有者：加载器在初始化时把注册结果写进来，公共代码只读。

package com.practicalenchantments.content;

import net.minecraft.world.inventory.MenuType;
import org.jspecify.annotations.Nullable;

public final class PeMenus {
	@Nullable
	private static MenuType<EvolutionTableMenu> evolutionTable;
	@Nullable
	private static MenuType<BookBagMenu> bookBag;
	@Nullable
	private static MenuType<FletchingMenu> fletching;

	private PeMenus() {
	}

	public static void setEvolutionTable(MenuType<EvolutionTableMenu> type) {
		evolutionTable = type;
	}

	@Nullable
	public static MenuType<EvolutionTableMenu> evolutionTable() {
		return evolutionTable;
	}

	public static void setBookBag(MenuType<BookBagMenu> type) {
		bookBag = type;
	}

	public static void setFletching(MenuType<FletchingMenu> type) {
		fletching = type;
	}

	@Nullable
	public static MenuType<FletchingMenu> fletching() {
		return fletching;
	}

	@Nullable
	public static MenuType<BookBagMenu> bookBag() {
		return bookBag;
	}
}
