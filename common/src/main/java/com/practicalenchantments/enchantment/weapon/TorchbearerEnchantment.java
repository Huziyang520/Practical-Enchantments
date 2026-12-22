// 火炬手：弓弩射出的箭命中方块顶面或侧面时，消耗背包里的一根火把并插上。

package com.practicalenchantments.enchantment.weapon;

import com.huziyang520.merlinlib.api.MerlinApi;
import com.huziyang520.merlinlib.api.ProjectileBlockHitApi;
import com.huziyang520.merlinlib.event.EnchantmentEventRegistrar;
import com.practicalenchantments.PracticalEnchantments;
import com.practicalenchantments.config.Tunables;
import com.practicalenchantments.support.EnchantmentLevels;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class TorchbearerEnchantment {
	public static final String ID = PracticalEnchantments.MOD_ID + ":torchbearer";
	public static final TagKey<Item> TORCHES = TagKey.create(Registries.ITEM,
			Identifier.fromNamespaceAndPath(PracticalEnchantments.MOD_ID, "torches"));

	private TorchbearerEnchantment() {
	}

	public static void registerCallbacks(EnchantmentEventRegistrar registrar, HolderLookup.Provider registries) {
		PracticalEnchantments.resolveEnchantment(registries, ID);
		MerlinApi.projectileBlocks().onBlockHit(TorchbearerEnchantment::onBlockHit);
	}

	private static void onBlockHit(ProjectileBlockHitApi.ProjectileBlockHitEvent event) {
		if (event.hitResult().getDirection() == Direction.DOWN) {
			return;
		}
		if (!Tunables.torchbearerEnabled()) {
			return;
		}
		if (EnchantmentLevels.ofFull(event.weapon(), ID) <= 0) {
			return;
		}
		if (!(event.owner() instanceof Player player)) {
			return;
		}
		Inventory inventory = player.getInventory();
		for (ItemStack stack : inventory.getNonEquipmentItems()) {
			if (isTorch(stack) && MerlinApi.projectileBlocks().placeBlock(event.level(), event.projectile(),
					event.hitResult(), InteractionHand.MAIN_HAND, stack)) {
				event.projectile().discard();
				return;
			}
		}
		ItemStack offhand = player.getItemBySlot(EquipmentSlot.OFFHAND);
		if (isTorch(offhand)) {
			if (MerlinApi.projectileBlocks().placeBlock(event.level(), event.projectile(), event.hitResult(),
					InteractionHand.OFF_HAND, offhand)) {
				event.projectile().discard();
			}
		}
	}

	private static boolean isTorch(ItemStack stack) {
		return !stack.isEmpty() && stack.is(TORCHES) && stack.getItem() instanceof BlockItem;
	}
}
