// 飞行判断

package com.practicalenchantments.advancement;

import com.huziyang520.merlinlib.event.GlobalEvents;
import com.huziyang520.merlinlib.event.LivingEntityTickEvent;
import net.minecraft.server.level.ServerPlayer;

public final class PeFlightWatcher {
	private PeFlightWatcher() {
	}

	public static void register() {
		GlobalEvents.enableLivingEntityTick();
		GlobalEvents.LIVING_ENTITY_TICK.register(PeFlightWatcher::onTick);
	}

	private static void onTick(LivingEntityTickEvent event) {
		if (!(event.entity() instanceof ServerPlayer player)) {
			return;
		}

		if (player.isCreative() || player.isSpectator()) {
			return;
		}
		if (player.getAbilities().flying) {
			PeAdvancementTriggers.survivalFlight(player);
		}
	}
}
