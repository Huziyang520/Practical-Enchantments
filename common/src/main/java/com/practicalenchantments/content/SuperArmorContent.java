// 霸体：斯安威斯坦疾跑期间的状态效果；只注册效果本体，不做药水与配方。

package com.practicalenchantments.content;

import com.huziyang520.merlinlib.api.MerlinApi;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

public final class SuperArmorContent {
	private static boolean registered;
	private static Holder<MobEffect> holder;

	private SuperArmorContent() {
	}

	public static void register() {
		if (registered) {
			return;
		}
		registered = true;
		MerlinApi.effects().register(PeEffects.SUPER_ARMOR)
				.category(MobEffectCategory.BENEFICIAL)
				.color(0xC97B3C)
				.submit();
		holder = lookup();
	}

	public static boolean active(LivingEntity entity) {
		return PeEffects.hasSuperArmor(entity);
	}

	/** 疾跑期间挂上霸体，时长无限（一直生效到停跑时被 remove）；已在身上就不重复发效果包。 */
	public static void apply(ServerPlayer player) {
		Holder<MobEffect> effect = holder();
		if (effect == null || player.hasEffect(effect)) {
			return;
		}
		player.addEffect(new MobEffectInstance(effect, MobEffectInstance.INFINITE_DURATION, 0, false, true, true));
	}

	public static void remove(ServerPlayer player) {
		Holder<MobEffect> effect = holder();
		if (effect != null && player.hasEffect(effect)) {
			player.removeEffect(effect);
		}
	}

	private static Holder<MobEffect> holder() {
		if (holder == null) {
			holder = lookup();
		}
		return holder;
	}

	private static Holder<MobEffect> lookup() {
		return BuiltInRegistries.MOB_EFFECT.get(PeEffects.SUPER_ARMOR).orElse(null);
	}
}
