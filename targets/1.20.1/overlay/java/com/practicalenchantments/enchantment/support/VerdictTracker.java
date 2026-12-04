// 裁决命中计数：同一玩家对同一目标累计，换目标或死亡后清零。

package com.practicalenchantments.enchantment.support;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

public final class VerdictTracker extends SavedData {
	private static final int MAX_ENTRIES = 10_000;
	private static final long EXPIRE_MILLIS = 30L * 24L * 60L * 60L * 1000L;
	private static final Set<UUID> APPLYING = ConcurrentHashMap.newKeySet();
	private static final String DATA_NAME = "practical_enchantments_verdict_hits";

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
		return level.getDataStorage().computeIfAbsent(VerdictTracker::load, VerdictTracker::new, DATA_NAME);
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

	@Override
	public CompoundTag save(CompoundTag tag) {
		CompoundTag hitTag = new CompoundTag();
		this.hits.forEach(hitTag::putInt);
		CompoundTag stampTag = new CompoundTag();
		this.stamps.forEach(stampTag::putLong);
		tag.put("hits", hitTag);
		tag.put("stamps", stampTag);
		return tag;
	}

	private static VerdictTracker load(CompoundTag tag) {
		Map<String, Integer> hits = new HashMap<>();
		CompoundTag hitTag = tag.getCompound("hits");
		for (String key : hitTag.getAllKeys()) {
			hits.put(key, hitTag.getInt(key));
		}
		Map<String, Long> stamps = new HashMap<>();
		CompoundTag stampTag = tag.getCompound("stamps");
		for (String key : stampTag.getAllKeys()) {
			stamps.put(key, stampTag.getLong(key));
		}
		return new VerdictTracker(hits, stamps);
	}
}
