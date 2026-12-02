// 审判之眼客户端：只在本机给范围内的生物打白色发光描边，不写服务端实体数据。

package com.practicalenchantments.client;

import com.practicalenchantments.PracticalEnchantments;
import com.practicalenchantments.config.Tunables;
import com.practicalenchantments.content.AmuletSupport;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class EyeOfJudgmentClient {
	private static final String ID = PracticalEnchantments.MOD_ID + ":eye_of_judgment";
	private static final Map<UUID, Entity> TRACKED = new HashMap<>();
	private static ClientLevel lastLevel;
	private static int counter;

	private EyeOfJudgmentClient() {
	}

	public static void tick() {
		Minecraft minecraft = Minecraft.getInstance();
		Player player = minecraft.player;
		ClientLevel level = minecraft.level;
		if (player == null || level == null) {
			return;
		}
		if (level != lastLevel) {
			clearAll();
			lastLevel = level;
		}
		counter++;
		if (counter % Math.max(1, Tunables.eyeOfJudgmentScanIntervalTicks()) == 0) {
			rescan(player, level);
		}
	}

	private static void rescan(Player player, ClientLevel level) {
		int enchantLevel = AmuletSupport.wornLevel(player, ID);
		if (enchantLevel <= 0) {
			clearAll();
			return;
		}
		int radius = Tunables.eyeOfJudgmentRadius(enchantLevel);
		List<LivingEntity> found = new ArrayList<>(level.getEntitiesOfClass(LivingEntity.class,
				player.getBoundingBox().inflate(radius),
				entity -> entity != player && entity.isAlive()
						&& entity.distanceToSqr(player) <= (double) radius * radius));
		if (found.size() > Tunables.eyeOfJudgmentMaxTargets()) {
			found = found.subList(0, Tunables.eyeOfJudgmentMaxTargets());
		}
		Map<UUID, Entity> keep = new HashMap<>();
		for (LivingEntity entity : found) {
			keep.put(entity.getUUID(), entity);
		}
		TRACKED.clear();
		TRACKED.putAll(keep);
	}

	public static boolean shouldOutline(Entity entity) {
		return entity != null && TRACKED.containsKey(entity.getUUID());
	}

	public static void clearAll() {
		TRACKED.clear();
	}
}
