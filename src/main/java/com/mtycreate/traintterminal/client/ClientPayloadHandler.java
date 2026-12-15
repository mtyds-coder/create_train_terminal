package com.mtycreate.traintterminal.client;

import com.mtycreate.traintterminal.net.NumbersPayload;
import com.mtycreate.traintterminal.net.RoutesPayload;

import net.minecraft.client.Minecraft;

/**
 * 只在客户端被引用（由 {@code TrainTerminalNetworking} 在确认 dist 是 CLIENT 之后才调用）。
 */
public final class ClientPayloadHandler {

	private ClientPayloadHandler() {}

	public static void handleNumbers(NumbersPayload payload) {
		ClientTrainData.setNumbers(payload.numbers());
		Minecraft minecraft = Minecraft.getInstance();
		if (payload.open()) {
			minecraft.setScreen(new TrainTerminalScreen());
		} else if (minecraft.screen instanceof TrainTerminalScreen screen) {
			screen.updateNumbers(payload.numbers());
		}
	}

	public static void handleRoutes(RoutesPayload payload) {
		ClientTrainData.setRoutes(payload.routes());
	}
}
