package com.mtycreate.traintterminal.net;

import java.util.ArrayList;
import java.util.List;

import com.mtycreate.traintterminal.TrainTerminal;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * 服务端 → 客户端：所有列车的当前交路（车次链），用于 Xaero 地图提示等。
 */
public record RoutesPayload(List<TrainRoute> routes) implements CustomPacketPayload {

	public static final Type<RoutesPayload> TYPE = new Type<>(
			ResourceLocation.fromNamespaceAndPath(TrainTerminal.MODID, "routes"));

	public static final StreamCodec<RegistryFriendlyByteBuf, RoutesPayload> STREAM_CODEC = StreamCodec.of(
			(buf, payload) -> {
				buf.writeVarInt(payload.routes()
						.size());
				for (TrainRoute route : payload.routes()) {
					buf.writeUUID(route.id());
					buf.writeUtf(route.name(), 128);
					buf.writeUtf(route.chain(), 256);
				}
			},
			buf -> {
				int size = buf.readVarInt();
				List<TrainRoute> routes = new ArrayList<>(size);
				for (int i = 0; i < size; i++) {
					routes.add(new TrainRoute(buf.readUUID(), buf.readUtf(128), buf.readUtf(256)));
				}
				return new RoutesPayload(routes);
			});

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
