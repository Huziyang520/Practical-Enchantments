// 朋友的酒：玩家拾起另一名玩家扔出的眩惑药水时，给投出者发进度。

package com.practicalenchantments.mixin;

import com.practicalenchantments.PracticalEnchantments;
import com.practicalenchantments.advancement.PeAdvancementTriggers;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public class FriendsWinePickupMixin {
	@Inject(method = "onItemPickup", at = @At("TAIL"))
	private void pe$friendsWine(ItemEntity item, CallbackInfo info) {
		ServerPlayer picker = (ServerPlayer) (Object) this;
		if (!(item.level() instanceof net.minecraft.server.level.ServerLevel)) {
			return;
		}
		Entity owner = item.getOwner();
		if (!(owner instanceof ServerPlayer giver) || giver.getUUID().equals(picker.getUUID())) {
			return;
		}
		if (isDizzinessPotion(item.getItem())) {
			PeAdvancementTriggers.friendsWine(giver);
		}
	}

	private static boolean isDizzinessPotion(ItemStack stack) {
		if (stack == null || stack.isEmpty()) {
			return false;
		}
		if (!stack.is(Items.POTION) && !stack.is(Items.SPLASH_POTION) && !stack.is(Items.LINGERING_POTION)) {
			return false;
		}
		PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
		if (contents == null) {
			return false;
		}
		return contents.potion()
				.flatMap(holder -> holder.unwrapKey().map(key -> key.identifier()))
				.map(FriendsWinePickupMixin::isDizziness)
				.orElse(false);
	}

	private static boolean isDizziness(Identifier id) {
		return id.getNamespace().equals(PracticalEnchantments.MOD_ID)
				&& (id.getPath().equals("dizziness") || id.getPath().equals("long_dizziness"));
	}
}
