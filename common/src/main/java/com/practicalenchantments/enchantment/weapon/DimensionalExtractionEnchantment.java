// 异次元撷取：击杀指定生物时概率掉落异常掉落物。

package com.practicalenchantments.enchantment.weapon;

import com.huziyang520.merlinlib.api.MerlinApi;
import com.huziyang520.merlinlib.event.BuiltInEvents;
import com.huziyang520.merlinlib.event.EnchantmentEventRegistrar;
import com.practicalenchantments.PracticalEnchantments;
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
	private static final float VILLAGER_CHANCE = 0.08F;
	private static final float PIG_CHANCE = 0.08F;
	private static final float CHICKEN_CHANCE = 0.08F;
	private static final float SHEEP_CHANCE = 0.08F;
	private static final float WITHER_CHANCE = 0.25F;
	private static final float BLAZE_CHANCE = 0.10F;
	private static final float ZOMBIE_CHANCE = 0.08F;
	private static final float PIGLIN_CHANCE = 0.10F;
	private static final float ZOMBIFIED_PIGLIN_CHANCE = 0.10F;
	private static final float WARDEN_CHANCE = 0.50F;
	private static final float DROWNED_CHANCE = 0.15F;
	private static final float IRON_GOLEM_CHANCE = 0.20F;
	private static final float COPPER_GOLEM_CHANCE = 0.20F;
	private static final float SNOW_GOLEM_CHANCE = 0.12F;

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
		float chance;
		if (victim instanceof Villager) {
			chance = VILLAGER_CHANCE;
			if (victim.getRandom().nextFloat() < chance) {
				return pick(victim, Items.CARROT, Items.POTATO, Items.BEETROOT);
			}
			return null;
		}
		if (victim instanceof Pig) {
			chance = PIG_CHANCE;
			if (victim.getRandom().nextFloat() < chance) {
				return pick(victim, Items.GOLD_NUGGET, Items.LEATHER);
			}
			return null;
		}
		if (victim instanceof Chicken) {
			return rollChance(victim, CHICKEN_CHANCE, Items.DYE.black());
		}
		if (victim instanceof Sheep) {
			return rollChance(victim, SHEEP_CHANCE, Items.LEATHER);
		}
		if (victim instanceof WitherBoss) {
			return rollChance(victim, WITHER_CHANCE, Items.WITHER_SKELETON_SKULL);
		}
		if (victim instanceof Blaze) {
			return rollChance(victim, BLAZE_CHANCE, Items.GUNPOWDER);
		}
		if (victim instanceof ZombifiedPiglin) {
			return rollChance(victim, ZOMBIFIED_PIGLIN_CHANCE,
					victim.isOnFire() ? Items.COOKED_PORKCHOP : Items.PORKCHOP);
		}
		if (victim instanceof Drowned) {
			return rollChance(victim, DROWNED_CHANCE, Items.HEART_OF_THE_SEA);
		}
		if (victim instanceof Zombie) {
			return rollChance(victim, ZOMBIE_CHANCE, Items.BONE);
		}
		if (victim instanceof Piglin) {
			return rollChance(victim, PIGLIN_CHANCE,
					victim.isOnFire() ? Items.COOKED_PORKCHOP : Items.PORKCHOP);
		}
		if (victim instanceof Warden) {
			return rollChance(victim, WARDEN_CHANCE, Items.DIAMOND_BLOCK);
		}
		if (victim instanceof IronGolem) {
			return rollChance(victim, IRON_GOLEM_CHANCE, PeContent.item(PeContent.ACTIVATION_CORE));
		}
		if (victim instanceof CopperGolem) {
			return rollChance(victim, COPPER_GOLEM_CHANCE, PeContent.item(PeContent.ACTIVATION_CORE));
		}
		if (victim instanceof SnowGolem) {
			return rollChance(victim, SNOW_GOLEM_CHANCE, PeContent.item(PeContent.ACTIVATION_CORE));
		}
		return null;
	}

	private static ItemStack rollChance(LivingEntity victim, float chance, Item item) {
		return victim.getRandom().nextFloat() < chance ? new ItemStack(item) : null;
	}

	private static ItemStack pick(LivingEntity victim, Item... items) {
		return new ItemStack(items[victim.getRandom().nextInt(items.length)]);
	}
}
