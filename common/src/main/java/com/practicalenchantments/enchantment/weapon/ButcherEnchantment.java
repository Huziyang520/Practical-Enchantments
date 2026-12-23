// 屠夫：对动物伤害更高，击杀动物掉落更多肉。

package com.practicalenchantments.enchantment.weapon;

import com.huziyang520.merlinlib.event.BuiltInEvents;
import com.huziyang520.merlinlib.event.EnchantmentContext;
import com.huziyang520.merlinlib.event.EnchantmentEventRegistrar;
import com.practicalenchantments.PracticalEnchantments;
import com.practicalenchantments.config.Tunables;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

public final class ButcherEnchantment {
	public static final String ID = PracticalEnchantments.MOD_ID + ":butcher";
	public static final TagKey<EntityType<?>> ANIMALS = TagKey.create(Registries.ENTITY_TYPE,
			Identifier.fromNamespaceAndPath(PracticalEnchantments.MOD_ID, "butcher_animals"));
	public static final TagKey<Item> MEATS = TagKey.create(Registries.ITEM,
			Identifier.fromNamespaceAndPath(PracticalEnchantments.MOD_ID, "butcher_meats"));

	private ButcherEnchantment() {
	}

	public static void registerCallbacks(EnchantmentEventRegistrar registrar, HolderLookup.Provider registries) {
		Holder<Enchantment> holder = PracticalEnchantments.resolveEnchantment(registries, ID);
		registrar.register(holder, BuiltInEvents.MODIFY_DAMAGE, ButcherEnchantment::onModifyDamage);
		registrar.register(holder, BuiltInEvents.MODIFY_ENTITY_DROPS, ButcherEnchantment::onModifyDrops);
	}

	private static void onModifyDamage(BuiltInEvents.ModifyDamageEvent event, EnchantmentContext context) {
		if (!(event.attacker() instanceof Player player)) {
			return;
		}
		if (!isAnimal(event.target())) {
			return;
		}
		double bonus = player.getMainHandItem().is(ItemTags.AXES)
				? Tunables.butcherDamageBonusAxePercent()
				: Tunables.butcherDamageBonusPercent();
		if (bonus <= 0.0D) {
			return;
		}
		event.damage().setValue((float) (event.damage().getValue() * (1.0D + bonus / 100.0D)));
	}

	private static void onModifyDrops(BuiltInEvents.ModifyEntityDropsEvent event, EnchantmentContext context) {
		if (!(event.killer() instanceof Player player)) {
			return;
		}
		if (!isAnimal(event.victim())) {
			return;
		}
		int multiplier = player.getMainHandItem().is(ItemTags.AXES)
				? Tunables.butcherMeatMultiplierAxe()
				: Tunables.butcherMeatMultiplier();
		if (multiplier <= 1) {
			return;
		}
		for (ItemStack stack : event.drops()) {
			if (!stack.isEmpty() && stack.is(MEATS)) {
				stack.setCount(stack.getCount() * multiplier);
			}
		}
	}

	private static boolean isAnimal(LivingEntity entity) {
		return entity != null && entity.getType().builtInRegistryHolder().is(ANIMALS);
	}
}
