// 裁决命中计数：同一玩家对同一目标累计，换目标或死亡后清零。

package com.practicalenchantments.enchantment.support;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;

public final class VerdictTracker extends SavedData {
	private static final String FILE_ID = "practical_enchantments_verdict_hits";
	private static final int MAX_ENTRIES = 10_000;
	private static final long EXPIRE_MILLIS = 30L * 24L * 60L * 60L * 1000L;
	private static final java.util.Set<UUID> APPLYING = java.util.concurrent.ConcurrentHashMap.newKeySet();
	// 1.21.1 只认 SavedData.Factory + NBT，没有 SavedDataType/Codec 存取。
	public static final SavedData.Factory<VerdictTracker> FACTORY = new SavedData.Factory<>(
			VerdictTracker::new,
			VerdictTracker::load,
			DataFixTypes.LEVEL);

	private final Map<String, Integer> hits;
	private final Map<String, Long> stamps;

	public VerdictTracker() {
		this(new HashMap<>(), new HashMap<>());
	}

	private VerdictTracker(Map<String, Integer> hits, Map<String, Long> stamps) {
		this.hits = new HashMap<>(hits);
		this.stamps = new HashMap<>(stamps);
	}

	public static VerdictTracker get(ServerLevel level) {
		return level.getDataStorage().computeIfAbsent(FACTORY, FILE_ID);
	}

	private static VerdictTracker load(CompoundTag tag, HolderLookup.Provider registries) {
		return new VerdictTracker(readInts(tag.getCompound("hits")), readLongs(tag.getCompound("stamps")));
	}

	@Override
	public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
		CompoundTag hitTag = new CompoundTag();
		this.hits.forEach(hitTag::putInt);
		CompoundTag stampTag = new CompoundTag();
		this.stamps.forEach(stampTag::putLong);
		tag.put("hits", hitTag);
		tag.put("stamps", stampTag);
		return tag;
	}

	private static Map<String, Integer> readInts(CompoundTag tag) {
		Map<String, Integer> values = new HashMap<>();
		for (String key : tag.getAllKeys()) {
			values.put(key, tag.getInt(key));
		}
		return values;
	}

	private static Map<String, Long> readLongs(CompoundTag tag) {
		Map<String, Long> values = new HashMap<>();
		for (String key : tag.getAllKeys()) {
			values.put(key, tag.getLong(key));
		}
		return values;
	}

	public int hits(UUID player, UUID target) {
		return this.hits.getOrDefault(key(player, target), 0);
	}

	public int record(UUID player, UUID target) {
		if (this.hits.size() > MAX_ENTRIES) {
			this.hits.clear();
			this.stamps.clear();
		}
		String key = key(player, target);
		int value = this.hits.getOrDefault(key, 0) + 1;
		this.hits.put(key, value);
		this.stamps.put(key, System.currentTimeMillis());
		this.setDirty();
		return value;
	}

	public void clearTarget(UUID target) {
		String suffix = "|" + target;
		boolean changed = this.hits.keySet().removeIf(key -> key.endsWith(suffix));
		changed |= this.stamps.keySet().removeIf(key -> key.endsWith(suffix));
		if (changed) {
			this.setDirty();
		}
	}

	public void expire() {
		long cutoff = System.currentTimeMillis() - EXPIRE_MILLIS;
		boolean changed = this.stamps.entrySet().removeIf(entry -> entry.getValue() < cutoff);
		if (changed) {
			this.hits.keySet().removeIf(key -> !this.stamps.containsKey(key));
			this.setDirty();
		}
	}

	public static boolean isApplying(UUID target) {
		return APPLYING.contains(target);
	}

	public static void markApplying(UUID target) {
		APPLYING.add(target);
	}

	public static void clearApplying(UUID target) {
		APPLYING.remove(target);
	}

	private static String key(UUID player, UUID target) {
		return player + "|" + target;
	}
}
