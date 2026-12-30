// 自定义箭矢在途时的实体贴图映射。

package com.practicalenchantments.client;

import com.practicalenchantments.PracticalEnchantments;
import com.practicalenchantments.content.PeContent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;

public final class PeArrowSkins {
	private static final Identifier EXPLOSIVE = texture("explosive_arrow");
	private static final Identifier TELEPORT = texture("teleport_arrow");
	private static final Identifier THUNDER = texture("thunder_arrow");

	private PeArrowSkins() {
	}

	public static Identifier skinOf(AbstractArrow arrow) {
		ItemStack stack = arrow.getPickupItemStackOrigin();
		if (stack == null || stack.isEmpty()) {
			return null;
		}
		if (stack.is(PeContent.item(PeContent.EXPLOSIVE_ARROW))) {
			return EXPLOSIVE;
		}
		if (stack.is(PeContent.item(PeContent.TELEPORT_ARROW))) {
			return TELEPORT;
		}
		if (stack.is(PeContent.item(PeContent.THUNDER_ARROW))) {
			return THUNDER;
		}
		return null;
	}

	private static Identifier texture(String name) {
		return Identifier.fromNamespaceAndPath(PracticalEnchantments.MOD_ID,
				"textures/entity/projectiles/" + name + ".png");
	}
}