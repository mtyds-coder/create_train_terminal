package com.mtycreate.traintterminal.net;

import com.mtycreate.traintterminal.TrainTerminal;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * 客户端 → 服务端：车次终端里的操作。
 *
 * @param action {@link #ADD} / {@link #RENAME} / {@link #DELETE}
 * @param index  对 RENAME / DELETE 有效的列表下标
 * @param text   车次文本（RENAME / ADD 使用）
 */
public record TerminalActionPayload(byte action, int index, String text) implements CustomPacketPayload {

	public static final byte ADD = 0;
	public static final byte RENAME = 1;
	public static final byte DELETE = 2;

	public static final Type<TerminalActionPayload> TYPE = new Type<>(
			ResourceLocation.fromNamespaceAndPath(TrainTerminal.MODID, "terminal_action"));

	public static final StreamCodec<RegistryFriendlyByteBuf, TerminalActionPayload> STREAM_CODEC = StreamCodec.of(
			(buf, payload) -> {
				buf.writeByte(payload.action());
				buf.writeVarInt(payload.index());
				buf.writeUtf(payload.text(), 16);
			},
			buf -> new TerminalActionPayload(buf.readByte(), buf.readVarInt(), buf.readUtf(16)));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
