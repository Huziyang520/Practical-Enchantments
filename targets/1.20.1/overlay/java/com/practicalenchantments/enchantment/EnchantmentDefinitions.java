// Practical Enchantments 的 42 个附魔定义（1.20.1）。

package com.practicalenchantments.enchantment;

import com.huziyang520.merlinlib.api.MerlinApi;
import com.huziyang520.merlinlib.content.Acquisition;
import com.practicalenchantments.PracticalEnchantments;
import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

public final class EnchantmentDefinitions {
	private static final Acquisition TABLE_AND_TRADE = new Acquisition(true, true, false, false, false, false);
	private static final Acquisition TABLE_ONLY = new Acquisition(true, false, false, false, false, false);
	private static final Acquisition TRADE_ONLY = new Acquisition(false, true, false, false, false, false);
	private static final Acquisition NEITHER = new Acquisition(false, false, false, false, false, false);
	private static final Acquisition TABLE_TRADE_LOOT = new Acquisition(true, true, false, true, false, false);
	private static final Acquisition TRADE_LOOT = new Acquisition(false, true, false, true, false, false);
	private static final Acquisition TREASURE = new Acquisition(false, false, false, false, true, false);
	private static final Acquisition TRADE_CURSE = new Acquisition(false, true, false, false, false, true);
	// 基准的 lightning_rod：同时在 treasure / curse / tradeable 三个标签里
	private static final Acquisition TRADE_TREASURE_CURSE = new Acquisition(false, true, false, false, true, true);

	private static final JsonArray BOW_AND_CROSSBOW = JsonParser.parseString(
		"[\"minecraft:bow\",\"minecraft:crossbow\"]").getAsJsonArray();

	private static final JsonArray DISGUISE_ITEMS = JsonParser.parseString(
		"[\"minecraft:skeleton_skull\",\"minecraft:wither_skeleton_skull\",\"minecraft:zombie_head\","
			+ "\"minecraft:creeper_head\",\"minecraft:piglin_head\",\"minecraft:dragon_head\","
			+ "\"minecraft:player_head\"]").getAsJsonArray();

	public static final ResourceLocation AERIAL_HASTE = id("aerial_haste");
	public static final ResourceLocation ARROWFALL = id("arrowfall");
	public static final ResourceLocation BEHEADING = id("beheading");
	public static final ResourceLocation BENEVOLENT_STRIKE = id("benevolent_strike");
	public static final ResourceLocation BRIGHT = id("bright");
	public static final ResourceLocation CAT_ATTRACTION = id("cat_attraction");
	public static final ResourceLocation CAT_CHARM = id("cat_charm");
	public static final ResourceLocation DEMONIC_PACT = id("demonic_pact");
	public static final ResourceLocation DESTRUCTION = id("destruction");
	public static final ResourceLocation DISARM = id("disarm");
	public static final ResourceLocation DISGUISE = id("disguise");
	public static final ResourceLocation EXECUTE = id("execute");
	public static final ResourceLocation EYE_OF_JUDGMENT = id("eye_of_judgment");
	public static final ResourceLocation FLIGHT = id("flight");
	public static final ResourceLocation FRENZY = id("frenzy");
	public static final ResourceLocation HEAVY_BLOW = id("heavy_blow");
	public static final ResourceLocation INCINERATE = id("incinerate");
	public static final ResourceLocation INTIMIDATION = id("intimidation");
	public static final ResourceLocation INVISIBLE_AIR = id("invisible_air");
	public static final ResourceLocation LIFE_STEAL = id("life_steal");
	public static final ResourceLocation LIGHTNING_ROD = id("lightning_rod");
	public static final ResourceLocation LUMBERJACK = id("lumberjack");
	public static final ResourceLocation MUTUAL_DESTRUCTION = id("mutual_destruction");
	public static final ResourceLocation OBSIDIAN_WALKER = id("obsidian_walker");
	public static final ResourceLocation PENETRATION = id("penetration");
	public static final ResourceLocation POINT_BLANK = id("point_blank");
	public static final ResourceLocation POWERFUL = id("powerful");
	public static final ResourceLocation REPEATING_CROSSBOW = id("repeating_crossbow");
	public static final ResourceLocation RIGHTEOUS_CLEAVE = id("righteous_cleave");
	public static final ResourceLocation SCAVENGER = id("scavenger");
	public static final ResourceLocation SNIPER = id("sniper");
	public static final ResourceLocation SWIFT_ARROW = id("swift_arrow");
	public static final ResourceLocation TRAUMA = id("trauma");
	public static final ResourceLocation HIDE_SKIN = id("hide_skin");
	public static final ResourceLocation PROVOCATION = id("provocation");
	public static final ResourceLocation SMASHING = id("smashing");
	public static final ResourceLocation SOUL_SIPHON = id("soul_siphon");
	public static final ResourceLocation VENOM = id("venom");
	public static final ResourceLocation VERDICT = id("verdict");
	public static final ResourceLocation WILDFIRE = id("wildfire");
	public static final ResourceLocation WITHER_ASPECT = id("wither_aspect");
	public static final ResourceLocation ZEUS_POSEIDON = id("zeus_poseidon");
	private static final String AMULETS = "#practical_enchantments:amulets";
	private static final String LIGHTNING_ROD_SUPPORTED = "#practical_enchantments:lightning_rod_supported";

