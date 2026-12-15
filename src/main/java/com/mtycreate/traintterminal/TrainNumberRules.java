package com.mtycreate.traintterminal;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * 车次格式规则：字母+数字，或纯数字。
 *
 * <p>允许 0~4 个大写字母开头，后接 1~4 位数字，总长不超过 8。
 * 例：G1、D23、K1234、1461、1234。数字在前、字母在后（如 123A）不允许。
 */
public final class TrainNumberRules {

	private static final Pattern FORMAT = Pattern.compile("^[A-Za-z]{0,4}[0-9]{1,4}$");
	public static final int MAX_LENGTH = 8;

	private TrainNumberRules() {}

	/** 去掉首尾空白、转大写；超长截断。 */
	public static String normalize(String raw) {
		if (raw == null) {
			return "";
		}
		String value = raw.trim();
		if (value.length() > MAX_LENGTH) {
			value = value.substring(0, MAX_LENGTH);
		}
		return value.toUpperCase(Locale.ROOT);
	}

	public static boolean isValid(String raw) {
		if (raw == null) {
			return false;
		}
		String value = raw.trim();
		if (value.isEmpty() || value.length() > MAX_LENGTH) {
			return false;
		}
		return FORMAT.matcher(value)
				.matches();
	}
}
