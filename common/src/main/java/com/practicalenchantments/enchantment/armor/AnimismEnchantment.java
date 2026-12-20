// 万物有灵：护身符附魔，破坏花草树叶等植物不掉原掉落物，改为掉木灵团（受时运影响）。

package com.practicalenchantments.enchantment.armor;

import com.huziyang520.merlinlib.event.BuiltInEvents;
import com.huziyang520.merlinlib.event.EnchantmentContext;
import com.huziyang520.merlinlib.event.EnchantmentEventRegistrar;
import com.practicalenchantments.PracticalEnchantments;
import com.practicalenchantments.content.AmuletSupport;
import com.practicalenchantments.content.PeContent;
import com.practicalenchantments.content.SpiritContent;
import com.practicalenchantments.support.EnchantmentLevels;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Block;

public final class AnimismEnchantment {
	public static final String ID = PracticalEnchantments.MOD_ID + ":animism";
	private static final TagKey<Block> SPIRIT_PLANTS = TagKey.create(Registries.BLOCK,
			Identifier.fromNamespaceAndPath(PracticalEnchantments.MOD_ID, "spirit_plants"));

	private AnimismEnchantment() {
	}

	public static void registerCallbacks(EnchantmentEventRegistrar registrar, HolderLookup.Provider registries) {
		Holder<Enchantment> holder = PracticalEnchantments.resolveEnchantment(registries, ID);
		registrar.register(holder, BuiltInEvents.MODIFY_BLOCK_DROPS, AnimismEnchantment::onModifyBlockDrops);
	}

	private static void onModifyBlockDrops(BuiltInEvents.ModifyBlockDropsEvent event, EnchantmentContext ctx) {
		if (!event.blockState().is(SPIRIT_PLANTS)) {
			return;
		}
		if (AmuletSupport.wornLevel(event.player(), ID) <= 0) {
			return;
		}
		event.drops().clear();
		int fortune = EnchantmentLevels.ofFull(event.tool(), "minecraft:fortune");
		int count = 1 + (fortune > 0 ? event.player().getRandom().nextInt(fortune + 1) : 0);
		event.drops().add(new ItemStack(PeContent.item(SpiritContent.SPIRIT_ORB), count));
	}
}