	private EnchantmentDefinitions() {
	}

	public static void registerAll() {
		aerialHaste();
		arrowfall();
		beheading();
		benevolentStrike();
		bright();
		catAttraction();
		catCharm();
		demonicPact();
		destruction();
		disarm();
		disguise();
		execute();
		eyeOfJudgment();
		flight();
		frenzy();
		heavyBlow();
		incinerate();
		intimidation();
		invisibleAir();
		lifeSteal();
		lightningRod();
		lumberjack();
		mutualDestruction();
		obsidianWalker();
		penetration();
		pointBlank();
		powerful();
		righteousCleave();
		scavenger();
		sniper();
		swiftArrow();
		trauma();
		hideSkin();
		repeatingCrossbow();
		provocation();
		smashing();
		soulSiphon();
		venom();
		verdict();
		wildfire();
		witherAspect();
		zeusPoseidon();
	}

	private static JsonArray armorItems(String tag) {
		JsonArray items = new JsonArray();
		items.add(tag);
		items.add(AMULETS);
		return items;
	}

	private static void aerialHaste() {
		MerlinApi.enchantments()
			.register(AERIAL_HASTE)
			.translationKey(key("aerial_haste"))
			.fallback("浮空速掘")
			.weight(4)
			.maxLevel(1)
			.cost(8, 0, 25, 0)
			.anvilCost(2)
			.slots("head")
			.supportedItems(armorItems("#minecraft:enchantable/head_armor"))
			.acquisition(TRADE_ONLY)
			.category(EnchantmentCategory.ARMOR_HEAD)
			.submit();
	}

	private static void beheading() {
		MerlinApi.enchantments()
			.register(BEHEADING)
			.translationKey(key("beheading"))
			.fallback("夺首")
			.weight(1)
			.maxLevel(3)
			.cost(0, 0, 0, 0)
			.anvilCost(4)
			.slots("mainhand")
			.supportedItems("#minecraft:enchantable/sharp_weapon")
			.acquisition(TRADE_ONLY)
			.submit();
	}

	private static void bright() {
		MerlinApi.enchantments()
			.register(BRIGHT)
			.translationKey(key("bright"))
			.fallback("明朗")
			.weight(10)
			.maxLevel(1)
			.cost(10, 0, 25, 0)
			.anvilCost(2)
			.slots("head")
			.supportedItems(armorItems("#minecraft:enchantable/head_armor"))
			.acquisition(TRADE_ONLY)
			.category(EnchantmentCategory.ARMOR_HEAD)
			.submit();
	}

	private static void catAttraction() {
		MerlinApi.enchantments()
			.register(CAT_ATTRACTION)
			.translationKey(key("cat_attraction"))
			.fallback("吸猫体质")
			.weight(1)
			.maxLevel(1)
			.cost(8, 0, 28, 0)
			.anvilCost(2)
			.slots("legs")
			.supportedItems(armorItems("#minecraft:enchantable/leg_armor"))
			.acquisition(TRADE_ONLY)
			.submit();
	}

