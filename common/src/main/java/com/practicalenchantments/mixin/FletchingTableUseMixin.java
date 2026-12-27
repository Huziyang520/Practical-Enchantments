// 制箭台右键打开三格原料界面，沿用原版方块交互链。

package com.practicalenchantments.mixin;

import com.practicalenchantments.content.FletchingMenu;
import com.practicalenchantments.content.PeMenus;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.InteractionHand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class FletchingTableUseMixin {
	@Inject(method = "useWithoutItem", at = @At("HEAD"), cancellable = true, require = 1)
	private void pe$fletchingEmptyHand(Level level, Player player, BlockHitResult hit,
			CallbackInfoReturnable<InteractionResult> callback) {
		if (pe$open(level, player, hit)) {
			callback.setReturnValue(InteractionResult.SUCCESS);
		}
	}

	@Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true, require = 1)
	private void pe$fletchingWithItem(ItemStack stack, Level level, Player player, InteractionHand hand,
			BlockHitResult hit, CallbackInfoReturnable<InteractionResult> callback) {
		if (!player.isSecondaryUseActive() && pe$open(level, player, hit)) {
			callback.setReturnValue(InteractionResult.SUCCESS);
		}
	}

	private boolean pe$open(Level level, Player player, BlockHitResult hit) {
		if (((BlockState) (Object) this).getBlock() != Blocks.FLETCHING_TABLE || PeMenus.fletching() == null) {
			return false;
		}
		if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
			serverPlayer.openMenu(new SimpleMenuProvider(
					(containerId, inventory, menuPlayer) -> new FletchingMenu(containerId, inventory,
							ContainerLevelAccess.create(level, hit.getBlockPos())),
					Component.translatable("container.practical_enchantments.fletching_table")));
		}
		return true;
	}
}
