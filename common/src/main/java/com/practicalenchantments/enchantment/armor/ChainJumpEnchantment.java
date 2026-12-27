// 连跳：靴子附魔，额外跳由客户端施加，这里只按服务端权威等级播放粒子与音效。

package com.practicalenchantments.enchantment.armor;

import com.practicalenchantments.support.EnchantmentLevels;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;

public final class ChainJumpEnchantment {
	public static final String ID = "practical_enchantments:chain_jump";

	private ChainJumpEnchantment() {
	}

	public static int level(Player player) {
		return EnchantmentLevels.ofFull(player.getItemBySlot(EquipmentSlot.FEET), ID);
	}

	public static void onExtraJump(ServerPlayer player, boolean sound) {
		int level = level(player);
		if (level <= 0) {
			return;
		}
		ServerLevel world = player.level();
		double x = player.getX();
		double y = player.getY() + 0.05D;
		double z = player.getZ();
		world.sendParticles(ParticleTypes.CLOUD, x, y, z, 8 + level * 4, 0.3D, 0.05D, 0.3D, 0.02D);
		world.sendParticles(ParticleTypes.END_ROD, x, y + 0.1D, z, 4 + level * 2, 0.25D, 0.1D, 0.25D, 0.02D);
		if (sound) {
			world.playSound(null, x, y, z, SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 1.0F, 1.0F);
		}
	}
}
