// 索尔：手持时不被点燃、火焰伤害减免 90%、免疫落雷；主手暴击时对目标召雷，概率追加周围闪电。

package com.practicalenchantments.enchantment.weapon;

import com.huziyang520.merlinlib.api.DamageSnapshot;
import com.huziyang520.merlinlib.api.MerlinApi;
import com.practicalenchantments.PracticalEnchantments;
import com.practicalenchantments.config.Tunables;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.Enchantment;

public final class ThorEnchantment {
	public static final String ID = PracticalEnchantments.MOD_ID + ":thor";
	private static Holder<Enchantment> HOLDER;

	private ThorEnchantment() {
	}

	public static void register(HolderLookup.Provider registries) {
		HOLDER = PracticalEnchantments.resolveEnchantment(registries, ID);
	}

	public static boolean held(LivingEntity entity) {
		Holder<Enchantment> holder = HOLDER;
		if (holder == null) {
			return false;
		}
		return entity.getMainHandItem().getEnchantments().getLevel(holder) > 0
				|| entity.getOffhandItem().getEnchantments().getLevel(holder) > 0;
	}

	public static boolean wielding(LivingEntity entity) {
		Holder<Enchantment> holder = HOLDER;
		return holder != null && entity.getMainHandItem().getEnchantments().getLevel(holder) > 0;
	}

	public static float fireDamageFactor() {
		return 1.0F - Tunables.thorFireDamageReductionPercent() / 100.0F;
	}

	public static void onCriticalHit(ServerPlayer player, LivingEntity target) {
		if (!wielding(player) || !(target.level() instanceof ServerLevel level)) {
			return;
		}
		DamageSnapshot snapshot = MerlinApi.combat().lastDamage(target);
		float damage = snapshot != null && snapshot.attacker() == player ? snapshot.amount() : 0.0F;
		strike(level, player, target.blockPosition());
		boolean guaranteed = damage >= Tunables.thorGuaranteedDamage();
		if (!guaranteed && level.getRandom().nextFloat() * 100.0F >= Tunables.thorExtraChancePercent()) {
			return;
		}
		int min = Tunables.thorExtraMin();
		int max = Tunables.thorExtraMax();
		int count = max > min ? min + level.getRandom().nextInt(max - min + 1) : min;
		for (int i = 0; i < count; i++) {
			double angle = level.getRandom().nextDouble() * Math.PI * 2.0D;
			double distance = Tunables.thorExtraRadius() * Math.sqrt(level.getRandom().nextDouble());
			BlockPos pos = target.blockPosition().offset(
					Mth.floor(Math.cos(angle) * distance), 0, Mth.floor(Math.sin(angle) * distance));
			strike(level, player, pos);
		}
	}

	private static void strike(ServerLevel level, ServerPlayer player, BlockPos pos) {
		LightningBolt bolt = EntityTypes.LIGHTNING_BOLT.spawn(level, pos, EntitySpawnReason.TRIGGERED);
		if (bolt != null) {
			bolt.setCause(player);
		}
	}
}
