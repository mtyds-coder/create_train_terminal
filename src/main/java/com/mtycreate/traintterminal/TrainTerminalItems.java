package com.mtycreate.traintterminal;

import com.mtycreate.traintterminal.item.TrainTerminalItem;
import com.simibubi.create.AllCreativeModeTabs;

import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class TrainTerminalItems {

	public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(TrainTerminal.MODID);

	public static final DeferredItem<TrainTerminalItem> TRAIN_TERMINAL = ITEMS.register("train_terminal",
			() -> new TrainTerminalItem(new Item.Properties().stacksTo(1)));

	private TrainTerminalItems() {}

	public static void register(IEventBus modBus) {
		ITEMS.register(modBus);
	}

	/** 挂在机械动力自己的创造模式页签里。 */
	public static void addCreative(BuildCreativeModeTabContentsEvent event) {
		if (event.getTabKey()
				.equals(AllCreativeModeTabs.BASE_CREATIVE_TAB.getKey())) {
			event.accept(TRAIN_TERMINAL.get());
		}
	}
}