	private static void catCharm() {
		MerlinApi.enchantments()
			.register(CAT_CHARM)
			.translationKey(key("cat_charm"))
			.fallback("猫咪护符")
			.weight(1)
			.maxLevel(1)
			.cost(12, 0, 35, 0)
			.anvilCost(3)
			.slots("head")
			.supportedItems(armorItems("#minecraft:enchantable/head_armor"))
			.acquisition(TRADE_ONLY)
			.submit();
	}

	private static void flight() {
		MerlinApi.enchantments()
			.register(FLIGHT)
			.translationKey(key("flight"))
			.fallback("飞行")
			.weight(1)
			.maxLevel(1)
			.cost(0, 0, 0, 0)
			.anvilCost(4)
			.slots("chest")
			.supportedItems(armorItems("#minecraft:enchantable/chest_armor"))
			.acquisition(NEITHER)
			.submit();
	}

	private static void demonicPact() {
		MerlinApi.enchantments()
			.register(DEMONIC_PACT)
			.translationKey(key("demonic_pact"))
			.fallback("恶魔交易")
			.weight(1)
			.maxLevel(3)
			.cost(0, 0, 0, 0)
			.anvilCost(6)
			.slots("chest")
			.supportedItems(armorItems("#minecraft:enchantable/chest_armor"))
			.exclusiveSet(ExclusiveSets.DEATH_SAVE.deepCopy())
			.acquisition(NEITHER)
			.submit();
	}

	private static void destruction() {
		MerlinApi.enchantments()
			.register(DESTRUCTION)
			.translationKey(key("destruction"))
			.fallback("毁灭")
			.weight(1)
			.maxLevel(1)
			.cost(0, 0, 0, 0)
			.anvilCost(0)
			.slots("mainhand")
			.supportedItems("#minecraft:enchantable/mining")
			.exclusiveSet(ExclusiveSets.MINING.deepCopy())
			.acquisition(TRADE_ONLY)
			.submit();
	}

	private static void disguise() {
		MerlinApi.enchantments()
			.register(DISGUISE)
			.translationKey(key("disguise"))
			.fallback("伪装")
			.weight(1)
			.maxLevel(1)
			.cost(12, 0, 35, 0)
			.anvilCost(3)
			.slots("head")
			.supportedItems(DISGUISE_ITEMS)
			.acquisition(TRADE_ONLY)
			.submit();
	}

	private static void execute() {
		MerlinApi.enchantments()
			.register(EXECUTE)
			.translationKey(key("execute"))
			.fallback("残杀")
			.weight(1)
			.maxLevel(1)
			.cost(0, 0, 0, 0)
			.anvilCost(5)
			.slots("mainhand")
			.supportedItems("#minecraft:enchantable/sharp_weapon")
			.acquisition(NEITHER)
			.submit();
	}

	private static void frenzy() {
		MerlinApi.enchantments()
			.register(FRENZY)
			.translationKey(key("frenzy"))
			.fallback("狂暴")
			.weight(1)
			.maxLevel(2)
			.cost(0, 0, 0, 0)
			.anvilCost(3)
			.slots("mainhand")
			.supportedItems("#minecraft:enchantable/sharp_weapon")
			.acquisition(TRADE_ONLY)
			.submit();
	}

	private static void incinerate() {
		MerlinApi.enchantments()
			.register(INCINERATE)
			.translationKey(key("incinerate"))
			.fallback("焚灭")
			.weight(1)
			.maxLevel(1)
			.cost(0, 0, 0, 0)
			.anvilCost(0)
			.slots("mainhand")
			.supportedItems("#minecraft:enchantable/sharp_weapon")
			.exclusiveSet(ExclusiveSets.LOOTING.deepCopy())
			.acquisition(TRADE_ONLY)
			.submit();
	}

	private static void lifeSteal() {
		MerlinApi.enchantments()
			.register(LIFE_STEAL)
			.translationKey(key("life_steal"))
			.fallback("吸血")
			.weight(8)
			.maxLevel(5)
			.cost(4, 8, 24, 8)
			.anvilCost(2)
			.slots("mainhand")
			.supportedItems("#minecraft:enchantable/sharp_weapon")
			.acquisition(TABLE_AND_TRADE)
			.category(EnchantmentCategory.WEAPON)
			.submit();
	}

