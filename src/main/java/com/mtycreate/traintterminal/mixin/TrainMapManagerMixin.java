package com.mtycreate.traintterminal.mixin;

import java.util.ArrayList;
import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.mtycreate.traintterminal.client.ClientTrainData;
import com.simibubi.create.compat.trainmap.TrainMapManager;
import com.simibubi.create.content.trains.entity.Train;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;

/**
 * 在 Create 的列车地图提示（Xaero 世界地图 / JourneyMap 共用）末尾追加一行「交路：...」。
 */
@Mixin(TrainMapManager.class)
public abstract class TrainMapManagerMixin {

	@Inject(method = "listTrainDetails", at = @At("RETURN"), cancellable = true, require = 1)
	private static void trainterminal$appendRoute(Train train, CallbackInfoReturnable<List<FormattedText>> cir) {
		String chain = ClientTrainData.routeOf(train.id);
		if (chain == null || chain.isEmpty()) {
			return;
		}
		List<FormattedText> original = cir.getReturnValue();
		if (original == null) {
			original = List.of();
		}
		List<FormattedText> extended = new ArrayList<>(original);
		extended.add(Component.translatable("create_train_terminal.map.route", chain)
				.withStyle(ChatFormatting.GOLD));
		cir.setReturnValue(extended);
	}
}
