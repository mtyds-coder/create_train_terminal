package com.mtycreate.traintterminal;

import java.util.List;

/**
 * 当前世界的车次列表缓存。
 *
 * <p>服务端由 {@link TrainNumberStore} 写入，客户端由登录同步数据包写入。
 * 时刻表指令在读写 NBT、解析下标时用它做兜底解析。
 */
public final class TrainNumberCache {

	private static volatile List<String> active = List.of();

	private TrainNumberCache() {}

	public static void setActive(List<String> numbers) {
		active = List.copyOf(numbers);
	}

	public static List<String> snapshot() {
		return active;
	}

	public static String resolve(int index) {
		List<String> list = active;
		if (index < 0 || index >= list.size()) {
			return "";
		}
		return list.get(index);
	}

	public static int indexOf(String number) {
		return active.indexOf(number);
	}
}
