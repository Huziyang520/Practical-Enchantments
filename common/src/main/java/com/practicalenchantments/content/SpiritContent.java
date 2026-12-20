// 木灵系列：木灵团及其一整套建筑方块。

package com.practicalenchantments.content;

import com.huziyang520.merlinlib.platform.Services;
import com.practicalenchantments.PracticalEnchantments;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.sounds.BlockSoundSets;

public final class SpiritContent {
	public static final Identifier SPIRIT_ORB = id("spirit_orb");
	public static final Identifier SPIRIT_BLOCK = id("spirit_block");
	public static final Identifier SPIRIT_STAIRS = id("spirit_stairs");
	public static final Identifier SPIRIT_SLAB = id("spirit_slab");
	public static final Identifier SPIRIT_WALL = id("spirit_wall");
	public static final Identifier POLISHED_SPIRIT_BLOCK = id("polished_spirit_block");
	public static final Identifier POLISHED_SPIRIT_STAIRS = id("polished_spirit_stairs");
	public static final Identifier POLISHED_SPIRIT_SLAB = id("polished_spirit_slab");
	public static final Identifier POLISHED_SPIRIT_WALL = id("polished_spirit_wall");
	public static final Identifier SPIRIT_BRICKS = id("spirit_bricks");
	public static final Identifier SPIRIT_BRICK_STAIRS = id("spirit_brick_stairs");
	public static final Identifier SPIRIT_BRICK_SLAB = id("spirit_brick_slab");
	public static final Identifier SPIRIT_BRICK_WALL = id("spirit_brick_wall");
	public static final Identifier CHISELED_SPIRIT_BLOCK = id("chiseled_spirit_block");
	private static final List<Identifier> BLOCKS = List.of(
			SPIRIT_BLOCK, SPIRIT_STAIRS, SPIRIT_SLAB, SPIRIT_WALL,
			POLISHED_SPIRIT_BLOCK, POLISHED_SPIRIT_STAIRS, POLISHED_SPIRIT_SLAB, POLISHED_SPIRIT_WALL,
			SPIRIT_BRICKS, SPIRIT_BRICK_STAIRS, SPIRIT_BRICK_SLAB, SPIRIT_BRICK_WALL,
			CHISELED_SPIRIT_BLOCK);
	private static boolean registered;

	private SpiritContent() {
	}

	public static void register() {
		if (registered) {
			return;
		}
		registered = true;
		registerBlock(SPIRIT_BLOCK, () -> new Block(blockProps(SPIRIT_BLOCK)));
		registerBlock(POLISHED_SPIRIT_BLOCK, () -> new Block(blockProps(POLISHED_SPIRIT_BLOCK)));
		registerBlock(SPIRIT_BRICKS, () -> new Block(blockProps(SPIRIT_BRICKS)));
		registerBlock(CHISELED_SPIRIT_BLOCK, () -> new Block(blockProps(CHISELED_SPIRIT_BLOCK)));
		registerBlock(SPIRIT_STAIRS,
				() -> new SpiritStairsBlock(baseState(SPIRIT_BLOCK), blockProps(SPIRIT_STAIRS)));
		registerBlock(SPIRIT_SLAB, () -> new SlabBlock(blockProps(SPIRIT_SLAB)));
		registerBlock(SPIRIT_WALL, () -> new WallBlock(blockProps(SPIRIT_WALL)));
		registerBlock(POLISHED_SPIRIT_STAIRS,
				() -> new SpiritStairsBlock(baseState(POLISHED_SPIRIT_BLOCK), blockProps(POLISHED_SPIRIT_STAIRS)));
		registerBlock(POLISHED_SPIRIT_SLAB, () -> new SlabBlock(blockProps(POLISHED_SPIRIT_SLAB)));
		registerBlock(POLISHED_SPIRIT_WALL, () -> new WallBlock(blockProps(POLISHED_SPIRIT_WALL)));
		registerBlock(SPIRIT_BRICK_STAIRS,
				() -> new SpiritStairsBlock(baseState(SPIRIT_BRICKS), blockProps(SPIRIT_BRICK_STAIRS)));
		registerBlock(SPIRIT_BRICK_SLAB, () -> new SlabBlock(blockProps(SPIRIT_BRICK_SLAB)));
		registerBlock(SPIRIT_BRICK_WALL, () -> new WallBlock(blockProps(SPIRIT_BRICK_WALL)));
		Services.REGISTRATIONS.register(BuiltInRegistries.ITEM, SPIRIT_ORB, () -> new Item(itemProps(SPIRIT_ORB)));
	}

	private static void registerBlock(Identifier id, Supplier<Block> block) {
		Services.REGISTRATIONS.register(BuiltInRegistries.BLOCK, id, block);
		Services.REGISTRATIONS.register(BuiltInRegistries.ITEM, id, () -> {
			Block registered = BuiltInRegistries.BLOCK.getValue(id);
			BlockItem item = new BlockItem(registered, itemProps(id).useBlockDescriptionPrefix());
			item.registerBlocks(Item.BY_BLOCK, item);
			return item;
		});
	}

	private static BlockState baseState(Identifier id) {
		return BuiltInRegistries.BLOCK.getValue(id).defaultBlockState();
	}

	private static BlockBehaviour.Properties blockProps(Identifier id) {
		return BlockBehaviour.Properties.of()
				.setId(ResourceKey.create(Registries.BLOCK, id))
				.strength(1.5F, 6.0F)
				.sound(BlockSoundSets.CALCITE)
				.requiresCorrectToolForDrops();
	}

	private static Item.Properties itemProps(Identifier id) {
		return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id));
	}

	public static List<ItemStack> tabEntries() {
		List<ItemStack> stacks = new ArrayList<>();
		stacks.add(new ItemStack(PeContent.item(SPIRIT_ORB)));
		for (Identifier block : BLOCKS) {
			stacks.add(new ItemStack(PeContent.item(block)));
		}
		return stacks;
	}

	private static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(PracticalEnchantments.MOD_ID, path);
	}

	private static final class SpiritStairsBlock extends StairBlock {
		private SpiritStairsBlock(BlockState baseState, BlockBehaviour.Properties properties) {
			super(baseState, properties);
		}
	}
}
