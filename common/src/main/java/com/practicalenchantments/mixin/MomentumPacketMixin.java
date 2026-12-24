// 势如破竹的服务端挥击记录：实体攻击包与空挥包都用于断链。

package com.practicalenchantments.mixin;

import com.practicalenchantments.enchantment.weapon.MomentumEnchantment;
import net.minecraft.network.protocol.game.ServerboundAttackPacket;
import net.minecraft.network.protocol.game.ServerboundPunchPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class MomentumPacketMixin {
	@Shadow
	public ServerPlayer player;

	@Inject(method = "handleAttack", at = @At("HEAD"), require = 1)
	private void pe$momentumAttackStart(ServerboundAttackPacket packet, CallbackInfo info) {
		MomentumEnchantment.onAttackPacket(player);
	}

	@Inject(method = "handleAttack", at = @At("RETURN"), require = 1)
	private void pe$momentumAttackEnd(ServerboundAttackPacket packet, CallbackInfo info) {
		MomentumEnchantment.onAttackFinished(player);
	}

	@Inject(method = "handlePunch", at = @At("HEAD"), require = 1)
	private void pe$momentumPunch(ServerboundPunchPacket packet, CallbackInfo info) {
		MomentumEnchantment.onMissedSwing(player);
	}
}
