// PE 自有内容：有瑕疵的黑曜石、四个护身符与独立创造页签。

package com.practicalenchantments.content;

import com.huziyang520.merlinlib.platform.Services;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public final class PeContent {
	private static final String NAMESPACE = "practical_enchantments";
	public static final Identifier FLAWED_OBSIDIAN = id("flawed_obsidian");
	public static final Identifier EVOLUTION_TABLE = id("evolution_table");
	public static final Identifier BOOK_BAG_LEATHER = id("book_bag_leather");
	public static final Identifier BOOK_BAG_IRON = id("book_bag_iron");
	public static final Identifier BOOK_BAG_GOLD = id("book_bag_gold");
	public static final Identifier BOOK_BAG_DIAMOND = id("book_bag_diamond");
	public static final Identifier BOOK_BAG_NETHERITE = id("book_bag_netherite");
	private static final Identifier[] BOOK_BAGS = {
			BOOK_BAG_LEATHER, BOOK_BAG_IRON, BOOK_BAG_GOLD, BOOK_BAG_DIAMOND, BOOK_BAG_NETHERITE};
	private static final int[] BOOK_BAG_CAPACITY = {27, 54, 81, 135, 216};
	private static final Rarity[] BOOK_BAG_RARITY = {
			Rarity.COMMON, Rarity.UNCOMMON, Rarity.UNCOMMON, Rarity.RARE, Rarity.EPIC};
	private static final Rarity[] AMULET_RARITY = {Rarity.COMMON, Rarity.UNCOMMON, Rarity.RARE, Rarity.EPIC};
	private static final int[] BOOK_BAG_LOOT_BOOKS = {2, 3, 4, 5, 6};
	public static final Identifier IRON_AMULET = id("iron_amulet");
	public static final Identifier GOLDEN_AMULET = id("golden_amulet");
	public static final Identifier DIAMOND_AMULET = id("diamond_amulet");
	public static final Identifier NETHERITE_AMULET = id("netherite_amulet");
	public static final Identifier ACTIVATION_CORE = id("activation_core");
	public static final Identifier EXPLOSIVE_ARROW = id("explosive_arrow");
	public static final Identifier TELEPORT_ARROW = id("teleport_arrow");
	public static final Identifier THUNDER_ARROW = id("thunder_arrow");
	public static final Identifier THUNDER_ALLOY_INGOT = id("thunder_alloy_ingot");
	public static final Identifier THUNDER_ALLOY_NUGGET = id("thunder_alloy_nugget");
	public static final Identifier THUNDER_ALLOY_BLOCK = id("thunder_alloy_block");
	public static final Identifier CUT_THUNDER_ALLOY_BLOCK = id("cut_thunder_alloy_block");
	public static final Identifier CUT_THUNDER_ALLOY_STAIRS = id("cut_thunder_alloy_stairs");
	public static final Identifier CUT_THUNDER_ALLOY_SLAB = id("cut_thunder_alloy_slab");
	public static final Identifier ENDER_FRAGMENT = id("ender_fragment");
	public static final Identifier SLIME_DROPLET = id("slime_droplet");
	public static final Identifier STURDY_ANVIL = id("sturdy_anvil");
	public static final Identifier FLETCHING_TABLE = id("fletching_table");
	public static final Identifier TAB = id("main");
	public static final Identifier BOOKS_TAB = id("books");
	private static volatile ItemStack evolutionBookIcon = ItemStack.EMPTY;
	private static final List<Identifier> AMULETS =
			List.of(IRON_AMULET, GOLDEN_AMULET, DIAMOND_AMULET, NETHERITE_AMULET);
	private static final List<Supplier<ItemStack>> EXTRA_TAB_ENTRIES = new ArrayList<>();
	private static boolean registered;
	private static Block flawedObsidian;

	private PeContent() {
	}

	public static void register() {
		if (registered) {
			return;
		}
		registered = true;
		Services.REGISTRATIONS.register(BuiltInRegistries.BLOCK, FLAWED_OBSIDIAN, PeContent::createBlock);
		Services.REGISTRATIONS.register(BuiltInRegistries.ITEM, FLAWED_OBSIDIAN, PeContent::createBlockItem);
		Services.REGISTRATIONS.register(BuiltInRegistries.BLOCK, EVOLUTION_TABLE, PeContent::createEvolutionTable);
		Services.REGISTRATIONS.register(BuiltInRegistries.ITEM, EVOLUTION_TABLE,
				() -> createBlockItem(EVOLUTION_TABLE));
		Services.REGISTRATIONS.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, EVOLUTION_TABLE,
				PeContent::createEvolutionTableEntity);
		for (int index = 0; index < BOOK_BAGS.length; index++) {
			Identifier bag = BOOK_BAGS[index];
			int capacity = BOOK_BAG_CAPACITY[index];
			int lootBooks = BOOK_BAG_LOOT_BOOKS[index];
			Rarity rarity = BOOK_BAG_RARITY[index];
			Services.REGISTRATIONS.register(BuiltInRegistries.ITEM, bag,
					() -> new BookBagItem(itemProperties(bag).stacksTo(1).rarity(rarity), capacity, lootBooks));
		}
		for (int index = 0; index < AMULETS.size(); index++) {
			Identifier amulet = AMULETS.get(index);
			Rarity rarity = AMULET_RARITY[index];
			Services.REGISTRATIONS.register(BuiltInRegistries.ITEM, amulet,
					// 护身符进不了附魔台，但战利品注入与升级复制都要它存附魔：没有这个默认组件，enchant() 是空操作。
					() -> new Item(itemProperties(amulet).stacksTo(1).rarity(rarity)
							.component(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY)));
		}
		Services.REGISTRATIONS.register(BuiltInRegistries.ITEM, ACTIVATION_CORE,
				() -> new ActivationCoreItem(itemProperties(ACTIVATION_CORE)));
		Services.REGISTRATIONS.register(BuiltInRegistries.ITEM, EXPLOSIVE_ARROW,
				() -> new net.minecraft.world.item.ArrowItem(itemProperties(EXPLOSIVE_ARROW)));
		Services.REGISTRATIONS.register(BuiltInRegistries.ITEM, TELEPORT_ARROW,
				() -> new net.minecraft.world.item.ArrowItem(itemProperties(TELEPORT_ARROW)));
		Services.REGISTRATIONS.register(BuiltInRegistries.ITEM, THUNDER_ARROW,
				() -> new net.minecraft.world.item.ArrowItem(itemProperties(THUNDER_ARROW)));
		Services.REGISTRATIONS.register(BuiltInRegistries.ITEM, THUNDER_ALLOY_INGOT,
				() -> new Item(itemProperties(THUNDER_ALLOY_INGOT)));
		Services.REGISTRATIONS.register(BuiltInRegistries.ITEM, THUNDER_ALLOY_NUGGET,
				() -> new Item(itemProperties(THUNDER_ALLOY_NUGGET)));
		Services.REGISTRATIONS.register(BuiltInRegistries.BLOCK, THUNDER_ALLOY_BLOCK, PeContent::createThunderAlloyBlock);
		Services.REGISTRATIONS.register(BuiltInRegistries.ITEM, THUNDER_ALLOY_BLOCK,
				() -> createBlockItem(THUNDER_ALLOY_BLOCK));
		Services.REGISTRATIONS.register(BuiltInRegistries.BLOCK, CUT_THUNDER_ALLOY_BLOCK, PeContent::createCutThunderAlloyBlock);
		Services.REGISTRATIONS.register(BuiltInRegistries.ITEM, CUT_THUNDER_ALLOY_BLOCK,
				() -> createBlockItem(CUT_THUNDER_ALLOY_BLOCK));
		Services.REGISTRATIONS.register(BuiltInRegistries.BLOCK, CUT_THUNDER_ALLOY_STAIRS,
				() -> new ThunderStairsBlock(block(CUT_THUNDER_ALLOY_BLOCK).defaultBlockState(),
						thunderBlockProperties(CUT_THUNDER_ALLOY_STAIRS)));
		Services.REGISTRATIONS.register(BuiltInRegistries.ITEM, CUT_THUNDER_ALLOY_STAIRS,
				() -> createBlockItem(CUT_THUNDER_ALLOY_STAIRS));
		Services.REGISTRATIONS.register(BuiltInRegistries.BLOCK, CUT_THUNDER_ALLOY_SLAB,
				() -> new SlabBlock(thunderBlockProperties(CUT_THUNDER_ALLOY_SLAB)));
		Services.REGISTRATIONS.register(BuiltInRegistries.ITEM, CUT_THUNDER_ALLOY_SLAB,
				() -> createBlockItem(CUT_THUNDER_ALLOY_SLAB));
		Services.REGISTRATIONS.register(BuiltInRegistries.ITEM, ENDER_FRAGMENT,
				() -> new Item(itemProperties(ENDER_FRAGMENT)));
		Services.REGISTRATIONS.register(BuiltInRegistries.ITEM, SLIME_DROPLET,
				() -> new Item(itemProperties(SLIME_DROPLET)));
		Services.REGISTRATIONS.register(BuiltInRegistries.BLOCK, STURDY_ANVIL, PeContent::createSturdyAnvil);
		Services.REGISTRATIONS.register(BuiltInRegistries.ITEM, STURDY_ANVIL, PeContent::createSturdyAnvilItem);
		Services.REGISTRATIONS.register(BuiltInRegistries.CREATIVE_MODE_TAB, TAB, PeContent::createTab);
		Services.REGISTRATIONS.register(BuiltInRegistries.CREATIVE_MODE_TAB, BOOKS_TAB, PeContent::createBookTab);
		SpiritContent.register();
		PeRecipes.register();
	}

	public static Block block(Identifier id) {
		Block created = flawedObsidian;
		if (created != null && FLAWED_OBSIDIAN.equals(id)) {
			return created;
		}
		return BuiltInRegistries.BLOCK.getValue(id);
	}

	public static Item item(Identifier id) {
		return BuiltInRegistries.ITEM.getValue(id);
	}

	public static boolean isAmulet(ItemStack stack) {
		if (stack == null || stack.isEmpty()) {
			return false;
		}
		for (Identifier amulet : AMULETS) {
			if (stack.is(item(amulet))) {
				return true;
			}
		}
		return false;
	}

	public static List<Identifier> amulets() {
		return AMULETS;
	}

	private static Block createBlock() {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, FLAWED_OBSIDIAN);
		Block created = new FlawedObsidianBlock(BlockBehaviour.Properties.of()
				.setId(key)
				.noLootTable()
				.strength(0.5F));
		flawedObsidian = created;
		return created;
	}

	private static Item createBlockItem() {
		Block block = block(FLAWED_OBSIDIAN);
		BlockItem item = new BlockItem(block, blockItemProperties(FLAWED_OBSIDIAN));
		item.registerBlocks(Item.BY_BLOCK, item);
		return item;
	}

	private static Block createSturdyAnvil() {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, STURDY_ANVIL);
		return new AnvilBlock(BlockBehaviour.Properties.of()
				.setId(key)
				.mapColor(MapColor.METAL)
				.requiresCorrectToolForDrops()
				.strength(5.0F, 1200.0F)
				.sound(BlockSoundSets.ANVIL)
				.pushReaction(PushReaction.IMMOVEABLE));
	}

	private static Item createSturdyAnvilItem() {
		Block block = block(STURDY_ANVIL);
		BlockItem item = new BlockItem(block, blockItemProperties(STURDY_ANVIL).fireResistant());
		item.registerBlocks(Item.BY_BLOCK, item);
		return item;
	}

	private static Block createEvolutionTable() {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, EVOLUTION_TABLE);
		return new EvolutionTableBlock(BlockBehaviour.Properties.of()
				.setId(key)
				.strength(2.5F)
				.requiresCorrectToolForDrops()
				.noOcclusion()
				.lightLevel(state -> state.getValue(EvolutionTableBlock.WORKING) ? 7 : 0));
	}

	private static Block createThunderAlloyBlock() {
		return new Block(thunderBlockProperties(THUNDER_ALLOY_BLOCK));
	}

	private static Block createCutThunderAlloyBlock() {
		return new Block(thunderBlockProperties(CUT_THUNDER_ALLOY_BLOCK));
	}

	private static BlockBehaviour.Properties thunderBlockProperties(Identifier id) {
		return BlockBehaviour.Properties.of()
				.setId(ResourceKey.create(Registries.BLOCK, id))
				.mapColor(MapColor.METAL)
				.requiresCorrectToolForDrops()
				.strength(5.0F, 6.0F)
				.sound(BlockSoundSets.COPPER);
	}

	private static Item createBlockItem(Identifier id) {
		Block block = block(id);
		BlockItem item = new BlockItem(block, blockItemProperties(id));
		item.registerBlocks(Item.BY_BLOCK, item);
		return item;
	}

	private static BlockEntityType<EvolutionTableBlockEntity> createEvolutionTableEntity() {
		EvolutionTableBlockEntity.TYPE = new BlockEntityType<>(EvolutionTableBlockEntity::new,
				Set.of(block(EVOLUTION_TABLE)));
		return EvolutionTableBlockEntity.TYPE;
	}

	private static Item.Properties itemProperties(Identifier id) {
		return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id));
	}

	private static Item.Properties blockItemProperties(Identifier id) {
		return itemProperties(id).useBlockDescriptionPrefix();
	}

	public static ResourceKey<CreativeModeTab> tabKey() {
		return ResourceKey.create(Registries.CREATIVE_MODE_TAB, TAB);
	}

	public static ResourceKey<CreativeModeTab> booksTabKey() {
		return ResourceKey.create(Registries.CREATIVE_MODE_TAB, BOOKS_TAB);
	}

	public static List<ItemStack> tabEntries() {
		List<ItemStack> stacks = new ArrayList<>();
		stacks.add(new ItemStack(item(FLAWED_OBSIDIAN)));
		stacks.add(new ItemStack(item(EVOLUTION_TABLE)));
		for (Identifier bag : BOOK_BAGS) {
			stacks.add(new ItemStack(item(bag)));
		}
		for (Identifier amulet : AMULETS) {
			stacks.add(new ItemStack(item(amulet)));
		}
		stacks.add(new ItemStack(item(ACTIVATION_CORE)));
		stacks.add(new ItemStack(item(EXPLOSIVE_ARROW)));
		stacks.add(new ItemStack(item(TELEPORT_ARROW)));
		stacks.add(new ItemStack(item(THUNDER_ARROW)));
		stacks.add(new ItemStack(item(THUNDER_ALLOY_INGOT)));
		stacks.add(new ItemStack(item(THUNDER_ALLOY_NUGGET)));
		stacks.add(new ItemStack(item(THUNDER_ALLOY_BLOCK)));
		stacks.add(new ItemStack(item(CUT_THUNDER_ALLOY_BLOCK)));
		stacks.add(new ItemStack(item(CUT_THUNDER_ALLOY_STAIRS)));
		stacks.add(new ItemStack(item(CUT_THUNDER_ALLOY_SLAB)));
		stacks.add(new ItemStack(item(ENDER_FRAGMENT)));
		stacks.add(new ItemStack(item(SLIME_DROPLET)));
		stacks.add(new ItemStack(item(STURDY_ANVIL)));
		stacks.addAll(SpiritContent.tabEntries());
		for (Supplier<ItemStack> entry : EXTRA_TAB_ENTRIES) {
			stacks.add(entry.get());
		}
		return stacks;
	}

	public static void addTabEntry(Supplier<ItemStack> entry) {
		EXTRA_TAB_ENTRIES.add(entry);
	}

	private static CreativeModeTab createTab() {
		return CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
				.title(Component.translatable("itemGroup.practical_enchantments.main"))
				.icon(() -> new ItemStack(item(EVOLUTION_TABLE)))
				.build();
	}

	private static CreativeModeTab createBookTab() {
		return CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
				.title(Component.translatable("itemGroup.practical_enchantments.books"))
				.icon(PeContent::evolutionBookIcon)
				.build();
	}

	public static List<ItemStack> bookEntries(HolderLookup.Provider registries) {
		List<ItemStack> stacks = new ArrayList<>();
		if (registries == null) {
			return stacks;
		}
		registries.lookupOrThrow(Registries.ENCHANTMENT).listElements()
				.filter(holder -> holder.unwrapKey()
						.map(key -> NAMESPACE.equals(key.identifier().getNamespace())).orElse(false))
				.sorted(Comparator.comparing(holder -> holder.unwrapKey()
						.map(key -> key.identifier().toString()).orElse("")))
				.forEach(holder -> stacks.add(EnchantmentHelper.createBook(
						new EnchantmentInstance(holder, holder.value().getMaxLevel()))));
		return stacks;
	}

	public static ItemStack evolutionBookIcon() {
		return evolutionBookIcon;
	}

	public static void cacheEvolutionBookIcon(HolderLookup.Provider registries) {
		if (!evolutionBookIcon.isEmpty() || registries == null) {
			return;
		}
		registries.lookupOrThrow(Registries.ENCHANTMENT)
				.get(ResourceKey.create(Registries.ENCHANTMENT, PeEvolution.ZEUS_POSEIDON))
				.ifPresent(holder -> evolutionBookIcon = EnchantmentHelper.createBook(
						new EnchantmentInstance(holder, 1)));
	}

	private static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(NAMESPACE, path);
	}

	private static final class ThunderStairsBlock extends StairBlock {
		private ThunderStairsBlock(BlockState baseState, BlockBehaviour.Properties properties) {
			super(baseState, properties);
		}
	}
}
