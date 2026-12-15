package com.mtycreate.traintterminal.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.mtycreate.traintterminal.TrainNumberCache;
import com.mtycreate.traintterminal.net.TrainRoute;

/**
 * 客户端缓存：服务端同步过来的车次列表与列车交路。
 */
public final class ClientTrainData {

	private static volatile List<String> numbers = List.of();
	private static volatile Map<UUID, TrainRoute> routes = Map.of();

	private ClientTrainData() {}

	public static void setNumbers(List<String> list) {
		numbers = List.copyOf(list);
		TrainNumberCache.setActive(numbers);
	}

	public static List<String> numbers() {
		return numbers;
	}

	public static void setRoutes(List<TrainRoute> list) {
		Map<UUID, TrainRoute> map = new HashMap<>();
		for (TrainRoute route : list) {
			map.put(route.id(), route);
		}
		routes = Map.copyOf(map);
	}

	public static List<TrainRoute> routes() {
		return new ArrayList<>(routes.values());
	}

	public static String routeOf(UUID id) {
		TrainRoute route = routes.get(id);
		return route == null ? null : route.chain();
	}
}