	private static void lumberjack() {
		MerlinApi.enchantments()
			.register(LUMBERJACK)
			.translationKey(key("lumberjack"))
			.fallback("伐木工")
			.weight(4)
			.maxLevel(1)
			.cost(8, 0, 25, 0)
			.anvilCost(2)
			.slots("mainhand")
			.supportedItems("#minecraft:axes")
			.exclusiveSet(ExclusiveSets.MINING.deepCopy())
			.acquisition(TRADE_ONLY)
			.category(EnchantmentCategory.DIGGER)
			.submit();
	}

	private static void penetration() {
		MerlinApi.enchantments()
			.register(PENETRATION)
			.translationKey(key("penetration"))
			.fallback("贯穿")
			.weight(6)
			.maxLevel(5)
			.cost(6, 8, 28, 8)
			.anvilCost(3)
			.slots("mainhand")
			.supportedItems("#minecraft:enchantable/trident")
			.exclusiveSet(ExclusiveSets.TRIDENT_RIPTIDE.deepCopy())
			.acquisition(TABLE_ONLY)
			.category(EnchantmentCategory.TRIDENT)
			.submit();
	}

	private static void powerful() {
		MerlinApi.enchantments()
			.register(POWERFUL)
			.translationKey(key("powerful"))
			.fallback("强劲")
			.weight(10)
			.maxLevel(5)
			.cost(1, 10, 15, 10)
			.anvilCost(2)
			.slots("mainhand")
			.supportedItems("minecraft:crossbow")
			.exclusiveSet(ExclusiveSets.CROSSBOW.deepCopy())
			.acquisition(TRADE_ONLY)
			.category(EnchantmentCategory.CROSSBOW)
			.submit();
	}

	private static void swiftArrow() {
		MerlinApi.enchantments()
			.register(SWIFT_ARROW)
			.translationKey(key("swift_arrow"))
			.fallback("速矢")
			.weight(6)
			.maxLevel(3)
			.cost(5, 8, 25, 8)
			.anvilCost(2)
			.slots("mainhand", "offhand")
			.supportedItems(BOW_AND_CROSSBOW)
			.acquisition(TABLE_AND_TRADE)
			.category(EnchantmentCategory.BOW)
			.submit();
	}

	private static void trauma() {
		MerlinApi.enchantments()
			.register(TRAUMA)
			.translationKey(key("trauma"))
			.fallback("创伤")
			.weight(4)
			.maxLevel(2)
			.cost(10, 9, 32, 9)
			.anvilCost(3)
			.slots("mainhand")
			.supportedItems("#minecraft:enchantable/sharp_weapon")
			.exclusiveSet(ExclusiveSets.BLADE_EFFECT.deepCopy())
			.acquisition(TABLE_AND_TRADE)
			.category(EnchantmentCategory.WEAPON)
			.submit();
	}

	private static void hideSkin() {
		MerlinApi.enchantments()
			.register(HIDE_SKIN)
			.translationKey(key("hide_skin"))
			.fallback("覆皮")
			.weight(10)
			.maxLevel(1)
			.cost(1, 0, 21, 0)
			.anvilCost(1)
			.slots("armor")
			// 基准的 #practical_enchantments:enchantable/armor 同时含护甲与护身符；1.20.1 的 armor 标签只认 ArmorItem，故把护身符并列写上
			.supportedItems(armorItems("#minecraft:enchantable/armor"))
			.acquisition(TRADE_ONLY)
			.category(EnchantmentCategory.ARMOR)
			.submit();
	}

	private static void repeatingCrossbow() {
		MerlinApi.enchantments()
			.register(REPEATING_CROSSBOW)
			.translationKey(key("repeating_crossbow"))
			.fallback("连弩")
			.weight(5)
			.maxLevel(5)
			.cost(8, 6, 30, 6)
			.anvilCost(3)
			.slots("mainhand")
			.supportedItems("minecraft:crossbow")
			.exclusiveSet(ExclusiveSets.CROSSBOW.deepCopy())
			.acquisition(TRADE_ONLY)
			.category(EnchantmentCategory.CROSSBOW)
			.submit();
	}

