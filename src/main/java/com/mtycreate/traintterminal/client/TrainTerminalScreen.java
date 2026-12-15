package com.mtycreate.traintterminal.client;

import java.util.List;

import org.lwjgl.glfw.GLFW;

import com.mtycreate.traintterminal.TrainNumberRules;
import com.mtycreate.traintterminal.TrainNumberStore;
import com.mtycreate.traintterminal.net.TerminalActionPayload;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.gui.AllIcons;
import com.simibubi.create.foundation.gui.widget.IconButton;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 车次终端界面。用 Create 时刻表同款面板做底，左侧车次列表，底部输入框和按钮，
 * 右侧是用法提示。
 */
public class TrainTerminalScreen extends Screen {

	private static final int WIDTH = 256;
	private static final int HEIGHT = 226;
	private static final int LIST_ROWS = 8;
	private static final int ROW_HEIGHT = 16;
	private static final int LIST_X_OFFSET = 16;
	private static final int LIST_Y_OFFSET = 42;
	private static final int LIST_WIDTH = 140;
	private static final int HELP_WIDTH = 74;

	private int left;
	private int top;
	private EditBox input;
	private List<String> numbers = List.of();
	private int selected = -1;
	private int scroll;
	private String status = "";
	private boolean statusError;

	public TrainTerminalScreen() {
		super(Component.translatable("create_train_terminal.gui.title"));
	}

	@Override
	protected void init() {
		left = (width - WIDTH) / 2;
		top = (height - HEIGHT) / 2;
		numbers = ClientTrainData.numbers();
		clampSelection();

		input = new EditBox(font, left + LIST_X_OFFSET, top + 194, 120, 16,
				Component.translatable("create_train_terminal.gui.input"));
		input.setMaxLength(TrainNumberRules.MAX_LENGTH);
		input.setHint(Component.translatable("create_train_terminal.gui.hint"));
		addRenderableWidget(input);

		IconButton add = new IconButton(left + 142, top + 193, AllIcons.I_ADD);
		add.withCallback(this::onAdd);
		add.setToolTip(Component.translatable("create_train_terminal.gui.add"));
		addRenderableWidget(add);

		IconButton save = new IconButton(left + 162, top + 193, AllIcons.I_CONFIRM);
		save.withCallback(this::onRename);
		save.setToolTip(Component.translatable("create_train_terminal.gui.save"));
		addRenderableWidget(save);

		IconButton delete = new IconButton(left + 182, top + 193, AllIcons.I_TRASH);
		delete.withCallback(this::onDelete);
		delete.setToolTip(Component.translatable("create_train_terminal.gui.delete"));
		addRenderableWidget(delete);

		IconButton close = new IconButton(left + 214, top + 196, AllIcons.I_CONFIRM);
		close.withCallback(this::onClose);
		close.setToolTip(Component.translatable("create_train_terminal.gui.close"));
		addRenderableWidget(close);
	}

	/** 收到服务端最新列表时调用。 */
	public void updateNumbers(List<String> list) {
		numbers = List.copyOf(list);
		clampSelection();
	}

	private void clampSelection() {
		if (numbers.isEmpty()) {
			selected = -1;
			scroll = 0;
			return;
		}
		if (selected >= numbers.size()) {
			selected = -1;
		}
		int maxScroll = Math.max(0, numbers.size() - LIST_ROWS);
		scroll = Math.max(0, Math.min(scroll, maxScroll));
		if (selected >= 0) {
			if (selected < scroll) {
				scroll = selected;
			} else if (selected >= scroll + LIST_ROWS) {
				scroll = selected - LIST_ROWS + 1;
			}
		}
	}

	private void onAdd() {
		if (numbers.size() >= TrainNumberStore.MAX_NUMBERS) {
			setStatus("create_train_terminal.gui.status_full", true);
			return;
		}
		String raw = input.getValue();
		if (!TrainNumberRules.isValid(raw)) {
			setStatus("create_train_terminal.gui.status_invalid", true);
			return;
		}
		String number = TrainNumberRules.normalize(raw);
		if (numbers.contains(number)) {
			setStatus("create_train_terminal.gui.status_duplicate", true);
			return;
		}
		send(TerminalActionPayload.ADD, -1, number);
		input.setValue("");
		status = "";
	}

	private void onRename() {
		if (selected < 0 || selected >= numbers.size()) {
			setStatus("create_train_terminal.gui.status_select", true);
			return;
		}
		String raw = input.getValue();
		if (!TrainNumberRules.isValid(raw)) {
			setStatus("create_train_terminal.gui.status_invalid", true);
			return;
		}
		String number = TrainNumberRules.normalize(raw);
		if (numbers.get(selected)
				.equals(number)) {
			setStatus("create_train_terminal.gui.status_same", true);
			return;
		}
		if (numbers.contains(number)) {
			setStatus("create_train_terminal.gui.status_duplicate", true);
			return;
		}
		send(TerminalActionPayload.RENAME, selected, number);
		status = "";
	}

