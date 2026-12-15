package com.mtycreate.traintterminal.net;

import java.util.ArrayList;
import java.util.List;

import com.mtycreate.traintterminal.TrainTerminal;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * 服务端 → 客户端：同步车次列表。
 *
 * @param numbers 当前可用的车次
 * @param open    true 时客户端顺便打开车次终端界面（右键物品）
 */
public record NumbersPayload(List<String> numbers, boolean open) implements CustomPacketPayload {

	public static final Type<NumbersPayload> TYPE = new Type<>(
			ResourceLocation.fromNamespaceAndPath(TrainTerminal.MODID, "numbers"));

	public static final StreamCodec<RegistryFriendlyByteBuf, NumbersPayload> STREAM_CODEC = StreamCodec.of(
			(buf, payload) -> {
				buf.writeVarInt(payload.numbers()
						.size());
				for (String number : payload.numbers()) {
					buf.writeUtf(number, 16);
				}
				buf.writeBoolean(payload.open());
			},
			buf -> {
				int size = buf.readVarInt();
				List<String> numbers = new ArrayList<>(size);
				for (int i = 0; i < size; i++) {
					numbers.add(buf.readUtf(16));
				}
				return new NumbersPayload(numbers, buf.readBoolean());
			});

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
