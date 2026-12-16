// 孤立：被带孤立附魔的武器命中的首领僵尸不触发僵尸增援。

package com.practicalenchantments.mixin;

import com.practicalenchantments.enchantment.weapon.IsolationEnchantment;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.monster.zombie.Zombie;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Zombie.class)
public abstract class IsolationZombieMixin {
	@Redirect(method = "hurtServer", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/util/RandomSource;nextFloat()F"), require = 1)
	private float practicalenchantments$isolateReinforcements(RandomSource random, ServerLevel level,
			DamageSource source, float damage) {
		if (IsolationEnchantment.blocksReinforcement((Zombie) (Object) this)) {
			return 1.0F;
		}
		return random.nextFloat();
	}
}
