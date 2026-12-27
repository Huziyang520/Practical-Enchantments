// 连跳的额外跳在客户端生效后通知服务端，由服务端播放粒子与音效。

package com.practicalenchantments.network;

import com.practicalenchantments.PracticalEnchantments;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record ChainJumpPayload(boolean sound) implements CustomPacketPayload {
	public static final Type<ChainJumpPayload> TYPE =
			new Type<>(Identifier.fromNamespaceAndPath(PracticalEnchantments.MOD_ID, "chain_jump"));

	public static final StreamCodec<FriendlyByteBuf, ChainJumpPayload> STREAM_CODEC =
			CustomPacketPayload.codec((payload, buffer) -> buffer.writeBoolean(payload.sound),
					buffer -> new ChainJumpPayload(buffer.readBoolean()));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
