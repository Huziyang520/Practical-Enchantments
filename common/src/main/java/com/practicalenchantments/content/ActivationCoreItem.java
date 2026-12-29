// 活化核心：可喂给已驯服的狼，提升生命上限并回血。

package com.practicalenchantments.content;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class ActivationCoreItem extends Item {
	private static final double HEALTH_BONUS = 20.0D;
	private static final double MAX_HEALTH_CAP = 100.0D;

	public ActivationCoreItem(Properties properties) {
		super(properties);
	}

	public InteractionResult feedWolf(ItemStack stack, Player player, Wolf wolf, InteractionHand hand) {
		if (!wolf.isTame()) {
			return InteractionResult.PASS;
		}
		AttributeInstance maxHealth = wolf.getAttribute(Attributes.MAX_HEALTH);
		if (maxHealth == null || maxHealth.getBaseValue() >= MAX_HEALTH_CAP) {
			return InteractionResult.PASS;
		}
		if (player.level().isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		double next = Math.min(MAX_HEALTH_CAP, maxHealth.getBaseValue() + HEALTH_BONUS);
		maxHealth.setBaseValue(next);
		wolf.heal((float) HEALTH_BONUS);
		stack.consume(1, player);
		if (wolf.level() instanceof ServerLevel serverLevel) {
			serverLevel.sendParticles(ParticleTypes.HEART, wolf.getX(), wolf.getY() + wolf.getBbHeight() + 0.1D,
					wolf.getZ(), 6, 0.3D, 0.2D, 0.3D, 0.0D);
		}
		wolf.level().playSound(null, wolf.blockPosition(), SoundEvents.GENERIC_EAT.value(), SoundSource.NEUTRAL, 1.0F, 1.0F);
		return InteractionResult.SUCCESS;
	}
}