	private static void smashing() {
		MerlinApi.enchantments()
			.register(SMASHING)
			.translationKey(key("smashing"))
			.fallback("粉碎")
			.weight(6)
			.maxLevel(5)
			.cost(5, 8, 28, 8)
			.anvilCost(3)
			.slots("mainhand")
			.supportedItems("#minecraft:enchantable/trident")
			.acquisition(TABLE_ONLY)
			.category(EnchantmentCategory.TRIDENT)
			.submit();
	}

	private static void soulSiphon() {
		MerlinApi.enchantments()
			.register(SOUL_SIPHON)
			.translationKey(key("soul_siphon"))
			.fallback("汲灵")
			.weight(7)
			.maxLevel(5)
			.cost(5, 7, 25, 7)
			.anvilCost(2)
			.slots("mainhand")
			.supportedItems("#minecraft:enchantable/sharp_weapon")
			.acquisition(TABLE_AND_TRADE)
			.category(EnchantmentCategory.WEAPON)
			.submit();
	}

	private static void venom() {
		MerlinApi.enchantments()
			.register(VENOM)
			.translationKey(key("venom"))
			.fallback("淬毒")
			.weight(6)
			.maxLevel(2)
			.cost(8, 8, 28, 8)
			.anvilCost(3)
			.slots("mainhand")
			.supportedItems("#minecraft:swords")
			.exclusiveSet(ExclusiveSets.BLADE_EFFECT.deepCopy())
			.acquisition(TABLE_AND_TRADE)
			.category(EnchantmentCategory.WEAPON)
			.submit();
	}

	private static void witherAspect() {
		MerlinApi.enchantments()
			.register(WITHER_ASPECT)
			.translationKey(key("wither_aspect"))
			.fallback("枯萎")
			.weight(1)
			.maxLevel(2)
			.cost(0, 0, 0, 0)
			.anvilCost(4)
			.slots("mainhand")
			.supportedItems("#minecraft:swords")
			.exclusiveSet(ExclusiveSets.BLADE_EFFECT.deepCopy())
			.acquisition(TRADE_ONLY)
			.submit();
	}

	private static void heavyBlow() {
		MerlinApi.enchantments()
			.register(HEAVY_BLOW)
			.translationKey(key("heavy_blow"))
			.fallback("重击")
			.weight(2)
			.maxLevel(1)
			.cost(15, 0, 45, 0)
			.anvilCost(4)
			.slots("mainhand")
			.supportedItems("#minecraft:enchantable/sharp_weapon")
			.exclusiveSet(ExclusiveSets.HEAVY_BLOW.deepCopy())
			.acquisition(TRADE_ONLY)
			.category(EnchantmentCategory.WEAPON)
			.submit();
	}

	private static void invisibleAir() {
		MerlinApi.enchantments()
			.register(INVISIBLE_AIR)
			.translationKey(key("invisible_air"))
			.fallback("风王结界")
			.weight(1)
			.maxLevel(1)
			.cost(20, 0, 50, 0)
			.anvilCost(6)
			.slots("mainhand")
			.supportedItems("#minecraft:swords")
			.acquisition(NEITHER)
			.category(EnchantmentCategory.WEAPON)
			.submit();
	}

	private static void obsidianWalker() {
		MerlinApi.enchantments()
			.register(OBSIDIAN_WALKER)
			.translationKey(key("obsidian_walker"))
			.fallback("龙晶行者")
			.weight(2)
			.maxLevel(1)
			.cost(20, 0, 45, 0)
			.anvilCost(6)
			.slots("feet")
			.supportedItems("#minecraft:enchantable/foot_armor")
			.exclusiveSet(ExclusiveSets.BOOTS.deepCopy())
			.acquisition(NEITHER)
			.category(EnchantmentCategory.ARMOR_FEET)
			.submit();
	}

	private static void provocation() {
		MerlinApi.enchantments()
			.register(PROVOCATION)
			.translationKey(key("provocation"))
			.fallback("挑衅")
			.weight(5)
			.maxLevel(3)
			.cost(12, 8, 40, 10)
			.anvilCost(2)
			.slots("mainhand")
			.supportedItems("#minecraft:enchantable/sharp_weapon")
			.acquisition(TRADE_ONLY)
			.category(EnchantmentCategory.WEAPON)
			.submit();
	}

