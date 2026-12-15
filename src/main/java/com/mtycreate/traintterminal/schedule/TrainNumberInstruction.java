package com.mtycreate.traintterminal.schedule;

import java.util.ArrayList;
import java.util.List;

import com.mtycreate.traintterminal.TrainNumberCache;
import com.mtycreate.traintterminal.TrainNumberRules;
import com.mtycreate.traintterminal.TrainTerminal;
import com.mtycreate.traintterminal.TrainTerminalItems;
import com.simibubi.create.content.trains.schedule.destination.ChangeTitleInstruction;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;

import net.createmod.catnip.data.Pair;
import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * 时刻表里的「车次」指令。
 *
 * <p>继承 Create 原生的 {@link ChangeTitleInstruction}，因此：
 * <ul>
 *   <li>运行到它时，和原生「修改名称」一样把 {@code runtime.currentTitle} 切到新值，
 *       Create 的翻牌显示屏会显示这个车次；</li>
 *   <li>CRN（机械动力：铁路导航）的 JourneyParser 用 {@code instanceof ChangeTitleInstruction}
 *       识别分段标题，所以它也会把车次当作旅程标题，司机/导航显示能直接用；</li>
 *   <li>车次只写进时刻表标题，<b>不改列车名</b>。</li>
 * </ul>
 *
 * <p>车次文本存在数据键 {@code Number} 里；下标存在 {@code Text} 里供编辑界面的
 * 选择滚动条定位（列表变动不会影响已写入的 {@code Number}）。
 */
public class TrainNumberInstruction extends ChangeTitleInstruction {

	public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(TrainTerminal.MODID,
			"train_number");

	/** 本次编辑中由选择滚动条选中的车次；null 表示还没动过，按数据兜底解析。 */
	private String selectedNumber;

	public TrainNumberInstruction() {}

	@Override
	public ResourceLocation getId() {
		return ID;
	}

	@Override
	public String getScheduleTitle() {
		if (selectedNumber != null) {
			return selectedNumber;
		}
		String stored = textData("Number");
		if (!stored.isEmpty()) {
			return stored;
		}
		return TrainNumberCache.resolve(intData("Text"));
	}

	@Override
	public Pair<ItemStack, Component> getSummary() {
		return Pair.of(new ItemStack(TrainTerminalItems.TRAIN_TERMINAL.get()), Component.literal(getScheduleTitle()));
	}

	@Override
	public List<Component> getTitleAs(String type) {
		return List.of(
				Component.translatable("create_train_terminal.schedule.instruction.train_number")
						.withStyle(ChatFormatting.GOLD),
				Component.literal("> " + getScheduleTitle())
						.withStyle(ChatFormatting.GRAY));
	}

	@Override
	protected void readAdditional(HolderLookup.Provider registries, CompoundTag tag) {
		if (tag.contains("Number", Tag.TAG_STRING)) {
			String raw = tag.getString("Number");
			if (TrainNumberRules.isValid(raw)) {
				selectedNumber = TrainNumberRules.normalize(raw);
				// 让编辑界面的选择滚动条定位到已保存的车次
				int index = TrainNumberCache.indexOf(selectedNumber);
				if (index >= 0) {
					tag.putInt("Text", index);
				}
			}
		}
	}

	@Override
	protected void writeAdditional(HolderLookup.Provider registries, CompoundTag tag) {
		String number = getScheduleTitle();
		if (!number.isEmpty()) {
			tag.putString("Number", number);
			int index = TrainNumberCache.indexOf(number);
			if (index >= 0) {
				tag.putInt("Text", index);
			} else {
				tag.remove("Text");
			}
		} else {
			tag.remove("Number");
		}
	}

	@OnlyIn(Dist.CLIENT)
	@Override
	public void initConfigurationWidgets(ModularGuiLineBuilder builder) {
		List<String> available = TrainNumberCache.snapshot();
		builder.addSelectionScrollInput(0, 121, (input, label) -> {
			List<Component> options = new ArrayList<>();
			if (available.isEmpty()) {
				options.add(Component.translatable("create_train_terminal.schedule.no_numbers"));
			} else {
				for (String number : available) {
					options.add(Component.literal(number));
				}
			}
			input.forOptions(options);
			input.titled(Component.translatable("create_train_terminal.schedule.select"));
			input.calling(i -> {
				if (i >= 0 && i < available.size()) {
					selectedNumber = available.get(i);
				} else {
					selectedNumber = "";
				}
			});
		}, "Text");
	}
}
