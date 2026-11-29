// 生存/冒险模式下真的飞起来就记「允许起飞」，不区分飞行来自哪个模组或哪件装备。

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
		// 创造/旁观本身就能飞，不算；其余情况只要是「创造式飞行」状态即在飞。
		if (player.isCreative() || player.isSpectator()) {
			return;
		}
		if (player.getAbilities().flying) {
			PeAdvancementTriggers.survivalFlight(player);
		}
	}
}
