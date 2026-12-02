// 慌乱 / 眩惑的 id 与查询入口；效果与药水分别由两个 Content 类注册。

package com.practicalenchantments.content;

import com.practicalenchantments.PracticalEnchantments;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;

public final class PeEffects {
	public static final ResourceLocation PANIC = id("panic");
	public static final ResourceLocation DIZZINESS = id("dizziness");
	public static final ResourceLocation PANIC_POTION = id("panic");
	public static final ResourceLocation LONG_PANIC_POTION = id("long_panic");
	public static final ResourceLocation DIZZINESS_POTION = id("dizziness");
	public static final ResourceLocation LONG_DIZZINESS_POTION = id("long_dizziness");

	private PeEffects() {
	}

	public static boolean hasPanic(LivingEntity entity) {
		return has(entity, PANIC);
	}

	public static boolean hasDizziness(LivingEntity entity) {
		return has(entity, DIZZINESS);
	}

	public static boolean has(LivingEntity entity, ResourceLocation effectId) {
		if (entity == null) {
			return false;
		}
		return BuiltInRegistries.MOB_EFFECT.getHolder(effectId)
				.map(holder -> entity.hasEffect((Holder<MobEffect>) holder))
				.orElse(false);
	}

	private static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(PracticalEnchantments.MOD_ID, path);
	}
}
