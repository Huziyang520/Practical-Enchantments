// 照明附魔的动态光源：在玩家所在格放置临时的隐形光源方块，并负责回收。

package com.practicalenchantments.content;

import com.huziyang520.merlinlib.api.MerlinApi;
import com.practicalenchantments.config.Tunables;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

public final class IlluminationLight {
	private static final String ID = "practical_enchantments:illumination";
	private static final Map<UUID, Lit> LIT = new HashMap<>();

	private record Lit(ServerLevel level, BlockPos pos, boolean water) {
	}

	private IlluminationLight() {
	}

	public static void tickLevel(ServerLevel level) {
		Iterator<Map.Entry<UUID, Lit>> iterator = LIT.entrySet().iterator();
		while (iterator.hasNext()) {
			Map.Entry<UUID, Lit> entry = iterator.next();
			Lit lit = entry.getValue();
			ServerPlayer online = level.getServer().getPlayerList().getPlayer(entry.getKey());
			if (lit.level() == level && (online == null || online.level() != level)) {
				iterator.remove();
				release(lit);
			}
		}
		for (ServerPlayer player : level.players()) {
			tickPlayer(player);
		}
	}

	private static void tickPlayer(ServerPlayer player) {
		ServerLevel level = player.level() instanceof ServerLevel serverLevel ? serverLevel : null;
		if (level == null) {
			return;
		}
		Lit old = LIT.get(player.getUUID());
		BlockPos desired = player.isAlive() && wantsLight(player) ? findHost(level, player) : null;
		if (desired != null && old != null && old.level() == level && old.pos().equals(desired)) {
			return;
		}
		if (old != null) {
			LIT.remove(player.getUUID());
			if (old.level() == level && old.pos().equals(desired)) {
				return;
			}
			release(old);
		}
		if (desired == null) {
			return;
		}
		BlockState state = level.getBlockState(desired);
		if (state.is(Blocks.LIGHT)) {
			return;
		}
		boolean water = state.getBlock() == Blocks.WATER;
		BlockState light = Blocks.LIGHT.defaultBlockState()
				.setValue(LightBlock.LEVEL, Math.clamp(Tunables.illuminationLightLevel(), 1, LightBlock.MAX_LEVEL))
				.setValue(LightBlock.WATERLOGGED, water);
		if (level.setBlock(desired, light, Block.UPDATE_ALL)) {
			LIT.put(player.getUUID(), new Lit(level, desired.immutable(), water));
		}
	}

	private static boolean wantsLight(Player player) {
		if (AmuletSupport.wornLevel(player, ID) > 0) {
			return true;
		}
		ItemStack main = player.getMainHandItem();
		return !main.isEmpty() && AmuletSupport.isAmulet(main)
				&& com.practicalenchantments.support.EnchantmentLevels.ofFull(main, ID) > 0;
	}

	private static BlockPos findHost(ServerLevel level, Player player) {
		BlockPos eye = BlockPos.containing(player.getX(), player.getEyeY(), player.getZ());
		if (canHost(level, eye)) {
			return eye;
		}
		BlockPos feet = player.blockPosition();
		return canHost(level, feet) ? feet : null;
	}

	private static boolean canHost(ServerLevel level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		if (state.isAir() || state.is(Blocks.LIGHT)) {
			return true;
		}
		return state.getBlock() == Blocks.WATER && state.getFluidState().is(Fluids.WATER);
	}

	private static void release(Lit lit) {
		for (Lit other : LIT.values()) {
			if (other.level() == lit.level() && other.pos().equals(lit.pos())) {
				return;
			}
		}
		BlockState state = lit.level().getBlockState(lit.pos());
		if (state.is(Blocks.LIGHT)) {
			lit.level().setBlock(lit.pos(),
					lit.water() ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState(),
					Block.UPDATE_ALL);
		}
	}

	public static void clearAll() {
		java.util.List<Lit> placed = new java.util.ArrayList<>(LIT.values());
		LIT.clear();
		for (Lit lit : placed) {
			release(lit);
		}
	}
}
