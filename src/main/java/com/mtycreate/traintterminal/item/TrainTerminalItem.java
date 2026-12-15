package com.mtycreate.traintterminal.item;

import java.util.List;

import com.mtycreate.traintterminal.net.TrainTerminalNetworking;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * 车次终端。主手右键打开界面，编辑本世界可用的车次列表。
 */
public class TrainTerminalItem extends Item {

	public TrainTerminalItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!player.isShiftKeyDown() && hand == InteractionHand.MAIN_HAND) {
			if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
				// 服务端把车次列表发过来并让客户端打开界面。
				TrainTerminalNetworking.sendNumbers(serverPlayer, true);
			}
			return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
		}
		return InteractionResultHolder.pass(stack);
	}

	/** 对着方块右键也直接打开终端，和 Create 的列车时刻表一致。 */
	@Override
	public InteractionResult useOn(UseOnContext context) {
		if (context.getPlayer() == null) {
			return InteractionResult.PASS;
		}
		return use(context.getLevel(), context.getPlayer(), context.getHand()).getResult();
	}

	@Override
	public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip,
			TooltipFlag flag) {
		tooltip.add(Component.translatable("create_train_terminal.item.tooltip")
				.withStyle(ChatFormatting.GRAY));
	}
}
