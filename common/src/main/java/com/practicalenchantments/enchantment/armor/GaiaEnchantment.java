// 盖亚：站在自然地表定期回复饥饿与饱和度，减少伤害与摔落伤害，致命时摧毁自身触发不死图腾效果。

package com.practicalenchantments.enchantment.armor;

import com.huziyang520.merlinlib.api.MerlinApi;
import com.huziyang520.merlinlib.api.PlayerDeathApi;
import com.practicalenchantments.PracticalEnchantments;
import com.practicalenchantments.support.EnchantmentLevels;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DeathProtection;
import net.minecraft.world.level.block.Block;

public final class GaiaEnchantment {
	public static final String ID = PracticalEnchantments.MOD_ID + ":gaia";
	public static final TagKey<Block> GROUND = TagKey.create(Registries.BLOCK,
			Identifier.fromNamespaceAndPath(PracticalEnchantments.MOD_ID, "gaia_ground"));
	private static final int REGEN_INTERVAL_TICKS = 100;
	private static final float FALL_DAMAGE_FACTOR = 0.05F;
	private static final float DAMAGE_FACTOR = 0.80F;
	private static final Map<ServerPlayer, Integer> REGEN_TICKS = new WeakHashMap<>();

	private GaiaEnchantment() {
	}

	public static void tick(ServerPlayer player) {
		if (player.isSpectator() || equippedSlot(player) == null || !onNaturalGround(player)) {
			REGEN_TICKS.remove(player);
			return;
		}
		int ticks = REGEN_TICKS.getOrDefault(player, 0) + 1;
		if (ticks >= REGEN_INTERVAL_TICKS) {
			player.getFoodData().eat(1, 0.5F);
			ticks = 0;
		}
		REGEN_TICKS.put(player, ticks);
	}

	public static float damageMultiplier(DamageSource source) {
		return source.is(DamageTypeTags.IS_FALL) ? FALL_DAMAGE_FACTOR : DAMAGE_FACTOR;
	}

	public static boolean trySave(ServerPlayer player, DamageSource source) {
		if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			return false;
		}
		EquipmentSlot slot = equippedSlot(player);
		if (slot == null) {
			return false;
		}
		if (slot != EquipmentSlot.HEAD && slot != EquipmentSlot.CHEST && slot != EquipmentSlot.LEGS
				&& slot != EquipmentSlot.FEET && slot != EquipmentSlot.OFFHAND) {
			player.setItemSlot(slot, ItemStack.EMPTY);
		}
		REGEN_TICKS.remove(player);
		MerlinApi.playerDeath().dropInventory(player, slot);
		MerlinApi.playerDeath().resurrect(player, new PlayerDeathApi.ResurrectionOptions(0, 0, 0, 0, 0, 0));
		DeathProtection.TOTEM_OF_UNDYING.applyEffects(new ItemStack(Items.TOTEM_OF_UNDYING), player);
		return true;
	}

	public static EquipmentSlot equippedSlot(ServerPlayer player) {
		for (EquipmentSlot slot : EquipmentSlot.VALUES) {
			if (EnchantmentLevels.ofFull(player.getItemBySlot(slot), ID) > 0) {
				return slot;
			}
		}
		return null;
	}

	private static boolean onNaturalGround(ServerPlayer player) {
		BlockPos pos = player.blockPosition();
		return player.level().getBlockState(pos).is(GROUND)
				|| player.level().getBlockState(pos.below()).is(GROUND);
	}
}
