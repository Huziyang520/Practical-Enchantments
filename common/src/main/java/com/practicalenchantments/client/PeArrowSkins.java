// 自定义箭矢在途时的实体贴图映射。

package com.practicalenchantments.client;

import com.practicalenchantments.PracticalEnchantments;
import com.practicalenchantments.content.PeContent;
import com.practicalenchantments.support.PeArrowSkinSync;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;

public final class PeArrowSkins {
	private static final Identifier EXPLOSIVE = texture("explosive_arrow");
	private static final Identifier TELEPORT = texture("teleport_arrow");
	private static final Identifier THUNDER = texture("thunder_arrow");

	private PeArrowSkins() {
	}

	public static String idOf(ItemStack stack) {
		if (stack == null || stack.isEmpty()) {
			return "";
		}
		if (stack.is(PeContent.item(PeContent.EXPLOSIVE_ARROW))) {
			return "explosive_arrow";
		}
		if (stack.is(PeContent.item(PeContent.TELEPORT_ARROW))) {
			return "teleport_arrow";
		}
		if (stack.is(PeContent.item(PeContent.THUNDER_ARROW))) {
			return "thunder_arrow";
		}
		return "";
	}

	public static Identifier skinOf(AbstractArrow arrow) {
		if (!(arrow instanceof PeArrowSkinSync sync)) {
			return null;
		}
		String id = sync.pe$getArrowSkinId();
		if (id == null) {
			return null;
		}
		return switch (id) {
			case "explosive_arrow" -> EXPLOSIVE;
			case "teleport_arrow" -> TELEPORT;
			case "thunder_arrow" -> THUNDER;
			default -> null;
		};
	}

	private static Identifier texture(String name) {
		return Identifier.fromNamespaceAndPath(PracticalEnchantments.MOD_ID,
				"textures/entity/projectiles/" + name + ".png");
	}
}