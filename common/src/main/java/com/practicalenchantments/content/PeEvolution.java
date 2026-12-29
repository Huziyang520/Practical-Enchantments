// 进化规则表：引雷 → 宙斯与波塞冬，锋利 V 的斧 / 破甲 III+ 的重锤 → 索尔，绑定诅咒的胸甲 → 斯安威斯坦，狂暴 → 弗雷，摔落保护 III+ → 盖亚。

package com.practicalenchantments.content;

import com.huziyang520.merlinlib.api.EvolutionRule;
import com.huziyang520.merlinlib.api.MerlinApi;
import com.huziyang520.merlinlib.api.VisualApi;
import com.practicalenchantments.PracticalEnchantments;
import com.practicalenchantments.config.Tunables;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

public final class PeEvolution {
	private static final int CHANNELING_MAX_LEVEL = 1;
	private static final int SHARPNESS_MIN_LEVEL = 5;
	private static final int BREACH_MIN_LEVEL = 3;
	public static final Identifier CHANNELING = Identifier.withDefaultNamespace("channeling");
	public static final Identifier SHARPNESS = Identifier.withDefaultNamespace("sharpness");
	public static final Identifier BREACH = Identifier.withDefaultNamespace("breach");
	public static final Identifier ZEUS_POSEIDON =
			Identifier.fromNamespaceAndPath(PracticalEnchantments.MOD_ID, "zeus_poseidon");
	public static final Identifier THOR =
			Identifier.fromNamespaceAndPath(PracticalEnchantments.MOD_ID, "thor");
	public static final Identifier SANDEVISTAN =
			Identifier.fromNamespaceAndPath(PracticalEnchantments.MOD_ID, "sandevistan");
	public static final Identifier FRENZY =
			Identifier.fromNamespaceAndPath(PracticalEnchantments.MOD_ID, "frenzy");
	public static final Identifier FREYR =
			Identifier.fromNamespaceAndPath(PracticalEnchantments.MOD_ID, "freyr");
	public static final Identifier GAIA =
			Identifier.fromNamespaceAndPath(PracticalEnchantments.MOD_ID, "gaia");
	public static final Identifier FEATHER_FALLING = Identifier.withDefaultNamespace("feather_falling");
	public static final Identifier FROST_WALKER = Identifier.withDefaultNamespace("frost_walker");
	public static final Identifier SOUL_SPEED = Identifier.withDefaultNamespace("soul_speed");
	public static final Identifier BINDING_CURSE = Identifier.withDefaultNamespace("binding_curse");
	public static final TagKey<Item> THOR_WEAPONS = TagKey.create(Registries.ITEM,
			Identifier.fromNamespaceAndPath(PracticalEnchantments.MOD_ID, "thor_weapons"));
	public static final TagKey<Item> THOR_SHARPNESS_WEAPONS = TagKey.create(Registries.ITEM,
			Identifier.fromNamespaceAndPath(PracticalEnchantments.MOD_ID, "thor_sharpness_weapons"));
	public static final TagKey<Item> THOR_BREACH_WEAPONS = TagKey.create(Registries.ITEM,
			Identifier.fromNamespaceAndPath(PracticalEnchantments.MOD_ID, "thor_breach_weapons"));
	public static final TagKey<Item> SANDEVISTAN_CHESTPLATES = TagKey.create(Registries.ITEM,
			Identifier.fromNamespaceAndPath(PracticalEnchantments.MOD_ID, "sandevistan_chestplates"));
	public static final TagKey<Item> FREYR_SOURCES = TagKey.create(Registries.ITEM,
			Identifier.fromNamespaceAndPath(PracticalEnchantments.MOD_ID, "freyr_sources"));
	private static boolean registered;

	private PeEvolution() {
	}

	private static EvolutionRule buildChannelingRule() {
		int extra = Tunables.zeusEvolutionLapisCostStep() * CHANNELING_MAX_LEVEL;
		int cost = Tunables.zeusEvolutionLapisCost() + extra;
		int ticks = Tunables.zeusEvolutionTicks();
		int evolve = Tunables.zeusEvolutionEvolveChancePercent();
		int transmute = Math.min(Tunables.zeusEvolutionTransmuteChancePercent(), 100 - evolve);
		return new EvolutionRule(CHANNELING, ZEUS_POSEIDON, evolve / 100.0F, transmute / 100.0F, cost, ticks);
	}

