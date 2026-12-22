// 异次元撷取：击杀指定生物时概率掉落异常掉落物。

package com.practicalenchantments.enchantment.weapon;

import com.huziyang520.merlinlib.api.MerlinApi;
import com.huziyang520.merlinlib.event.BuiltInEvents;
import com.huziyang520.merlinlib.event.EnchantmentEventRegistrar;
import com.practicalenchantments.PracticalEnchantments;
import com.practicalenchantments.config.Tunables;
import com.practicalenchantments.content.PeContent;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.golem.CopperGolem;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class DimensionalExtractionEnchantment {
	public static final String ID = PracticalEnchantments.MOD_ID + ":dimensional_extraction";
	private DimensionalExtractionEnchantment() {
	}

	public static void registerCallbacks(EnchantmentEventRegistrar registrar, HolderLookup.Provider registries) {
		registrar.register(PracticalEnchantments.resolveEnchantment(registries, ID),
				BuiltInEvents.POST_KILL, DimensionalExtractionEnchantment::onKill);
	}

	private static void onKill(BuiltInEvents.PostKillEvent event, com.huziyang520.merlinlib.event.EnchantmentContext context) {
		if (event.killer().isSpectator()) {
			return;
		}
		ItemStack drop = roll(event.victim());
		if (drop != null) {
			MerlinApi.drops().dropAtDeath(event.level(), event.victim().position(), drop, event.victim());
		}
	}

	private static ItemStack roll(LivingEntity victim) {
		if (victim instanceof Villager) {
			if (hits(victim, Tunables.dimensionalExtractionVillagerChancePercent())) {
				return pick(victim, Items.CARROT, Items.POTATO, Items.BEETROOT);
			}
			return null;
		}
		if (victim instanceof Pig) {
			if (hits(victim, Tunables.dimensionalExtractionPigChancePercent())) {
				return pick(victim, Items.GOLD_NUGGET, Items.LEATHER);
			}
			return null;
		}
		if (victim instanceof Chicken) {
			return rollChance(victim, Tunables.dimensionalExtractionChickenChancePercent(), Items.DYE.black());
		}
		if (victim instanceof Sheep) {
			return rollChance(victim, Tunables.dimensionalExtractionSheepChancePercent(), Items.LEATHER);
		}
		if (victim instanceof WitherBoss) {
			return rollChance(victim, Tunables.dimensionalExtractionWitherChancePercent(), Items.WITHER_SKELETON_SKULL);
		}
		if (victim instanceof Blaze) {
			return rollChance(victim, Tunables.dimensionalExtractionBlazeChancePercent(), Items.GUNPOWDER);
		}
		if (victim instanceof ZombifiedPiglin) {
			return rollChance(victim, Tunables.dimensionalExtractionZombifiedPiglinChancePercent(),
					victim.isOnFire() ? Items.COOKED_PORKCHOP : Items.PORKCHOP);
		}
		if (victim instanceof Drowned) {
			return rollChance(victim, Tunables.dimensionalExtractionDrownedChancePercent(), Items.HEART_OF_THE_SEA);
		}
		if (victim instanceof Zombie) {
			return rollChance(victim, Tunables.dimensionalExtractionZombieChancePercent(), Items.BONE);
		}
		if (victim instanceof Piglin) {
			return rollChance(victim, Tunables.dimensionalExtractionPiglinChancePercent(),
					victim.isOnFire() ? Items.COOKED_PORKCHOP : Items.PORKCHOP);
		}
		if (victim instanceof Warden) {
			return rollChance(victim, Tunables.dimensionalExtractionWardenChancePercent(), Items.DIAMOND_BLOCK);
		}
		if (victim instanceof IronGolem) {
			return rollChance(victim, Tunables.dimensionalExtractionIronGolemChancePercent(),
					PeContent.item(PeContent.ACTIVATION_CORE));
		}
		if (victim instanceof CopperGolem) {
			return rollChance(victim, Tunables.dimensionalExtractionCopperGolemChancePercent(),
					PeContent.item(PeContent.ACTIVATION_CORE));
		}
		if (victim instanceof SnowGolem) {
			return rollChance(victim, Tunables.dimensionalExtractionSnowGolemChancePercent(),
					PeContent.item(PeContent.ACTIVATION_CORE));
		}
		return null;
	}

	private static boolean hits(LivingEntity victim, int chancePercent) {
		return chancePercent > 0 && victim.getRandom().nextDouble() * 100.0D < chancePercent;
	}

	private static ItemStack rollChance(LivingEntity victim, int chancePercent, Item item) {
		return hits(victim, chancePercent) ? new ItemStack(item) : null;
	}

	private static ItemStack pick(LivingEntity victim, Item... items) {
		return new ItemStack(items[victim.getRandom().nextInt(items.length)]);
	}
}
