// 盾上的刺棘：只有举着这面盾受击才反伤，反伤数值与耐久消耗对齐原版。

package com.practicalenchantments.mixin;

import com.huziyang520.merlinlib.api.MerlinApi;
import com.practicalenchantments.config.VanillaTweaks;
import com.practicalenchantments.support.EnchantmentLevels;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class ShieldThornsMixin {
	@Inject(method = "hurt", at = @At("HEAD"), require = 1)
	private void practicalenchantments$shieldThorns(DamageSource source, float amount,
			CallbackInfoReturnable<Boolean> cir) {
		if (!VanillaTweaks.thornsShield()) {
			return;
		}
		LivingEntity self = (LivingEntity) (Object) this;
		if (source.is(DamageTypes.THORNS)) {
			return;
		}
		// 只算攻击：近战由攻击者本体造成，远程由弹射物造成；环境伤害没有直击实体。
		Entity direct = source.getDirectEntity();
		if (!(direct instanceof LivingEntity) && !(direct instanceof Projectile)) {
			return;
		}
		if (!(source.getEntity() instanceof LivingEntity attacker) || attacker == self) {
			return;
		}
		// 1.20.1 没有 getItemBlockingWith：举盾时才取用中的物品。
		if (!self.isBlocking()) {
			return;
		}
		ItemStack blocking = self.getUseItem();
		if (!(blocking.getItem() instanceof ShieldItem)) {
			return;
		}
		int thornsLevel = EnchantmentLevels.ofFull(blocking, "minecraft:thorns");
		if (thornsLevel <= 0 || self.getRandom().nextFloat() >= 0.15F * thornsLevel) {
			return;
		}
		float reflected = 1.0F + self.getRandom().nextInt(5);
		MerlinApi.combat().clearInvulnerability(attacker);
		attacker.hurt(self.damageSources().thorns(self), reflected);
		EquipmentSlot slot = self.getUsedItemHand() == net.minecraft.world.InteractionHand.MAIN_HAND
				? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
		blocking.hurtAndBreak(2, self, worn -> worn.broadcastBreakEvent(slot));
	}
}
