// 斯安威斯坦：胸甲附魔，步行与疾跑加速、走上一格高；疾跑越久越快，过载掉血，到顶死亡。

package com.practicalenchantments.enchantment.armor;

import com.huziyang520.merlinlib.api.MerlinApi;
import com.huziyang520.merlinlib.event.EnchantmentEventRegistrar;
import com.huziyang520.merlinlib.event.GlobalEvents;
import com.huziyang520.merlinlib.event.LivingEntityTickEvent;
import com.practicalenchantments.PracticalEnchantments;
import com.practicalenchantments.advancement.PeAdvancementTriggers;
import com.practicalenchantments.config.Tunables;
import com.practicalenchantments.content.AmuletSupport;
import com.practicalenchantments.content.SandevistanSound;
import com.practicalenchantments.content.SuperArmorContent;
import com.practicalenchantments.network.SandevistanSyncSender;
import com.practicalenchantments.support.EnchantmentLevels;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

public final class SandevistanEnchantment {
	public static final String ID = PracticalEnchantments.MOD_ID + ":sandevistan";
	private static final Identifier WALK_MODIFIER = id("sandevistan_walk_speed");
	private static final Identifier SPRINT_MODIFIER = id("sandevistan_sprint_speed");
	private static final Identifier STEP_MODIFIER = id("sandevistan_step_height");
	private static final Identifier DAMAGE_TYPE = id("sandevistan");
	private static final int TICKS_PER_SECOND = 20;
	private static final Map<UUID, State> STATES = new ConcurrentHashMap<>();
	private static Holder<Enchantment> HOLDER;

	private SandevistanEnchantment() {
	}

	public static void registerCallbacks(EnchantmentEventRegistrar registrar, HolderLookup.Provider registries) {
		HOLDER = PracticalEnchantments.resolveEnchantment(registries, ID);
		GlobalEvents.enableLivingEntityTick();
		GlobalEvents.LIVING_ENTITY_TICK.register(SandevistanEnchantment::onLivingTick);
	}

	private static void onLivingTick(LivingEntityTickEvent event) {
		if (!(event.entity() instanceof ServerPlayer player)) {
			return;
		}
		if (player.isDeadOrDying()) {
			clear(player);
			return;
		}
		if (!worn(player)) {
			clear(player);
			return;
		}
		ServerLevel level = event.level();
		State state = STATES.computeIfAbsent(player.getUUID(), key -> new State());
		if (!player.isSprinting()) {
			SuperArmorContent.remove(player);
			state.resetSprint();
			sync(player, state, 0);
			clearStepHeight(player);
			if (!state.walkApplied) {
				applyWalkSpeed(player);
				state.walkApplied = true;
			}
			return;
		}
		applyStepHeight(player);
		SuperArmorContent.apply(player);
		if (state.sprintTicks == 0) {
			state.bonusPercent = Tunables.sandevistanSprintSpeedPercent();
			state.nextRampTicks = Tunables.sandevistanRampIntervalTicks();
			PracticalEnchantments.info("[Sandevistan] sprint starts at {}% ({})",
					state.bonusPercent, player.getName().getString());
			level.playSound(null, player.getX(), player.getY() + 0.6D, player.getZ(),
					SandevistanSound.start(), SoundSource.PLAYERS, 1.0F, 1.0F);
			sync(player, state, state.bonusPercent);
		}
		state.sprintTicks++;
		state.nextRampTicks--;
		if (state.nextRampTicks <= 0) {
			int before = state.bonusPercent;
			if (before < Tunables.sandevistanOverloadThresholdPercent()) {
				state.bonusPercent += Tunables.sandevistanRampPercent();
			} else {
				state.bonusPercent += Tunables.sandevistanOverloadRampPercent();
			}
			state.nextRampTicks = state.bonusPercent >= Tunables.sandevistanOverloadThresholdPercent()
					? Tunables.sandevistanOverloadIntervalTicks()
					: Tunables.sandevistanRampIntervalTicks();
			PracticalEnchantments.info("[Sandevistan] sprint bonus {}% -> {}% ({})",
					before, state.bonusPercent, player.getName().getString());
			PeAdvancementTriggers.sandevistanBonus(player, state.bonusPercent);
			sync(player, state, state.bonusPercent);
		}
		if (state.bonusPercent >= Tunables.sandevistanDeathThresholdPercent()) {
			sync(player, state, 0);
			STATES.remove(player.getUUID());
			removeSpeedModifiers(player);
			clearStepHeight(player);
			PracticalEnchantments.info("[Sandevistan] death at {}% ({})",
					state.bonusPercent, player.getName().getString());
			kill(player, level);
			return;
		}
		if (state.appliedSprintPercent != state.bonusPercent) {
			applySprintSpeed(player, state.bonusPercent);
			state.appliedSprintPercent = state.bonusPercent;
			state.walkApplied = false;
		}
		if (state.bonusPercent >= Tunables.sandevistanOverloadThresholdPercent()) {
			state.damageTicks++;
			if (state.damageTicks % TICKS_PER_SECOND == 0) {
				PracticalEnchantments.info("[Sandevistan] overload: {} damage/tick at {}% ({})",
						Tunables.sandevistanDamagePerTick(), state.bonusPercent, player.getName().getString());
			}
			overloadDamage(player, level);
		}
		updateDurability(player);
	}

