package com.mtycreate.traintterminal;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * 世界级的车次库，存在主世界的数据文件里。
 */
public class TrainNumberStore extends SavedData {

	public static final int MAX_NUMBERS = 64;
	private static final String DATA_NAME = "train_terminal_numbers";

	private final List<String> numbers = new ArrayList<>();

	public static final SavedData.Factory<TrainNumberStore> FACTORY = new SavedData.Factory<>(
			TrainNumberStore::new, TrainNumberStore::load);

	/** 取（或加载）主世界车次库，同时刷新服务端缓存。 */
	public static TrainNumberStore get(MinecraftServer server) {
		TrainNumberStore store = server.overworld()
				.getDataStorage()
				.computeIfAbsent(FACTORY, DATA_NAME);
		TrainNumberCache.setActive(store.getNumbers());
		return store;
	}

	public static TrainNumberStore load(CompoundTag tag, HolderLookup.Provider registries) {
		TrainNumberStore store = new TrainNumberStore();
		ListTag list = tag.getList("Numbers", Tag.TAG_STRING);
		for (int i = 0; i < list.size(); i++) {
			String number = TrainNumberRules.normalize(list.getString(i));
			if (TrainNumberRules.isValid(number) && !store.numbers.contains(number)
					&& store.numbers.size() < MAX_NUMBERS) {
				store.numbers.add(number);
			}
		}
		return store;
	}

	@Override
	public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
		ListTag list = new ListTag();
		for (String number : numbers) {
			list.add(StringTag.valueOf(number));
		}
		tag.put("Numbers", list);
		return tag;
	}

	public List<String> getNumbers() {
		return List.copyOf(numbers);
	}

	public boolean add(String raw) {
		String number = TrainNumberRules.normalize(raw);
		if (!TrainNumberRules.isValid(number) || numbers.contains(number) || numbers.size() >= MAX_NUMBERS) {
			return false;
		}
		numbers.add(number);
		TrainNumberCache.setActive(getNumbers());
		setDirty();
		return true;
	}

	public boolean rename(int index, String raw) {
		String number = TrainNumberRules.normalize(raw);
		if (index < 0 || index >= numbers.size() || !TrainNumberRules.isValid(number) || numbers.contains(number)) {
			return false;
		}
		numbers.set(index, number);
		TrainNumberCache.setActive(getNumbers());
		setDirty();
		return true;
	}

	public boolean remove(int index) {
		if (index < 0 || index >= numbers.size()) {
			return false;
		}
		numbers.remove(index);
		TrainNumberCache.setActive(getNumbers());
		setDirty();
		return true;
	}
}
