// 斯安威斯坦当前加速百分比：服务端每次变化后发给该玩家，客户端据此画故障线。

package com.practicalenchantments.network;

import com.practicalenchantments.PracticalEnchantments;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record SandevistanSyncPayload(int bonusPercent) implements CustomPacketPayload {
	public static final Type<SandevistanSyncPayload> TYPE =
			new Type<>(Identifier.fromNamespaceAndPath(PracticalEnchantments.MOD_ID, "sandevistan_sync"));

	public static final StreamCodec<FriendlyByteBuf, SandevistanSyncPayload> STREAM_CODEC =
			CustomPacketPayload.codec(SandevistanSyncPayload::write, SandevistanSyncPayload::read);

	private void write(FriendlyByteBuf buffer) {
		buffer.writeVarInt(this.bonusPercent);
	}

	private static SandevistanSyncPayload read(FriendlyByteBuf buffer) {
		return new SandevistanSyncPayload(buffer.readVarInt());
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
