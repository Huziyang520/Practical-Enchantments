// 斯安威斯坦：胸甲附魔，步行与疾跑加速、走上一格高；疾跑越久越快，过载掉血，到顶死亡。

package com.practicalenchantments.enchantment.armor;

import com.huziyang520.merlinlib.api.MerlinApi;
import com.huziyang520.merlinlib.event.EnchantmentEventRegistrar;
import com.huziyang520.merlinlib.event.GlobalEvents;
import com.huziyang520.merlinlib.event.LivingEntityTickEvent;
import com.practicalenchantments.PracticalEnchantments;
import com.practicalenchantments.config.Tunables;
import com.practicalenchantments.content.AmuletSupport;
import com.practicalenchantments.support.EnchantmentLevels;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
	private static final int AFTERIMAGE_COLOR = 0xFFC84D;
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
			state.resetSprint();
			clearStepHeight(player);
			if (!state.walkApplied) {
				applyWalkSpeed(player);
				state.walkApplied = true;
			}
			updateAfterimage(player, level, state);
			return;
		}
		applyStepHeight(player);
		if (state.sprintTicks == 0) {
			state.bonusPercent = Tunables.sandevistanSprintSpeedPercent();
			PracticalEnchantments.info("[Sandevistan] sprint starts at {}% ({})",
					state.bonusPercent, player.getName().getString());
		}
		state.sprintTicks++;
		if (state.sprintTicks % Tunables.sandevistanRampIntervalTicks() == 0) {
			int before = state.bonusPercent;
			if (state.bonusPercent < Tunables.sandevistanOverloadThresholdPercent()) {
				state.bonusPercent += Tunables.sandevistanRampPercent();
			} else {
				state.bonusPercent += Tunables.sandevistanOverloadRampPercent();
			}
			PracticalEnchantments.info("[Sandevistan] sprint bonus {}% -> {}% ({})",
					before, state.bonusPercent, player.getName().getString());
		}
		if (state.bonusPercent >= Tunables.sandevistanDeathThresholdPercent()) {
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
				overloadDamage(player, level);
			}
		}
		updateDurability(player);
		updateAfterimage(player, level, state);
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
		float amount = (float) Tunables.sandevistanDamagePerSecond();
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

	private static void updateAfterimage(ServerPlayer player, ServerLevel level, State state) {
		if (!state.hasLast) {
			state.remember(player);
			return;
		}
		double dx = player.getX() - state.lastX;
		double dz = player.getZ() - state.lastZ;
		boolean moving = dx * dx + dz * dz > 1.0E-4D;
		state.afterimageTicks++;
		if (moving && state.afterimageTicks % Tunables.sandevistanAfterimageIntervalTicks() == 0) {
			level.sendParticles(new DustParticleOptions(AFTERIMAGE_COLOR, 1.2F),
					state.lastX, state.lastY + 1.0D, state.lastZ, 1, 0.0D, 0.0D, 0.0D, 0.0D);
		}
		state.remember(player);
	}

	private static void clear(ServerPlayer player) {
		STATES.remove(player.getUUID());
		removeSpeedModifiers(player);
		clearStepHeight(player);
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
		private int damageTicks;
		private int afterimageTicks;
		private int appliedSprintPercent = Integer.MIN_VALUE;
		private boolean walkApplied;
		private double lastX;
		private double lastY;
		private double lastZ;
		private boolean hasLast;

		private void resetSprint() {
			this.sprintTicks = 0;
			this.bonusPercent = Tunables.sandevistanSprintSpeedPercent();
			this.damageTicks = 0;
			this.appliedSprintPercent = Integer.MIN_VALUE;
		}

		private void remember(ServerPlayer player) {
			this.lastX = player.getX();
			this.lastY = player.getY();
			this.lastZ = player.getZ();
			this.hasLast = true;
		}
	}
}