	private static boolean worn(ServerPlayer player) {
		if (HOLDER != null && AmuletSupport.wornLevel(player, HOLDER) > 0) {
			return true;
		}
		return AmuletSupport.wornLevel(player, ID) > 0;
	}

	private static void kill(ServerPlayer player, ServerLevel level) {
		MerlinApi.combat().clearInvulnerability(player);
		player.hurtServer(level, source(level), player.getMaxHealth() + 1000.0F);
	}

	private static void overloadDamage(ServerPlayer player, ServerLevel level) {
		float amount = (float) Tunables.sandevistanDamagePerTick();
		if (amount <= 0.0F || player.isDeadOrDying()) {
			return;
		}
		MerlinApi.combat().clearInvulnerability(player);
		player.hurtServer(level, source(level), amount);
	}

	private static DamageSource source(ServerLevel level) {
		Holder<DamageType> type = level.registryAccess()
				.lookupOrThrow(Registries.DAMAGE_TYPE)
				.getOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, DAMAGE_TYPE));
		return new DamageSource(type);
	}

	private static void applyWalkSpeed(ServerPlayer player) {
		AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
		if (speed == null) {
			return;
		}
		speed.removeModifier(SPRINT_MODIFIER);
		speed.addOrUpdateTransientModifier(new AttributeModifier(WALK_MODIFIER,
				Tunables.sandevistanWalkSpeedPercent() / 100.0D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
	}

	private static void applySprintSpeed(ServerPlayer player, int bonusPercent) {
		AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
		if (speed == null) {
			return;
		}
		speed.removeModifier(WALK_MODIFIER);
		speed.addOrUpdateTransientModifier(new AttributeModifier(SPRINT_MODIFIER,
				bonusPercent / 100.0D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
	}

	private static void applyStepHeight(ServerPlayer player) {
		AttributeInstance step = player.getAttribute(Attributes.STEP_HEIGHT);
		if (step == null) {
			return;
		}
		double amount = Math.max(0.0D, Tunables.sandevistanStepHeight() - step.getBaseValue());
		step.addOrUpdateTransientModifier(new AttributeModifier(STEP_MODIFIER, amount,
				AttributeModifier.Operation.ADD_VALUE));
	}

	private static void updateDurability(ServerPlayer player) {
		int chance = Tunables.sandevistanSprintDurabilityChancePercent();
		if (chance <= 0 || !player.onGround() || player.getRandom().nextInt(100) >= chance) {
			return;
		}
		for (EquipmentSlot slot : EquipmentSlot.values()) {
			ItemStack stack = player.getItemBySlot(slot);
			if (EnchantmentLevels.of(stack, "sandevistan") > 0) {
				stack.hurtAndBreak(1, player, slot);
				return;
			}
		}
	}

	private static void clear(ServerPlayer player) {
		SuperArmorContent.remove(player);
		State state = STATES.remove(player.getUUID());
		if (state != null) {
			sync(player, state, 0);
		}
		removeSpeedModifiers(player);
		clearStepHeight(player);
	}

	private static void sync(ServerPlayer player, State state, int bonusPercent) {
		if (state.syncedBonus == bonusPercent) {
			return;
		}
		state.syncedBonus = bonusPercent;
		SandevistanSyncSender.send(player, bonusPercent);
	}

	private static void clearStepHeight(ServerPlayer player) {
		AttributeInstance step = player.getAttribute(Attributes.STEP_HEIGHT);
		if (step != null) {
			step.removeModifier(STEP_MODIFIER);
		}
	}

	private static void removeSpeedModifiers(ServerPlayer player) {
		AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
		if (speed != null) {
			speed.removeModifier(WALK_MODIFIER);
			speed.removeModifier(SPRINT_MODIFIER);
		}
	}

	private static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(PracticalEnchantments.MOD_ID, path);
	}

	private static final class State {
		private int sprintTicks;
		private int bonusPercent;
		private int nextRampTicks;
		private int damageTicks;
		private int appliedSprintPercent = Integer.MIN_VALUE;
		private int syncedBonus;
		private boolean walkApplied;

		private void resetSprint() {
			this.sprintTicks = 0;
			this.bonusPercent = Tunables.sandevistanSprintSpeedPercent();
			this.nextRampTicks = 0;
			this.damageTicks = 0;
			this.appliedSprintPercent = Integer.MIN_VALUE;
		}
	}
}
