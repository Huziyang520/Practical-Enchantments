// 2.0 迁移：chinese -> flight，清掉旧 gentle_descent / undying_drop；逐区块幂等。

package com.practicalenchantments.migration;

import com.practicalenchantments.PracticalEnchantments;
import com.practicalenchantments.enchantment.support.VerdictTracker;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.saveddata.SavedData;

public final class PeLegacyMigration {
	private static final ResourceLocation CHINESE = id("chinese");
	private static final ResourceLocation GENTLE_DESCENT = id("gentle_descent");
	private static final ResourceLocation UNDYING_DROP = id("undying_drop");
	private static final ResourceLocation FLIGHT = id("flight");
	private static final int CHUNK_RADIUS = 8;
	private static boolean started;

	private PeLegacyMigration() {
	}

	public static void onServerStarted(MinecraftServer server) {
		if (started) {
			return;
		}
		started = true;
		for (ServerLevel level : server.getAllLevels()) {
			VerdictTracker.get(level).expire();
			migrateLoaded(level, false);
		}
	}

	public static void onPlayerJoin(ServerPlayer player) {
		if (player.level() instanceof ServerLevel level) {
			MigrationData data = data(level);
			removedThisRun = 0;
			int stacks = migratePlayer(player);
			if (stacks > 0) {
				PracticalEnchantments.info("[PE2.0] migrated {} stacks, removed {} legacy enchantments",
						stacks, removedThisRun);
				data.setDirty();
			}
		}
	}

	public static void tickPeriodic(ServerLevel level) {
		migrateLoaded(level, true);
	}

	private static void migrateLoaded(ServerLevel level, boolean periodic) {
		MigrationData data = data(level);
		int stacks = 0;
		removedThisRun = 0;
		for (ServerPlayer player : level.players()) {
			stacks += migratePlayer(player);
		}
		for (Entity entity : level.getAllEntities()) {
			if (entity instanceof LivingEntity living) {
				stacks += migrateLiving(living);
			} else if (entity instanceof ItemEntity item) {
				stacks += migrateStack(item.getItem()) ? 1 : 0;
			}
		}
		Set<Long> scanned = data.chunks;
		for (ServerPlayer player : level.players()) {
			ChunkPos center = player.chunkPosition();
			for (int dx = -CHUNK_RADIUS; dx <= CHUNK_RADIUS; dx++) {
				for (int dz = -CHUNK_RADIUS; dz <= CHUNK_RADIUS; dz++) {
					long key = key(center.x + dx, center.z + dz);
					if (scanned.contains(key)) {
						continue;
					}
					LevelChunk chunk = level.getChunkSource().getChunkNow(center.x + dx, center.z + dz);
					if (chunk == null) {
						continue;
					}
					stacks += migrateChunk(chunk);
					scanned.add(key);
					data.setDirty();
				}
			}
		}
		if (stacks > 0) {
			PracticalEnchantments.info("[PE2.0] migrated {} stacks, removed {} legacy enchantments",
					stacks, removedThisRun);
		}
	}

	private static int migratePlayer(ServerPlayer player) {
		int stacks = 0;
		for (ItemStack stack : player.getInventory().items) {
			stacks += migrateStack(stack) ? 1 : 0;
		}
		if (migrateStack(player.getInventory().getSelected())) {
			stacks++;
		}
		for (EquipmentSlot slot : EquipmentSlot.values()) {
			stacks += migrateStack(player.getItemBySlot(slot)) ? 1 : 0;
		}
		for (int index = 0; index < player.getEnderChestInventory().getContainerSize(); index++) {
			stacks += migrateStack(player.getEnderChestInventory().getItem(index)) ? 1 : 0;
		}
		return stacks;
	}

	private static int migrateLiving(LivingEntity living) {
		int stacks = 0;
		for (EquipmentSlot slot : EquipmentSlot.values()) {
			stacks += migrateStack(living.getItemBySlot(slot)) ? 1 : 0;
		}
		stacks += migrateStack(living.getMainHandItem()) ? 1 : 0;
		stacks += migrateStack(living.getOffhandItem()) ? 1 : 0;
		return stacks;
	}

	private static int migrateChunk(LevelChunk chunk) {
		int stacks = 0;
		for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
			if (!(blockEntity instanceof Container container)) {
				continue;
			}
			for (int index = 0; index < container.getContainerSize(); index++) {
				ItemStack stack = container.getItem(index);
				if (migrateStack(stack)) {
					container.setItem(index, stack);
					stacks++;
				}
			}
		}
		return stacks;
	}

	private static int removedThisRun;

	private static boolean migrateStack(ItemStack stack) {
		if (stack == null || stack.isEmpty()) {
			return false;
		}
		Map<Enchantment, Integer> current = EnchantmentHelper.getEnchantments(stack);
		if (current.isEmpty()) {
			return false;
		}
		int flightLevel = 0;
		int chineseLevel = 0;
		boolean removed = false;
		Map<Enchantment, Integer> next = new LinkedHashMap<>();
		for (Map.Entry<Enchantment, Integer> entry : current.entrySet()) {
			ResourceLocation id = BuiltInRegistries.ENCHANTMENT.getKey(entry.getKey());
			if (id == null) {
				next.put(entry.getKey(), entry.getValue());
				continue;
			}
			if (id.equals(CHINESE)) {
				chineseLevel = Math.max(chineseLevel, entry.getValue());
				removed = true;
				continue;
			}
			if (id.equals(GENTLE_DESCENT) || id.equals(UNDYING_DROP)) {
				removed = true;
				continue;
			}
			if (id.equals(FLIGHT)) {
				flightLevel = Math.max(flightLevel, entry.getValue());
			}
			next.put(entry.getKey(), entry.getValue());
		}
		Enchantment flight = BuiltInRegistries.ENCHANTMENT.get(FLIGHT);
		if (chineseLevel > 0 && flight != null) {
			next.put(flight, Math.max(flightLevel, chineseLevel));
		}
		if (!removed) {
			return false;
		}
		int before = current.size();
		removedThisRun += Math.max(0, before - next.size());
		EnchantmentHelper.setEnchantments(next, stack);
		return true;
	}

	private static MigrationData data(ServerLevel level) {
		return level.getDataStorage().computeIfAbsent(MigrationData::load, MigrationData::new, MigrationData.NAME);
	}

	private static long key(int x, int z) {
		return ((long) x << 32) | (z & 0xFFFFFFFFL);
	}

	private static ResourceLocation id(String path) {
		return new ResourceLocation(PracticalEnchantments.MOD_ID, path);
	}

	public static final class MigrationData extends SavedData {
		private static final String NAME = "practical_enchantments_migrated_2_0";

		private final Set<Long> chunks;

		public MigrationData() {
			this(new HashSet<>());
		}

		private MigrationData(Set<Long> chunks) {
			this.chunks = new HashSet<>(chunks);
		}

		@Override
		public CompoundTag save(CompoundTag tag) {
			long[] values = new long[this.chunks.size()];
			int index = 0;
			for (Long chunk : this.chunks) {
				values[index++] = chunk;
			}
			tag.put("chunks", new LongArrayTag(values));
			return tag;
		}

		private static MigrationData load(CompoundTag tag) {
			Set<Long> chunks = new HashSet<>();
			for (long value : tag.getLongArray("chunks")) {
				chunks.add(value);
			}
			return new MigrationData(chunks);
		}
	}
}