	/** 只从进化附魔台获得：不进附魔台、不进图书管理员交易、与引雷互斥。 */
	private static void zeusPoseidon() {
		MerlinApi.enchantments()
			.register(ZEUS_POSEIDON)
			.translationKey(key("zeus_poseidon"))
			.fallback("宙斯与波塞冬")
			.weight(1)
			.maxLevel(1)
			.cost(25, 0, 50, 0)
			.anvilCost(8)
			.slots("mainhand")
			.supportedItems("#minecraft:enchantable/trident")
			.exclusiveSet(ExclusiveSets.ZEUS_POSEIDON.deepCopy())
			.acquisition(NEITHER)
			.category(EnchantmentCategory.TRIDENT)
			.submit();
	}

	private static void arrowfall() {
		MerlinApi.enchantments()
			.register(ARROWFALL)
			.translationKey(key("arrowfall"))
			.fallback("落矢")
			.weight(2)
			.maxLevel(5)
			.cost(15, 10, 50, 15)
			.anvilCost(4)
			.slots("mainhand")
			.supportedItems(BOW_AND_CROSSBOW)
			.exclusiveSet(ExclusiveSets.ARROW_AREA.deepCopy())
			.acquisition(TABLE_TRADE_LOOT)
			.category(EnchantmentCategory.BOW)
			.submit();
	}

	private static void benevolentStrike() {
		MerlinApi.enchantments()
			.register(BENEVOLENT_STRIKE)
			.translationKey(key("benevolent_strike"))
			.fallback("仁击")
			.weight(1)
			.maxLevel(1)
			.cost(0, 0, 0, 0)
			.anvilCost(1)
			.slots("mainhand")
			.supportedItems("#minecraft:swords")
			.exclusiveSet(ExclusiveSets.COMBAT_STYLE.deepCopy())
			.acquisition(TRADE_LOOT)
			.category(EnchantmentCategory.WEAPON)
			.submit();
	}

	private static void disarm() {
		MerlinApi.enchantments()
			.register(DISARM)
			.translationKey(key("disarm"))
			.fallback("缴械")
			.weight(1)
			.maxLevel(3)
			.cost(0, 0, 0, 0)
			.anvilCost(4)
			.slots("mainhand")
			.supportedItems("#minecraft:enchantable/sharp_weapon")
			.acquisition(TREASURE)
			.category(EnchantmentCategory.WEAPON)
			.submit();
	}

	private static void eyeOfJudgment() {
		MerlinApi.enchantments()
			.register(EYE_OF_JUDGMENT)
			.translationKey(key("eye_of_judgment"))
			.fallback("审判之眼")
			.weight(1)
			.maxLevel(5)
			.cost(0, 0, 0, 0)
			.anvilCost(4)
			.slots("head")
			.supportedItems(armorItems("#minecraft:enchantable/head_armor"))
			.acquisition(TREASURE)
			.category(EnchantmentCategory.ARMOR_HEAD)
			.submit();
	}

	private static void intimidation() {
		MerlinApi.enchantments()
			.register(INTIMIDATION)
			.translationKey(key("intimidation"))
			.fallback("威压")
			.weight(1)
			.maxLevel(1)
			.cost(0, 0, 0, 0)
			.anvilCost(4)
			.slots("head")
			.supportedItems(armorItems("#minecraft:enchantable/head_armor"))
			.acquisition(TREASURE)
			.category(EnchantmentCategory.ARMOR_HEAD)
			.submit();
	}

	private static void lightningRod() {
		MerlinApi.enchantments()
			.register(LIGHTNING_ROD)
			.translationKey(key("lightning_rod"))
			.fallback("避雷")
			.weight(1)
			.maxLevel(1)
			.cost(0, 0, 0, 0)
			.anvilCost(4)
			.slots("head", "chest", "legs", "feet")
			.supportedItems(LIGHTNING_ROD_SUPPORTED)
			.acquisition(TRADE_TREASURE_CURSE)
			.category(EnchantmentCategory.ARMOR)
			.submit();
	}