	private static EvolutionRule buildThorRule(Identifier source, int minSourceLevel, TagKey<Item> weapons) {
		return new EvolutionRule(source, THOR, Tunables.thorEvolutionEvolveChancePercent() / 100.0F, 0.0F,
				Tunables.thorEvolutionLapisCost(), Tunables.thorEvolutionTicks(), minSourceLevel, true, weapons);
	}

	private static void refresh() {
		MerlinApi.evolution().replace(buildChannelingRule());
		MerlinApi.evolution().replace(buildThorRule(SHARPNESS, SHARPNESS_MIN_LEVEL, THOR_SHARPNESS_WEAPONS));
		MerlinApi.evolution().replace(buildThorRule(BREACH, BREACH_MIN_LEVEL, THOR_BREACH_WEAPONS));
		MerlinApi.evolution().replace(buildSandevistanRule());
		MerlinApi.evolution().replace(buildFreyrRule());
		MerlinApi.evolution().replace(buildGaiaRule());
	}

	private static EvolutionRule buildFreyrRule() {
		return new EvolutionRule(FRENZY, FREYR, 0.90F, 0.0F, 0, 480, 1, false, FREYR_SOURCES, 64);
	}

	private static EvolutionRule buildGaiaRule() {
		return new EvolutionRule(FEATHER_FALLING, GAIA, 0.75F, 0.20F, 8, 120, 3, false, null, 0,
				List.of(FROST_WALKER, SOUL_SPEED));
	}

	private static EvolutionRule buildSandevistanRule() {
		return new EvolutionRule(BINDING_CURSE, SANDEVISTAN,
				Tunables.sandevistanEvolutionEvolveChancePercent() / 100.0F, 0.0F,
				Tunables.sandevistanEvolutionLapisCost(), Tunables.sandevistanEvolutionTicks(),
				1, true, SANDEVISTAN_CHESTPLATES);
	}

	public static void register() {
		if (registered) {
			return;
		}
		registered = true;
		Tunables.addReloadListener(PeEvolution::refresh);
		refresh();
		MerlinApi.evolution().exclude(
				ZEUS_POSEIDON,
				FREYR,
				GAIA,
				Identifier.fromNamespaceAndPath(PracticalEnchantments.MOD_ID, "undying_drop"),
				Identifier.fromNamespaceAndPath(PracticalEnchantments.MOD_ID, "gentle_descent"));
		for (EvolutionRule rule : MerlinApi.evolution().rules()) {
			MerlinApi.enchantmentText().style(nameKey(rule.to()), source -> MerlinApi.visual().styledName(source));
		}
		MerlinApi.visual().registerGradientGlint(PeEvolution::hasEvolvedEnchantment, PeEvolution::glintStyle);
	}

	private static VisualApi.GlintStyle glintStyle() {
		return new VisualApi.GlintStyle(
				Tunables.visualEvolutionGlintEnabled(),
				Tunables.visualEvolutionGlintColors(),
				Tunables.visualEvolutionGlintCycleMs(),
				Tunables.visualEvolutionGlintStrengthPercent() / 100.0F,
				Tunables.visualEvolutionGlintSaturationPercent() / 100.0F,
				Tunables.visualEvolutionGlintBrightnessPercent() / 100.0F);
	}

	private static String nameKey(Identifier id) {
		return "enchantment." + id.getNamespace() + "." + id.getPath();
	}

	public static boolean isEvolved(Holder<Enchantment> holder) {
		return holder.unwrapKey()
				.map(key -> MerlinApi.evolution().rules().stream().anyMatch(rule -> rule.to().equals(key.identifier())))
				.orElse(false);
	}

	public static boolean hasEvolvedEnchantment(ItemStack stack) {
		if (stack == null || stack.isEmpty()) {
			return false;
		}
		for (Holder<Enchantment> holder : EnchantmentHelper.getEnchantmentsForCrafting(stack).keySet()) {
			if (isEvolved(holder)) {
				return true;
			}
		}
		return false;
	}
}
