package com.mtycreate.traintterminal.server;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;

import com.mtycreate.traintterminal.TrainNumberStore;
import com.mtycreate.traintterminal.net.NumbersPayload;
import com.mtycreate.traintterminal.net.TerminalActionPayload;
import com.mtycreate.traintterminal.net.TrainRoute;
import com.mtycreate.traintterminal.net.TrainTerminalNetworking;
import com.simibubi.create.Create;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.schedule.Schedule;
import com.simibubi.create.content.trains.schedule.ScheduleEntry;
import com.simibubi.create.content.trains.schedule.destination.ChangeTitleInstruction;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 服务端逻辑：登录同步、定时同步交路、处理车次终端操作。
 */
public final class ServerEvents {

	private static int tickCounter;
	private static List<TrainRoute> lastRoutes = List.of();

	private ServerEvents() {}

	public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
		if (!(event.getEntity() instanceof ServerPlayer player)) {
			return;
		}
		TrainTerminalNetworking.sendNumbers(player, false);
		List<TrainRoute> routes = collectRoutes();
		lastRoutes = routes;
		TrainTerminalNetworking.sendRoutes(player, routes);
	}

	public static void onServerTick(ServerTickEvent.Post event) {
		tickCounter++;
		if (tickCounter % 20 != 0) {
			return;
		}
		MinecraftServer server = event.getServer();
		// 顺便刷新服务端车次缓存（也保证数据被加载）
		TrainNumberStore.get(server);
		List<TrainRoute> routes = collectRoutes();
		if (!routes.equals(lastRoutes)) {
			lastRoutes = routes;
			TrainTerminalNetworking.broadcastRoutes(routes);
		}
	}

	public static void handleAction(ServerPlayer player, TerminalActionPayload payload) {
		MinecraftServer server = player.server;
		TrainNumberStore store = TrainNumberStore.get(server);
		boolean changed = switch (payload.action()) {
		case TerminalActionPayload.ADD -> store.add(payload.text());
		case TerminalActionPayload.RENAME -> store.rename(payload.index(), payload.text());
		case TerminalActionPayload.DELETE -> store.remove(payload.index());
		default -> false;
		};
		if (changed) {
			TrainTerminalNetworking.broadcastNumbers(server);
		} else {
			// 操作失败时把权威列表再发一次，界面能回到一致状态
			PacketDistributor.sendToPlayer(player, new NumbersPayload(store.getNumbers(), false));
		}
	}

	/**
	 * 收集每辆列车时刻表里的车次/标题链。
	 *
	 * <p>既包括本模组的「车次」指令，也包括原生「修改名称」指令 —— 两者运行时都会
	 * 写 {@code runtime.currentTitle}，都是显示屏上的车次。
	 */
	public static List<TrainRoute> collectRoutes() {
		List<TrainRoute> routes = new ArrayList<>();
		for (Train train : Create.RAILWAYS.trains.values()) {
			if (train == null || train.runtime == null) {
				continue;
			}
			Schedule schedule = train.runtime.getSchedule();
			if (schedule == null || schedule.entries == null) {
				continue;
			}
			LinkedHashSet<String> chain = new LinkedHashSet<>();
			for (ScheduleEntry entry : schedule.entries) {
				if (entry.instruction instanceof ChangeTitleInstruction title) {
					String value = title.getScheduleTitle();
					if (value != null && !value.isBlank()) {
						chain.add(value.trim());
					}
				}
			}
			if (chain.isEmpty()) {
				continue;
			}
			String name = train.name != null ? train.name.getString() : "";
			routes.add(new TrainRoute(train.id, truncate(name, 120),
					truncate(String.join("/", chain), 240)));
		}
		routes.sort(Comparator.comparing(route -> route.id()
				.toString()));
		return routes;
	}

	private static String truncate(String value, int maxLength) {
		if (value == null) {
			return "";
		}
		return value.length() <= maxLength ? value : value.substring(0, maxLength);
	}
}
