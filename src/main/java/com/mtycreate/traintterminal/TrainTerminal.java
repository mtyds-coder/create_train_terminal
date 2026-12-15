package com.mtycreate.traintterminal;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;
import com.mtycreate.traintterminal.net.TrainTerminalNetworking;
import com.mtycreate.traintterminal.schedule.TrainNumberInstruction;
import com.mtycreate.traintterminal.server.ServerEvents;
import com.simibubi.create.content.trains.schedule.Schedule;

import net.createmod.catnip.data.Pair;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

/**
 * 机械动力：车次终端。
 *
 * <p>给 Create 的列车时刻表新增一种「车次」指令：车次列表在车次终端物品里编辑，
 * 时刻表编辑界面里从列表中选择，列车运行到该指令时把当前车次切换过去。
 * 车次写进时刻表的 Rename 标题（不改列车名），所以 Create 显示屏、CRN 显示器
 * 以及 Xaero 世界地图上的列车提示都能看到它。
 */
@Mod(TrainTerminal.MODID)
public class TrainTerminal {

	public static final String MODID = "create_train_terminal";
	public static final Logger LOGGER = LogUtils.getLogger();

	public TrainTerminal(IEventBus modBus) {
		TrainTerminalItems.register(modBus);
		modBus.addListener(TrainTerminalNetworking::register);
		modBus.addListener(TrainTerminalItems::addCreative);
		registerScheduleInstruction();
		NeoForge.EVENT_BUS.addListener(ServerEvents::onPlayerLogin);
		NeoForge.EVENT_BUS.addListener(ServerEvents::onServerTick);
		LOGGER.info("车次终端已加载：车次库与时刻表车次指令已就绪。");
	}

	/** 把自己的「车次」指令插到 Create 的时刻表指令表末尾。 */
	private static void registerScheduleInstruction() {
		boolean exists = Schedule.INSTRUCTION_TYPES.stream()
				.anyMatch(pair -> pair.getFirst()
						.equals(TrainNumberInstruction.ID));
		if (!exists) {
			Schedule.INSTRUCTION_TYPES.add(Pair.of(TrainNumberInstruction.ID, TrainNumberInstruction::new));
		}
	}
}