	private void onDelete() {
		if (selected < 0 || selected >= numbers.size()) {
			setStatus("create_train_terminal.gui.status_select", true);
			return;
		}
		send(TerminalActionPayload.DELETE, selected, "");
		status = "";
	}

	private void setStatus(String translationKey, boolean error) {
		status = Component.translatable(translationKey)
				.getString();
		statusError = error;
	}

	private void send(byte action, int index, String text) {
		PacketDistributor.sendToServer(new TerminalActionPayload(action, index, text));
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if (keyCode == GLFW.GLFW_KEY_ENTER && input != null && input.isFocused()) {
			onAdd();
			return true;
		}
		return super.keyPressed(keyCode, scanCode, modifiers);
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (super.mouseClicked(mouseX, mouseY, button)) {
			return true;
		}
		int listX = left + LIST_X_OFFSET;
		int listY = top + LIST_Y_OFFSET;
		if (mouseX >= listX && mouseX < listX + LIST_WIDTH && mouseY >= listY
				&& mouseY < listY + LIST_ROWS * ROW_HEIGHT) {
			int row = (int) ((mouseY - listY) / ROW_HEIGHT);
			int index = scroll + row;
			if (index >= 0 && index < numbers.size()) {
				selected = index;
				String number = numbers.get(index);
				input.setValue(number);
				input.setCursorPosition(number.length());
				status = "";
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		int listX = left + LIST_X_OFFSET;
		int listY = top + LIST_Y_OFFSET;
		if (mouseX >= listX && mouseX < listX + LIST_WIDTH && mouseY >= listY
				&& mouseY < listY + LIST_ROWS * ROW_HEIGHT) {
			int maxScroll = Math.max(0, numbers.size() - LIST_ROWS);
			scroll = Math.max(0, Math.min(maxScroll, scroll - (int) Math.signum(scrollY)));
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		renderBackground(graphics, mouseX, mouseY, partialTick);
		AllGuiTextures.SCHEDULE.render(graphics, left, top);
		graphics.drawCenteredString(font, title, left + WIDTH / 2, top + 8, 0x505050);

		int listX = left + LIST_X_OFFSET;
		int listY = top + LIST_Y_OFFSET;
		int listH = LIST_ROWS * ROW_HEIGHT;

		graphics.drawString(font, Component.translatable("create_train_terminal.gui.list_header"), listX, top + 28,
				0xFFE8C97A, true);
		graphics.fill(listX - 2, listY - 2, listX + LIST_WIDTH + 2, listY + listH + 2, 0x66000000);

		for (int row = 0; row < LIST_ROWS; row++) {
			int index = scroll + row;
			if (index >= numbers.size()) {
				break;
			}
			int rowY = listY + row * ROW_HEIGHT;
			boolean hovered = mouseX >= listX && mouseX < listX + LIST_WIDTH && mouseY >= rowY
					&& mouseY < rowY + ROW_HEIGHT;
			if (index == selected) {
				graphics.fill(listX, rowY, listX + LIST_WIDTH, rowY + ROW_HEIGHT - 1, 0xFF4A5D7A);
			} else if (hovered) {
				graphics.fill(listX, rowY, listX + LIST_WIDTH, rowY + ROW_HEIGHT - 1, 0xFF3A4250);
			}
			int color = index == selected ? 0xFFF0D48A : 0xFFF0F0F0;
			graphics.drawString(font, Component.literal((index + 1) + ". " + numbers.get(index)), listX + 5, rowY + 4,
					color, true);
		}
		if (numbers.isEmpty()) {
			graphics.drawString(font, Component.translatable("create_train_terminal.gui.empty"), listX + 5, listY + 4,
					0xFFB0B0B0, true);
		}
		if (numbers.size() > LIST_ROWS) {
			String page = (scroll + 1) + "-" + Math.min(scroll + LIST_ROWS, numbers.size()) + " / " + numbers.size();
			graphics.drawString(font, page, listX, top + 176, 0xFFB0B0B0, true);
		}

		// 右侧用法提示（按列宽自动换行）
		int helpX = left + 164;
		int helpY = top + 28;
		graphics.drawString(font, Component.translatable("create_train_terminal.gui.help_header"), helpX, helpY, 0xFFE8C97A,
				true);
		helpY += 12;
		for (int i = 1; i <= 5; i++) {
			for (FormattedCharSequence line : font.split(Component.translatable("create_train_terminal.gui.help_" + i),
					HELP_WIDTH)) {
				graphics.drawString(font, line, helpX, helpY, 0xFFD8DEE6, false);
				helpY += 10;
			}
			helpY += 2;
		}

		if (!status.isEmpty()) {
			graphics.fill(left + 12, top + 210, left + 206, top + 224, 0xCC14161C);
			graphics.drawString(font, status, left + LIST_X_OFFSET, top + 212, statusError ? 0xFFFF6B6B : 0xFF8CF08C,
					true);
		}

		super.render(graphics, mouseX, mouseY, partialTick);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