	private static void mutualDestruction() {
		MerlinApi.enchantments()
			.register(MUTUAL_DESTRUCTION)
			.translationKey(key("mutual_destruction"))
			.fallback("鱼死网破")
			.weight(1)
			.maxLevel(1)
			.cost(0, 0, 0, 0)
			.anvilCost(1)
			.slots("chest")
			.supportedItems(armorItems("#minecraft:enchantable/chest_armor"))
			.exclusiveSet(ExclusiveSets.DEATH_SAVE.deepCopy())
			.acquisition(TRADE_LOOT)
			.category(EnchantmentCategory.ARMOR_CHEST)
			.submit();
	}

	private static void pointBlank() {
		MerlinApi.enchantments()
			.register(POINT_BLANK)
			.translationKey(key("point_blank"))
			.fallback("临场反应")
			.weight(5)
			.maxLevel(5)
			.cost(10, 8, 40, 10)
			.anvilCost(2)
			.slots("mainhand")
			.supportedItems(BOW_AND_CROSSBOW)
			.exclusiveSet(ExclusiveSets.PRECISION.deepCopy())
			.acquisition(TABLE_TRADE_LOOT)
			.category(EnchantmentCategory.BOW)
			.submit();
	}

	private static void righteousCleave() {
		MerlinApi.enchantments()
			.register(RIGHTEOUS_CLEAVE)
			.translationKey(key("righteous_cleave"))
			.fallback("义斩")
			.weight(1)
			.maxLevel(1)
			.cost(0, 0, 0, 0)
			.anvilCost(1)
			.slots("mainhand")
			.supportedItems("#minecraft:swords")
			.exclusiveSet(ExclusiveSets.COMBAT_STYLE.deepCopy())
			.acquisition(TRADE_LOOT)
			.category(EnchantmentCategory.WEAPON)
			.submit();
	}

	private static void scavenger() {
		MerlinApi.enchantments()
			.register(SCAVENGER)
			.translationKey(key("scavenger"))
			.fallback("收猎")
			.weight(4)
			.maxLevel(1)
			.cost(5, 0, 25, 0)
			.anvilCost(2)
			.slots("mainhand")
			.supportedItems(BOW_AND_CROSSBOW)
			.acquisition(TABLE_TRADE_LOOT)
			.category(EnchantmentCategory.BOW)
			.submit();
	}

	private static void sniper() {
		MerlinApi.enchantments()
			.register(SNIPER)
			.translationKey(key("sniper"))
			.fallback("狙击手")
			.weight(5)
			.maxLevel(5)
			.cost(10, 8, 40, 10)
			.anvilCost(2)
			.slots("mainhand")
			.supportedItems(BOW_AND_CROSSBOW)
			.exclusiveSet(ExclusiveSets.PRECISION.deepCopy())
			.acquisition(TABLE_TRADE_LOOT)
			.category(EnchantmentCategory.BOW)
			.submit();
	}

	private static void verdict() {
		MerlinApi.enchantments()
			.register(VERDICT)
			.translationKey(key("verdict"))
			.fallback("裁决")
			.weight(1)
			.maxLevel(5)
			.cost(0, 0, 0, 0)
			.anvilCost(4)
			.slots("mainhand")
			.supportedItems("#minecraft:swords")
			.acquisition(TREASURE)
			.category(EnchantmentCategory.WEAPON)
			.submit();
	}

	private static void wildfire() {
		MerlinApi.enchantments()
			.register(WILDFIRE)
			.translationKey(key("wildfire"))
			.fallback("燎原")
			.weight(1)
			.maxLevel(1)
			.cost(0, 0, 0, 0)
			.anvilCost(2)
			.slots("feet")
			.supportedItems("#minecraft:enchantable/foot_armor")
			.exclusiveSet(ExclusiveSets.BOOTS.deepCopy())
			.acquisition(TRADE_LOOT)
			.category(EnchantmentCategory.ARMOR_FEET)
			.submit();
	}

	private static String key(String path) {
		return "enchantment." + PracticalEnchantments.MOD_ID + "." + path;
	}

	private static ResourceLocation id(String path) {
		return new ResourceLocation(PracticalEnchantments.MOD_ID, path);
	}
}
