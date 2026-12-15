package com.mtycreate.traintterminal.net;

import java.util.List;

import com.mtycreate.traintterminal.TrainNumberStore;
import com.mtycreate.traintterminal.server.ServerEvents;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class TrainTerminalNetworking {

	private TrainTerminalNetworking() {}

	public static void register(RegisterPayloadHandlersEvent event) {
		PayloadRegistrar registrar = event.registrar("1");

		registrar.playToServer(TerminalActionPayload.TYPE, TerminalActionPayload.STREAM_CODEC,
				(payload, context) -> context.enqueueWork(() -> {
					if (context.player() instanceof ServerPlayer player) {
						ServerEvents.handleAction(player, payload);
					}
				}));

		registrar.playToClient(NumbersPayload.TYPE, NumbersPayload.STREAM_CODEC,
				(payload, context) -> context.enqueueWork(() -> {
					// 客户端专用类只在 CLIENT 环境里被解析，专用服务端不会加载到 Screen。
					if (FMLEnvironment.dist.isClient()) {
						com.mtycreate.traintterminal.client.ClientPayloadHandler.handleNumbers(payload);
					}
				}));

		registrar.playToClient(RoutesPayload.TYPE, RoutesPayload.STREAM_CODEC,
				(payload, context) -> context.enqueueWork(() -> {
					if (FMLEnvironment.dist.isClient()) {
						com.mtycreate.traintterminal.client.ClientPayloadHandler.handleRoutes(payload);
					}
				}));
	}

	public static void sendNumbers(ServerPlayer player, boolean open) {
		TrainNumberStore store = TrainNumberStore.get(player.server);
		PacketDistributor.sendToPlayer(player, new NumbersPayload(store.getNumbers(), open));
	}

	public static void broadcastNumbers(MinecraftServer server) {
		TrainNumberStore store = TrainNumberStore.get(server);
		PacketDistributor.sendToAllPlayers(new NumbersPayload(store.getNumbers(), false));
	}

	public static void sendRoutes(ServerPlayer player, List<TrainRoute> routes) {
		PacketDistributor.sendToPlayer(player, new RoutesPayload(routes));
	}

	public static void broadcastRoutes(List<TrainRoute> routes) {
		PacketDistributor.sendToAllPlayers(new RoutesPayload(routes));
	}
}
